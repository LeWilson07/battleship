package navalBattle.model.objects;

import navalBattle.model.Game;
import navalBattle.model.players.Player;
import navalBattle.model.tray.Coords;

public abstract class Weapon {
    private boolean isUsed;

    public Weapon() {}

    public abstract void use(Game game, Player attacker, Player target, Coords coords);
}
