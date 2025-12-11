package navalBattle.controller;

import navalBattle.model.ships.Orientation;
import navalBattle.model.ships.Ship;

public class ShipPlacementController {
    private Ship _selectedShip = null;
    private Orientation _orientation = Orientation.HORIZONTAL;

    public void selectShip(Ship s) { _selectedShip = s; }
    public Ship getSelectedShip() { return _selectedShip; }
    public void clearSelection() { _selectedShip = null; }

    public Orientation getOrientation() { return _orientation; }
    public void toggleOrientation() {
        _orientation = (_orientation == Orientation.HORIZONTAL) ? Orientation.VERTICAL : Orientation.HORIZONTAL;
    }
}
