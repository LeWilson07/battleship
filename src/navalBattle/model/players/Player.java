package navalBattle.model.players;

import navalBattle.model.objects.Trap;
import navalBattle.model.objects.Weapon;
import navalBattle.model.ships.Orientation;
import navalBattle.model.ships.Ship;
import navalBattle.model.ships.ShipPart;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;

import java.util.List;
import java.util.Random;

public abstract class Player {
    private int _tornadoTurnsLeft;
    private List<Trap> _traps;
    private Grid _grid;
    private List<Weapon> _weapons;
    private List<Ship> _ships;

    public Player(List<Trap> traps, Grid grid, List<Weapon> weapons, List<Ship> ships) {
        _tornadoTurnsLeft = 0;
        _traps = traps;
        _grid = grid;
        _weapons = weapons;
        _ships = ships;
    }

    public void placeShipsRandomly() {  // y'a pas de vérification pour savoir si on est sur de l'eau donc on suppose qu'on créer les bateaux en premiers
        Random rand = new Random();
        Coords coords;
        for (Ship ship : _ships) {
            int randomOrientation = rand.nextInt((1 - 0) + 1) + 0; // on choisi un nombre au hasard entre 0 et 1 pour savoir si on prend horizontal ou vertical
            int min = 0;
            int max = _grid.getSize() - ship.getSize();
            if (randomOrientation == 0) {   // on est horizontal
                coords = new Coords(rand.nextInt((max - min) + 1) + min, rand.nextInt((_grid.getSize() - min) + 1) + min);
            }
            else {
                coords = new Coords(rand.nextInt((_grid.getSize() - min) + 1) + min, rand.nextInt((max - min) + 1) + min);
            }

            List<ShipPart> shipParts = ship.getParts();
            int[] coordsTile = coords.getCoords();
            for (ShipPart shipPart : shipParts) {
                if (randomOrientation == 0) {
                    coords.setCoords(coordsTile[0], coordsTile[1]);
                    coordsTile[0]++;
                } else {
                    coords.setCoords(coordsTile[0], coordsTile[1]);
                    coordsTile[1]++;
                }
                _grid.placeShipPart(shipPart, coords);
            }
        }
    }

    public boolean placeShipManual(Ship ship, Coords coords, Orientation orientation) {
        if (!_grid.deployableBoat(coords, orientation, ship.getSize())) { return false; }

        List<ShipPart> shipParts = ship.getParts();
        int[] coordsTile = coords.getCoords();
        for (ShipPart shipPart : shipParts) {
            if (orientation == Orientation.HORIZONTAL) {
                coords.setCoords(coordsTile[0], coordsTile[1]);
                coordsTile[0]++;
            } else {
                coords.setCoords(coordsTile[0], coordsTile[1]);
                coordsTile[1]++;
            }
            _grid.placeShipPart(shipPart, coords);
        }
        return true;
    }

    public boolean placeTraps(Trap trap, Coords coords) {
        return _grid.placeTrap(trap, coords);
    }

    public int getTornadoTurnsLeft() { return -1; // à modifier}
}
