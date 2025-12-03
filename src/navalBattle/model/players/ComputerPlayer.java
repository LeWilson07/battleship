package navalBattle.model.players;

import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;

import java.util.Random;


public class ComputerPlayer extends Player {
    public ComputerPlayer(Grid grid) { super(grid); }

    public Coords chooseMove(Grid enemyGrid) {
        // IA très basique,sans sauce, sans buzz, sans tout : tir aléatoire
        Random rand = new Random();
        int x, y;
        do {
            x = rand.nextInt(enemyGrid.getSize());
            y = rand.nextInt(enemyGrid.getSize());
        } while (false);
        return new Coords(x, y);
    }
}