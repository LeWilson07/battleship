import navalBattle.controller.GameController;
import navalBattle.model.Game;
import navalBattle.view.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Game game = new Game();

            GameController controller = new GameController(game);


            MainFrame view = new MainFrame(game, controller);

        });
    }
}