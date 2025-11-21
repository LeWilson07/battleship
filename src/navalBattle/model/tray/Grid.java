package navalBattle.model.tray;

import navalBattle.model.GameSettings;
import ships.*;

public class Grid {
    private Case[][] _cases;

    public Grid(GameSettings settings) {}

    public Case getCase(Coords coords) {}

    public void placeShipPart(ShipPart shipPart, Coords coords) {}

    public void placeTrap(Trap trap, Coords coords) {}
}
