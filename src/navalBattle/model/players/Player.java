package navalBattle.model.players;

import navalBattle.model.objects.*;
import navalBattle.model.ships.*;
import navalBattle.model.tray.Grid;

import java.util.List;

public abstract class Player {
    private int _tornadoTurnsLeft;
    private List<Trap> _traps;
    private Grid _grid;
    private List<Weapon> _weapons;
    private List<Ship> _ships;

    public Player() {}

    public void placeShips() {}

    public void placeTraps() {}
}
