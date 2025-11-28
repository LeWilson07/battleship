package navalBattle.model.tray;

import navalBattle.model.GameSettings;
import navalBattle.model.objects.Trap;
import navalBattle.model.ships.ShipPart;
import ships.*;

public class Grid {
    private Tile[][] _cases;

    public Grid(GameSettings settings) {}

    public Tile getCase(Coords coords) {}

    public void placeShipPart(ShipPart shipPart, Coords coords) {}

    public void placeTrap(Trap trap, Coords coords) {}
}
