package navalBattle.model.players;

import navalBattle.model.objects.BasicMissile;
import navalBattle.model.objects.Trap;
import navalBattle.model.objects.Weapon;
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
    private List<Weapon> _weapons;
    protected Weapon _currentWeapon;
    protected int _tornadoTurnsLeft;

    public Player(Grid grid) {
        this._grid = grid;
        this._ships = new ArrayList<>();
        this._traps = new ArrayList<>();
        this._weapons = new ArrayList<>();
        this._currentWeapon = new BasicMissile();
        this._tornadoTurnsLeft = 0;
        initializeShips();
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
        Random rand = new Random();
        for (Ship ship : _ships) {
            boolean placed = false;
            // on essaie tant que le bateau n'est pas placé correctement
            while (!placed) {
                int x = rand.nextInt(_grid.getSize());
                int y = rand.nextInt(_grid.getSize());
                Orientation ori = rand.nextBoolean() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
                Coords c = new Coords(x, y);

                // on utilise can place ship pour vérif
                if (_grid.canPlaceShip(ship, c, ori)) {
                    _grid.placeShip(ship, c, ori);
                    placed = true;
                }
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

    public boolean placeTraps(Trap trap, Coords coords) {
        return _grid.placeTrap(trap, coords);
    }

    public boolean hasLost() {
        // retourne vrai si tous les bateaux sont coulés
        return _ships.stream().allMatch(Ship::isSunk);
    }

    public Grid getGrid() {
        return _grid;
    }

    public List<Ship> getShips() {
        return _ships;
    }

    public void setWeapon(Weapon weapon) { _weapons.add(weapon); System.out.println("AAAAAAAAAAAAAAAAA"); }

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