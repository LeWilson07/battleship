package navalBattle.model.ships;

public enum ShipType {
    // On définit la taille directement ici
    AIRCRAFT_CARRIER(5),
    CRUISER(4),
    DESTROYER(3),
    SUBMARINE(3),
    TORPEDO_BOAT(2);

    private final int size;

    ShipType(int size) {
        this.size = size;
    }

    public int getSize() {
        return size;
    }
}