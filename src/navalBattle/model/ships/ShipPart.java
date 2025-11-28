package navalBattle.model.ships;

public class ShipPart {
    private final Ship parentShip;
    public ShipPart(Ship parent) {
        if (parent == null) {
            throw new IllegalArgumentException("Le bateau parent ne peut pas être NULL");
        }
        this.parentShip = parent;
    }

    public Ship getParentShip() {
        return parentShip;
    }
}
