package navalBattle.model.objects;

import navalBattle.model.Game;
import navalBattle.model.players.Player;
import navalBattle.model.tray.Coords;

public abstract class Trap {
    public Trap() {}

    public void onHit(Game game, Player attacker, Player owner, Coords coords) {}
}
