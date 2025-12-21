package navalBattle.model.players;

import navalBattle.model.objects.*;
import navalBattle.model.ships.*;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;
import navalBattle.model.tray.TileState;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public abstract class Player {
    protected Grid _grid;
    protected List<Ship> _ships;
    protected List<Trap> _traps;
    private List<Weapon> _arsenal;
    protected Weapon _currentWeapon;
    protected int _tornadoTurnsLeft;

    public Player(Grid grid) {
        this._grid = grid;
        this._ships = new ArrayList<>();
        this._arsenal = new ArrayList<>();

        _arsenal.add(new BasicMissile());

        _currentWeapon = _arsenal.get(0);

    }

    private void initializeShips() {
        _ships.add(ShipFactory.createShip(ShipType.AIRCRAFT_CARRIER));
        _ships.add(ShipFactory.createShip(ShipType.CRUISER));
        _ships.add(ShipFactory.createShip(ShipType.DESTROYER));
        _ships.add(ShipFactory.createShip(ShipType.SUBMARINE));
        _ships.add(ShipFactory.createShip(ShipType.TORPEDO_BOAT));
    }

    // le nom parle de lui meme jpense
    public void placeShipsRandomly() {
        _ships.sort((s1, s2) -> Integer.compare(s2.getSize(), s1.getSize()));

        Random rand = new Random();
        int maxGlobalAttempts = 100;
        int globalAttempts = 0;
        boolean success = false;

        while (!success && globalAttempts < maxGlobalAttempts) {
            globalAttempts++;

            resetShips();

            boolean currentTryFailed = false;

            for (Ship ship : _ships) {
                boolean placed = false;
                int shipAttempts = 0;

                // On essaie de placer ce bateau spécifique
                while (!placed && shipAttempts < 200) {
                    shipAttempts++;
                    int x = rand.nextInt(_grid.getSize());
                    int y = rand.nextInt(_grid.getSize());
                    Orientation ori = rand.nextBoolean() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
                    Coords c = new Coords(x, y);

                    if (_grid.canPlaceShip(ship, c, ori)) {
                        _grid.placeShip(ship, c, ori);

                        placed = true;
                    }
                }

                if (!placed) {
                    currentTryFailed = true;
                    break; // Ce layout est pourri, on sort et on recommence tout
                }
            }

            if (!currentTryFailed) {
                success = true;
            }
        }

        if (!success) {
            System.err.println("Impossible de placer les bateaux (Grille trop petite ou trop de bateaux).");
        }
    }

    private void resetShips() {
        for (Ship s : _ships) {
            if (s.isPlaced() && s.getCoords() != null) {
                cleanShip(s, s.getOrientation());

                s.setPlaced(false);
                s.setCoords(null);
                s.setOrientation(null);
            }
        }
    }

    public boolean placeShipManual(Ship ship, Coords coords, Orientation orientation) {
        //
        if (!_grid.deployableBoat(coords, orientation, ship.getSize())) {
            return false;
        }
        ship.setCoords(coords);
        ship.setOrientation(orientation);
        ship.setPlaced(true);

        List<ShipPart> shipParts = ship.getParts();
        int[] coordsTile = coords.getCoords();

        int currentX = coordsTile[0];
        int currentY = coordsTile[1];

        for (ShipPart shipPart : shipParts) {
            Coords partCoords = new Coords(currentX, currentY);

            _grid.placeShipPart(shipPart, partCoords);

            if (orientation == Orientation.HORIZONTAL) {
                currentX++;
            } else {
                currentY++;
            }
        }
        return true;
    }

    public void cleanShip(Ship ship, Orientation orientation)
    {
        Coords coordsTile = ship.getCoords();
        int currentX = coordsTile.getX();
        int currentY = coordsTile.getY();
        for (int i=0; i<ship.getSize(); i++)
        {
            Coords partCoords = new Coords(currentX, currentY);

            _grid.cleanShipPart(partCoords);

            if (orientation == Orientation.HORIZONTAL) {
                currentX++;
            } else {
                currentY++;
            }
        }
    }

    public boolean hasOperationalSubmarine() {
        if (_ships == null) return false;

        for (Ship s : _ships) {
            if (s.getType() == ShipType.SUBMARINE) {
                return !s.isSunk();
            }
        }
        return false;
    }

    public void clearArsenal() {
        if (_arsenal != null) {
            _arsenal.clear();
        } else {
            _arsenal = new ArrayList<>();
        }
    }

    public void addToArsenal(Weapon newWeapon) {
        if (_arsenal == null) _arsenal = new ArrayList<>();

        for (Weapon w : _arsenal) {
            if (w.getType() == newWeapon.getType()) {
                w.setAmmo(w.getAmmo() + 1);
                return;
            }
        }
        _arsenal.add(newWeapon);

    }

    public void placeWeaponRandomly(Weapon weapon) {
        // Fonction qui place un item sur l'île
        Random rand = new Random();
        boolean placed = false;
        // on essaie tant que l'item n'est pas placé correctement
        while (!placed) {
            int x = rand.nextInt(4)+1; // random entre 1 et 5 (là où y'a l'île en gros)
            int y = rand.nextInt(4)+1;
            Coords c = new Coords(x, y);

            // on utilise place ship pour vérif et placer
            if (_grid.placeWeapon(c, weapon)) {
                placed = true;
            }
        }
    }

    public void selectBestWeaponForAI() {
        // Priorité : Bombe > Sonar > Missile de base
        for (Weapon w : _arsenal) {
            if (!(w instanceof BasicMissile)) {
                _currentWeapon = w;
                return;
            }
        }
        _currentWeapon = _arsenal.get(0); // BasicMissile
    }

    // C'est pour l'IA si jamais elle joue une arme autre que BasicMissile
    public void consumeCurrentWeaponIfNeeded() {
        if (_currentWeapon instanceof BasicMissile) return;

        _currentWeapon.setAmmo(_currentWeapon.getAmmo() - 1);

        if (_currentWeapon.getAmmo() <= 0) {
            _arsenal.remove(_currentWeapon);
        }

        // Retour au missile par défaut
        _currentWeapon = _arsenal.get(0);
    }

    public boolean placeTraps(Trap trap, Coords coords) {
        return _grid.placeTrap(trap, coords);
    }

    public boolean hasLost() {
        return _ships.stream().allMatch(Ship::isSunk);
    }

    public Grid getGrid() {
        return _grid;
    }

    public List<Ship> getShips() {
        return _ships;
    }

    public void setShips(List<Ship> ships) {
        this._ships = ships;
    }
    public List<Weapon> getArsenal() { return _arsenal; }
    public void setWeapon(Weapon weapon) { _arsenal.add(weapon); }

    public Weapon getCurrentWeapon() {
        return _currentWeapon;
    }

    public void setCurrentWeapon(Weapon weapon) {
        this._currentWeapon = weapon;
    }

    public int getTornadoTurnsLeft() {
        return _tornadoTurnsLeft;
    }


}