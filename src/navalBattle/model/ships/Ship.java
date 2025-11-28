package navalBattle.model.ships;

import java.util.ArrayList;
import java.util.List;

public abstract class Ship {
    private final int size;
    private int health;
    private final List<ShipPart> parts;
    public Ship(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("La taille du bateau doit être positive");
        }
        this.size = size;
        this.health = size;
        this.parts = new ArrayList<>();

        //création des parties
        for (int i = 0; i < size; i++) {
            this.parts.add(new ShipPart(this));
        }
    }

    public boolean isSunk() {
        return health <= 0;
    }

    public void registerHit() {
        if (health > 0) {
            health--;
        }
    }

    public int getSize() {
        return size;
    }

    public int getHealth() {
        return health;
    }

    public List<ShipPart> getParts() {
        return parts;
    }
}
