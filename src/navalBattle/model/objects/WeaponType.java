package navalBattle.model.objects;

public enum WeaponType {
    MISSILE("Missile Simple"),
    BOMB("Bombe"),
    SONAR("Sonar");

    private final String _name;

    WeaponType(String name) {
        this._name = name;
    }

    public String getName() {
        return _name;
    }
}