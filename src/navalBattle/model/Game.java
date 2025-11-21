package navalBattle.model;

import navalBattle.model.players.ComputerPlayer;
import navalBattle.model.players.HumanPlayer;
import navalBattle.model.players.Player;
import navalBattle.model.tray.Coords;

public class Game {
    private HumanPlayer _player1;
    private ComputerPlayer _player2;

    public Game(GameSettings settings) {}

    public void startGame() {}

    public void nextTurn() {}

    public void performAttack(Player attacker, Player target, Coords coords, Weapon weapon) {}

    public boolean checkEndGame() {}
}
