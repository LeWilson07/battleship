package navalBattle.model.tray;

import navalBattle.model.objects.Trap;
import navalBattle.model.ships.ShipPart;

public class Tile {
    private TileState state;
    private ShipPart _shipPart;
    private Trap _trap;

    public Tile() {
        state = TileState.WATER;
        _shipPart = null;
        _trap = null;
    }

    public void setState(TileState state) {
        this.state = state;
    }

    public TileState getState() {
        return state;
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