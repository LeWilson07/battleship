package navalBattle.model.tray;

import navalBattle.model.objects.Trap;
import navalBattle.model.ships.ShipPart;

public class Tile {
    private CaseState _caseState;
    private ShipPart _shipPart;
    private Trap _trap;

    public Tile() {
        _caseState = CaseState.WATER;
        _shipPart = null;
        _trap = null;
    }

    public void setState(CaseState state) {
        _caseState = state;
    }

    public CaseState getState() {
        return _caseState;
    }

    public void setShipPart(ShipPart shipPart) {
        _shipPart = shipPart;
    }

    public ShipPart getShipPart() {
        return _shipPart;
    }

    public void setTrap(Trap trap) {
        _trap = trap;
    }

    public Trap getTrap() {
        return _trap;
    }
}