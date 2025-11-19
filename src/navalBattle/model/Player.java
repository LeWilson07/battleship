package navalBattle.model;

import navalBattle.model.objects.*;
import navalBattle.model.ships.*;

import java.util.List;

public abstract class Player {
    private int tornadoTurnsLeft;
    private List<Trap> _traps;
    private Grid _grid;
    private List<Weapon> _weapons;
    private List<Ship> _ships;

    public Player() {}

    public void placeShips() {}

    public void placeTraps() {}
}
