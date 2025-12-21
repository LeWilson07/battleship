package navalBattle.model;

import navalBattle.model.objects.*;
import navalBattle.model.players.ComputerPlayer;
import navalBattle.model.players.HumanPlayer;
import navalBattle.model.players.Player;
import navalBattle.model.ships.Ship;
import navalBattle.model.ships.ShipFactory;
import navalBattle.model.ships.ShipType;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;
import navalBattle.model.tray.Tile;
import navalBattle.model.tray.TileState;
import navalBattle.view.GameInfoObserver;
import navalBattle.view.GameStateObserver;
import navalBattle.view.GridObserver;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Game {
    private Player _human;
    private Player _computer;
    private Player _currentPlayer;

    private List<GameStateObserver> _stateObservers = new ArrayList<>();
    private List<GridObserver> _gridObservers = new ArrayList<>();
    private List<GameInfoObserver> _infoObservers = new ArrayList<>();

    private String _statusMessage;
    private GameState _state;
    private boolean _isGameOver;

    public Game() {
        this._state = GameState.CONFIGURATION;
        this._statusMessage = "Configuration...";
    }

    // --- OBSERVERS ---
    public void addStateObserver(GameStateObserver o) { _stateObservers.add(o); }
    public void addGridObserver(GridObserver o) { _gridObservers.add(o); }
    public void addInfoObserver(GameInfoObserver o) { _infoObservers.add(o); }

    private void fireGameStateChanged() {
        for (GameStateObserver o : _stateObservers) o.onGameStateChanged(this._state);
    }
    private void fireGameOver(boolean humanWon) {
        for (GameStateObserver o : _stateObservers) o.onGameOver(humanWon);
    }
    private void fireGridCellChanged(Grid grid, Coords c) {
        for (GridObserver o : _gridObservers) o.onGridCellChanged(grid, c);
    }
    private void fireMessageChanged(String msg) {
        this._statusMessage = msg;
        for (GameInfoObserver o : _infoObservers) o.onMessageChanged(msg);
    }
    private void fireTurnChanged() {
        for (GameInfoObserver o : _infoObservers) o.onTurnChanged(this._currentPlayer);
    }

    private void fireArsenalChanged() {
        for (GameInfoObserver o : _infoObservers) {
            o.onArsenalChanged(this._human);
        }
    }

    private List<Ship> generateFleet(GameSettings settings) {
        List<Ship> fleet = new ArrayList<>();
        Map<ShipType, Integer> config = settings.getShipConfig();
        for (Map.Entry<ShipType, Integer> entry : config.entrySet()) {
            ShipType type = entry.getKey();
            int count = entry.getValue();
            for (int i = 0; i < count; i++) {
                fleet.add(ShipFactory.createShip(type));
            }
        }
        return fleet;
    }

    public void initializeGame(GameSettings settings) {
        Grid g1 = new Grid(settings);
        Grid g2 = new Grid(settings);

        this._human = new HumanPlayer(g1);
        this._computer = new ComputerPlayer(g2);

        List<Ship> humanFleet = generateFleet(settings);
        List<Ship> computerFleet = generateFleet(settings);

        this._human.setShips(humanFleet);
        this._computer.setShips(computerFleet);

        if (settings.isIslandMode()) {
            _human.clearArsenal();
            _human.addToArsenal(new BasicMissile());

            _computer.placeWeaponRandomly(new Bomb());
            _computer.placeWeaponRandomly(new Sonar());
        } else {
            _human.addToArsenal(new Bomb());
            _human.addToArsenal(new Sonar());
            _computer.addToArsenal(new Bomb());
            _computer.addToArsenal(new Sonar());
        }

        this._computer.placeShipsRandomly();
        this._currentPlayer = this._human;
        this._isGameOver = false;

        fireMessageChanged("Phase de placement des bateaux.");
        setState(GameState.PLACEMENT);
    }

    public void finishPlacement(GameSettings settings) {
        if (settings.isIslandMode()) {
            fireMessageChanged("Placez la bombe et le sonar sur les îles.");
            setState(GameState.PLACEMENT_ITEMS);
        } else {
            fireMessageChanged("Placement terminé ! À vous de tirer.");
            this._currentPlayer = this._human;
            setState(GameState.PLAYING);
            fireArsenalChanged();
        }
    }

    public void finishItemPlacement() {
        fireMessageChanged("Placement terminé ! À vous de tirer.");
        this._currentPlayer = this._human;
        setState(GameState.PLAYING);
        fireArsenalChanged();
    }


    public void processHumanAttack(Coords coords) {
        //fonction un peu gourmande donc jserais gourmand en commentaire
        if (_state != GameState.PLAYING || _isGameOver || _currentPlayer != _human) return;

        Grid enemyGrid = _computer.getGrid();
        Tile targetTile = enemyGrid.getTile(coords);
        TileState state = targetTile.getState();
        Weapon weapon = _human.getCurrentWeapon();

        boolean isTargetIsland = (state == TileState.ISLAND || state == TileState.ISLAND_ITEM ||
                state == TileState.ISLAND_SEARCHED_EMPTY || state == TileState.ISLAND_SEARCHED_ITEM);

        // RESTRICTIONS D'ARMES SUR LES ÎLES

        // Restriction SONAR
        if (weapon.getType() == WeaponType.SONAR && isTargetIsland) {
            fireMessageChanged("Impossible : Le Sonar ne fonctionne pas sur la terre ferme !");
            return;
        }

        // Restriction BOMBE (Centre + Voisins)
        if (weapon.getType() == WeaponType.BOMB) {
            // Vérification du centre
            if (isTargetIsland) {
                fireMessageChanged("Impossible : Vous ne pouvez pas bombarder l'île !");
                return;
            }
            // Vérification de la zone d'impact (Croix : Haut, Bas, Gauche, Droite)
            int[][] offsets = {{0,1}, {0,-1}, {1,0}, {-1,0}};
            for (int[] off : offsets) {
                Coords neighbor = new Coords(coords.getX() + off[0], coords.getY() + off[1]);

                // On vérifie si la case voisine existe dans la grille
                if (neighbor.getX() >= 0 && neighbor.getX() < enemyGrid.getSize() &&
                        neighbor.getY() >= 0 && neighbor.getY() < enemyGrid.getSize()) {

                    TileState neighborState = enemyGrid.getTile(neighbor).getState();
                    if (neighborState == TileState.ISLAND || neighborState == TileState.ISLAND_ITEM ||
                            neighborState == TileState.ISLAND_SEARCHED_EMPTY || neighborState == TileState.ISLAND_SEARCHED_ITEM) {

                        fireMessageChanged("Tir annulé : La zone d'impact toucherait une île !");
                        return;
                    }
                }
            }
        }

        // 2. LOGIQUE DE FOUILLE (Interaction avec l'île)
        if (isTargetIsland) {
            // On ne peut fouiller qu'avec le missile simple
            if (weapon.getType() != WeaponType.MISSILE) {
                fireMessageChanged("Utilisez le Missile Simple pour fouiller l'île.");
                return;
            }

            // Cas A : Île déjà fouillée
            if (state == TileState.ISLAND_SEARCHED_EMPTY || state == TileState.ISLAND_SEARCHED_ITEM) {
                fireMessageChanged("Vous avez déjà fouillé ici !");
                return;
            }

            // Cas B : Île avec Trésor (Loot)
            if (state == TileState.ISLAND_ITEM) {
                Weapon foundLoot = targetTile.getWeapon();
                _human.addToArsenal(foundLoot);

                fireMessageChanged("TRÉSOR ! Vous avez trouvé : " + foundLoot.getName());

                targetTile.setWeapon(null);
                targetTile.setState(TileState.ISLAND_SEARCHED_ITEM);

                fireGridCellChanged(enemyGrid, coords);
                fireArsenalChanged();
            }
            // Cas C : Île vide
            else if (state == TileState.ISLAND) {
                fireMessageChanged("Rien ici... Juste du sable et des cocotiers.");
                targetTile.setState(TileState.ISLAND_SEARCHED_EMPTY);
                fireGridCellChanged(enemyGrid, coords);
            }

            // Fouiller prend du temps -> Fin du tour
            passTurnToComputer();
            return;
        }

        // 3. TIR CLASSIQUE (Mer / Bateaux)

        // Vérif Munitions
        if (!weapon.hasAmmo()) {
            fireMessageChanged("Plus de munitions pour " + weapon.getName() + " !");
            return;
        }

        // Vérif Sous-marin (Sonar)
        if (weapon.requiresSubmarine()) {
            if (!_human.hasOperationalSubmarine()) {
                fireMessageChanged("Impossible ! Sous-marin requis.");
                return;
            }
        }

        // Exécution du tir
        List<Coords> impactedTiles = enemyGrid.receiveShot(coords, weapon);
        if (impactedTiles.isEmpty()) return; // Déjà touché

        weapon.decrementAmmo();
        fireArsenalChanged();

        String specificFeedback = weapon.getLastFeedback();

        // Cas Sonar (Feedback différé)
        if (specificFeedback != null) {
            fireMessageChanged(specificFeedback);
            new Thread(() -> {
                try { Thread.sleep(2000); } catch (InterruptedException e) { e.printStackTrace(); }
                SwingUtilities.invokeLater(() -> {
                    if (!_isGameOver) passTurnToComputer();
                });
            }).start();
            return;
        }

        // Cas Missile/Bombe
        if (weapon.getAmmo() > -1) {
            fireMessageChanged(weapon.getName() + " tiré. Reste : " + weapon.getAmmo());
        }

        for (Coords c : impactedTiles) {
            fireGridCellChanged(enemyGrid, c);
        }

        if (_computer.hasLost()) {
            fireMessageChanged("VICTOIRE ! Vous avez coulé tous les navires !");
            _isGameOver = true;
            setState(GameState.GAME_OVER);
            fireGameOver(true);
        } else {
            fireMessageChanged("Tir effectué. L'IA réfléchit...");
            passTurnToComputer();
        }
    }

    // Méthode helper pour passer le tour proprement
    private void passTurnToComputer() {
        this._currentPlayer = _computer;
        fireTurnChanged();
        startComputerTurn();
    }

    private void startComputerTurn() {
        new Thread(() -> {
            try {
                Thread.sleep(400); // Petit délai pour le réalisme
            } catch (InterruptedException e) { e.printStackTrace(); }

            ComputerPlayer cp = (ComputerPlayer) _computer;
            cp.selectBestWeaponForAI();
            String msg;
            if (cp.getCurrentWeapon() instanceof Bomb) { msg = " en utilisant la bombe"; }
            else if (cp.getCurrentWeapon() instanceof Sonar) { msg = " en utilisant le sonar"; }
            else { msg = ""; }
            Coords target = cp.chooseMove(_human.getGrid());

            // L'ordi tire (on simplifie pour lui)
            List<Coords> impacted = _human.getGrid().receiveShot(target, cp.getCurrentWeapon());
            cp.consumeCurrentWeaponIfNeeded(); // si il a utilisé une bombe ou un sonar alors on le consume


            // Si elle a touché elle le sauvegarde
            TileState state = _human.getGrid().getTile(target).getState();
            if (state == TileState.HIT) {
                cp.registerHit(target);
            }

            // si elle a trouvé une arme elle l'a stock
            if (state == TileState.ISLAND_SEARCHED_ITEM) {
                Tile targetTile = _human.getGrid().getTile(target);
                Weapon foundLoot = targetTile.getWeapon();
                cp.addToArsenal(foundLoot);

                targetTile.setWeapon(null);
                targetTile.setState(TileState.ISLAND_SEARCHED_ITEM);
            }

            SwingUtilities.invokeLater(() -> {
                for (Coords c : impacted) {
                    fireGridCellChanged(_human.getGrid(), c);
                }

                if (_human.hasLost()) {
                    fireMessageChanged("DÉFAITE... L'ordinateur a gagné.");
                    _isGameOver = true;
                    setState(GameState.GAME_OVER);
                    fireGameOver(false);
                } else {
                    fireMessageChanged("L'IA a tiré en " + (target.getX()+1) + "," + (target.getY()+1) + msg);
                    _currentPlayer = _human;
                    fireTurnChanged();
                }
            });
        }).start();
    }

    public void resetGame() {
        setState(GameState.CONFIGURATION);

        fireMessageChanged("Configuration d'une nouvelle partie...");
    }
    public Player getComputerPlayer() { return _computer; }
    public Player getHumanPlayer() { return _human; }
    public GameState getState() { return _state; }
    public String getStatusMessage() { return _statusMessage; }

    private void setState(GameState newState) {
        this._state = newState;
        fireGameStateChanged();
    }
}