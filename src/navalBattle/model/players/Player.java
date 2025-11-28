package navalBattle.model.players;

import navalBattle.model.objects.Trap;
import navalBattle.model.objects.Weapon;
import navalBattle.model.ships.Orientation;
import navalBattle.model.ships.Ship;
import navalBattle.model.ships.ShipPart;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;

import java.util.List;

public abstract class Player {
    private int _tornadoTurnsLeft;
    private List<Trap> _traps;
    private Grid _grid;
    private List<Weapon> _weapons;
    private List<Ship> _ships;

    public Player() {}

    public void placeShipsRandomly() {}

    public void placeShipManual(Ship ship, Coords coords, Orientation orientation) {
        List<ShipPart> shipParts = ship.getParts();
        int i = 0;
        int[] coordsTile = coords.getCoords();
        for (ShipPart shipPart : shipParts) {
            if (orientation == Orientation.HORIZONTAL) {
                coords.setCoords(coordsTile[0]++, coordsTile[1]);
            } else {
                coords.setCoords(coordsTile[0], coordsTile[1]++);
            }
            _grid.placeShipPart(shipPart, coords);
        }
    }

    public void placeTraps() {}

    public int getTornadoTurnsLeft() {}
}
