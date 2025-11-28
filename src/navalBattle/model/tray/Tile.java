package navalBattle.model.tray;

import navalBattle.model.objects.Trap;
import navalBattle.model.ships.ShipPart;

public class Tile {
    private TileState _caseState;
    private ShipPart _shipPart;
    private Trap _trap;

    public Tile() {
        _caseState = TileState.WATER;
        _shipPart = null;
        _trap = null;
    }

    public void setState(TileState state) {
        _caseState = state;
    }

    public TileState getState() {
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