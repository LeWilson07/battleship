package navalBattle.model;

public class Game {
    private HumanPlayer _player1;
    private ComputerPlayer _player2;

    public Game(GameSettings settings) {}

    public void startGame() {}

    public void nextTurn() {}

    public void performAttack(Player attacker, Player target, Coords coords, Weapon weapon) {}

    public boolean checkEndGame() {}
}
