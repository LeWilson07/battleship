package navalBattle.model.ships;


public class ShipFactory {

    public static Ship createShip(ShipType type) {
        if (type == null) {
            throw new IllegalArgumentException("ShipType cannot be null");
        }

        return switch (type) {
            case AIRCRAFT_CARRIER -> new AircraftCarrier();
            case CRUISER -> new Cruiser();
            case DESTROYER -> new Destroyer();
            case SUBMARINE -> new Submarine();
            case TORPEDO_BOAT -> new TorpedoBoat();
            default -> throw new IllegalArgumentException("Unknown ShipType: " + type);
        };
    }
}
