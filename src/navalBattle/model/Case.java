package navalBattle.model;

public class Case {
    private boolean _isEmpty;
    private boolean _isShipPart;
    public Case() {
        _isEmpty = true;
        _isShipPart = false;
    }

    public boolean isEmpty() { return _isEmpty; }

    public boolean isShipPart() { return _isShipPart; }

    public void setShipPart() {
        _isShipPart = true;
        _isEmpty = false;
    }
}