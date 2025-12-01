package navalBattle.model.tray;

import navalBattle.model.GameSettings;
import navalBattle.model.objects.Trap;
import navalBattle.model.ships.Orientation;
import navalBattle.model.ships.ShipPart;

public class Grid {
    private Tile[][] _cases;
    private int _size;

    public Grid(GameSettings settings) {
        for (int i=0; i<settings.getGridSize(); i++) {
            for (int j=0; j<settings.getGridSize(); j++) {
                _cases[i][j] = new Tile();
            }
        }
        _size = settings.getGridSize();
    }

    public int getSize() { return _size; }

    public Tile getTile(Coords coords) {
        int[] coord = coords.getCoords();
        return _cases[coord[0]][coord[1]];
    }

    public boolean placeShipPart(ShipPart shipPart, Coords coords) {
        int[] coord = coords.getCoords();
        if (_cases[coord[0]][coord[1]].getState() == TileState.WATER) {
            _cases[coord[0]][coord[1]].setShipPart(shipPart);
            _cases[coord[0]][coord[1]].setState(TileState.SHIPPART);
            return true;
        }
        return false;
    }

    public boolean placeTrap(Trap trap, Coords coords) {
        int[] coord = coords.getCoords();
        if (_cases[coord[0]][coord[1]].getState() == TileState.WATER) {
            _cases[coord[0]][coord[1]].setTrap(trap);
            _cases[coord[0]][coord[1]].setState(TileState.TRAP);
            return true;
        }
        return false;
    }

    public boolean deployableBoat(Coords coords, Orientation orientation, int shipSize) {
        int[] coordsTile = coords.getCoords();
        if (orientation == Orientation.HORIZONTAL) {
            int horizontalPlacement = coordsTile[0] + shipSize;
            int verticalPlacement = coordsTile[1];
            return ( (0 <= horizontalPlacement) && (horizontalPlacement <= _size) && (0 <= verticalPlacement) && (verticalPlacement <= _size) );
        }
        else {
            int horizontalPlacement = coordsTile[0];
            int verticalPlacement = coordsTile[1] + shipSize;
            return ( (0 <= horizontalPlacement) && (horizontalPlacement <= _size) && (0 <= verticalPlacement) && (verticalPlacement <= _size) );
        }
    }
}
