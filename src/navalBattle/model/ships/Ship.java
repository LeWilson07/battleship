package navalBattle.model.ships;

import navalBattle.model.tray.Coords;

import java.util.ArrayList;
import java.util.List;

public abstract class Ship {
    private final int size;
    private int health;
    private final ShipType type;
    private final List<ShipPart> parts;
    private Coords _coords;
    private boolean placed = false;
    private Orientation orientation;

    public Ship(ShipType type) {
        this.size = type.getSize();
        this.health = size;
        this.type = type;
        this.parts = new ArrayList<>();
        for (int i = 0; i < size; i++) parts.add(new ShipPart(this));
        _coords = null;
    }

    public int getSize() { return size; }
    public boolean isSunk() { return health <= 0; }

    public void registerHit() {
        if (health > 0) health--;
    }
    public List<ShipPart> getParts() { return parts; }

    public Coords getCoords() { return _coords; }
    public void setCoords(Coords coords) { _coords = coords; }

    public boolean isPlaced() { return placed; }
    public void setPlaced(boolean b) { placed = b; }
    public ShipType getType() { return type; }

    public Orientation getOrientation() { return orientation; }
    public void setOrientation(Orientation o) { this.orientation = o; }
}
