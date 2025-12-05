package navalBattle.controller;

import navalBattle.model.ships.Orientation;
import navalBattle.model.ships.Ship;

public class ShipPlacementController {
    private Ship _ShipToPlace = null;
    private Orientation _orientation = Orientation.HORIZONTAL;

    public void selectShip(Ship b) {
        this._ShipToPlace = b;
    }

    public Ship getSelectedShip() {
        return _ShipToPlace;
    }

    public Orientation getOrientation() {
        return _orientation;
    }

    public void toggleOrientation() {
        _orientation = (_orientation == Orientation.HORIZONTAL ? Orientation.VERTICAL : Orientation.HORIZONTAL);
    }
}
