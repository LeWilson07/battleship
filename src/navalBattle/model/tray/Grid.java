package navalBattle.model.tray;

import navalBattle.model.GameSettings;
import navalBattle.model.objects.Trap;
import navalBattle.model.ships.ShipPart;

public class Grid {
    private Tile[][] _cases;

    public Grid(GameSettings settings) {
        for (int i=0; i<settings.getGridSize(); i++) {
            for (int j=0; j<settings.getGridSize(); j++) {
                _cases[i][j] = new Tile();
            }
        }
    }

    public Tile getCase(Coords coords) {
        int[] coord = coords.getCoords();
        return _cases[coord[0]][coord[1]];
    }

    public boolean placeShipPart(ShipPart shipPart, Coords coords) {
        int[] coord = coords.getCoords();
        if (_cases[coord[0]][coord[1]].getState() == CaseState.WATER) {
            _cases[coord[0]][coord[1]].setShipPart(shipPart);
            _cases[coord[0]][coord[1]].setState(CaseState.SHIPPART);
            return true;
        }
        return false;
    }

    public boolean placeTrap(Trap trap, Coords coords) {
        int[] coord = coords.getCoords();
        if (_cases[coord[0]][coord[1]].getState() == CaseState.WATER) {
            _cases[coord[0]][coord[1]].setTrap(trap);
            _cases[coord[0]][coord[1]].setState(CaseState.TRAP);
            return true;
        }
        return false;
    }
}
