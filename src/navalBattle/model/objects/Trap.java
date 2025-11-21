package navalBattle.model.objects;

public abstract class Trap {
    public Trap() {}

    public void onHit(Game game, Player attacker, Player owner, Coords coords) {}
}
