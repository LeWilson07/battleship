package navalBattle.model.tray;

public class Coords {
    private int _x;
    private int _y;
    public Coords(int x, int y) {
        _x = x;
        _y = y;
    }
    public void setCoords(int x, int y) {
        _x = x;
        _y = y;
    }
    public int[] getCoords() {
        int[] coords = {_x,_y};
        return coords;
    }

    public int getX() {
        return _x;
    }

    public int getY(){
        return _y;
    }
    @Override
    public String toString() { return "[" + (char)('A' + _y) + (_x + 1) + "]"; }

}
