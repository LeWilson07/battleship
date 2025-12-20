package navalBattle.model;

import navalBattle.model.objects.Bomb;
import navalBattle.model.objects.Sonar;
import navalBattle.model.players.ComputerPlayer;
import navalBattle.model.players.HumanPlayer;
import navalBattle.model.players.Player;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;
import navalBattle.model.tray.TileState;
import navalBattle.view.GameInfoObserver;
import navalBattle.view.GameStateObserver;
import navalBattle.view.GridObserver;


import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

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

    public void initializeGame(GameSettings settings) {
        Grid g1 = new Grid(settings);
        Grid g2 = new Grid(settings);

        this._human = new HumanPlayer(g1);
        this._computer = new ComputerPlayer(g2);

        if (settings.isIslandMode()) {
            _computer.placeWeaponRandomly(new Bomb());
            _computer.placeWeaponRandomly(new Sonar());
        }

        this._computer.placeShipsRandomly();

        this._currentPlayer = this._human;
        this._isGameOver = false;

        fireMessageChanged("Phase de placement des bateaux.");
        setState(GameState.PLACEMENT);
    }

    public void initializeRandomGame(GameSettings settings) {
        Grid g1 = new Grid(settings);
        Grid g2 = new Grid(settings);
        this._human = new HumanPlayer(g1);
        this._computer = new ComputerPlayer(g2);
        this._human.placeShipsRandomly();
        this._computer.placeShipsRandomly();
        this._currentPlayer = this._human;
        this._isGameOver = false;

        fireMessageChanged("Nouvelle partie aléatoire ! À vous.");
        setState(GameState.PLAYING);
    }

    public void finishPlacement(GameSettings settings) {
        if (settings.isIslandMode()) {
            fireMessageChanged("Placez la bombe et le sonar sur les îles.");
            setState(GameState.PLACEMENT_ITEMS);
        } else {
            fireMessageChanged("Placement terminé ! À vous de tirer.");
            this._currentPlayer = this._human;
            setState(GameState.PLAYING);
        }
    }

    public void finishItemPlacement() {
        fireMessageChanged("Placement terminé ! À vous de tirer.");
        this._currentPlayer = this._human;
        setState(GameState.PLAYING);
    }


    public void processHumanAttack(Coords coords) {
        if (_state != GameState.PLAYING || _isGameOver || _currentPlayer != _human) return;

        if (_computer.getGrid().getTile(coords).getState() == TileState.ISLAND_ITEM)  {
            _human.setWeapon(_computer.getGrid().getTile(coords).getWeapon());
            _computer.getGrid().getTile(coords).setWeapon(null);
        }
        boolean alreadyHit = !_computer.getGrid().receiveShot(coords, _human.getCurrentWeapon());
        if(alreadyHit) return;

        fireGridCellChanged(_computer.getGrid(), coords);

        if (_computer.hasLost()) {
            fireMessageChanged("VICTOIRE ! Vous avez coulé tous les navires !");
            _isGameOver = true;
            setState(GameState.GAME_OVER);
            fireGameOver(true);
        } else {
            fireMessageChanged("Tir effectué. L'IA réfléchit...");
            this._currentPlayer = _computer;
            fireTurnChanged();
            startComputerTurn();
        }
    }

    private void startComputerTurn() {
        new Thread(() -> {
            try {
                Thread.sleep(800);
            } catch (InterruptedException e) { e.printStackTrace(); }

            ComputerPlayer cp = (ComputerPlayer) _computer;
            Coords target = cp.chooseMove(_human.getGrid());

            _human.getGrid().receiveShot(target, cp.getCurrentWeapon());

            SwingUtilities.invokeLater(() -> {
                fireGridCellChanged(_human.getGrid(), target);

                if (_human.hasLost()) {
                    fireMessageChanged("DÉFAITE... L'ordinateur a gagné.");
                    _isGameOver = true;
                    setState(GameState.GAME_OVER);
                    fireGameOver(false);
                } else {
                    fireMessageChanged("L'IA a tiré en " + (target.getX()+1) + "," + (target.getY()+1));
                    _currentPlayer = _human;
                    fireTurnChanged();
                }
            });
        }).start();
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