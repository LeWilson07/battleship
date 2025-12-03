package navalBattle.model.ships;

import java.util.ArrayList;
import java.util.List;

public abstract class Ship {
    private final int size;
    private int health;
    private final List<ShipPart> parts;

    public Ship(int size) {
        this.size = size;
        this.health = size;
        this.parts = new ArrayList<>();
        for (int i = 0; i < size; i++) parts.add(new ShipPart(this));
    }

    public int getSize() { return size; }
    public boolean isSunk() { return health <= 0; }

    public void registerHit() {
        if (health > 0) health--;
    }
    public List<ShipPart> getParts() { return parts; }
}
