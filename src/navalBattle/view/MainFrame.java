package navalBattle.view;

import navalBattle.controller.GameController;
import navalBattle.model.Game;
import navalBattle.model.GameState;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame implements GameObserver {

    private final CardLayout cardLayout;
    private final JPanel mainContainer;
    private final ConfigPanel configPanel;
    private final GamePanel gamePanel;

    public MainFrame(Game game, GameController controller) {
        game.addObserver(this);

        setTitle("Bataille Navale");
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        configPanel = new ConfigPanel(controller);
        gamePanel = new GamePanel(controller);

        // On ajoute les panneaux
        mainContainer.add(configPanel, GameState.CONFIGURATION.toString());
        mainContainer.add(gamePanel, GameState.PLAYING.toString());

        add(mainContainer);
        update(game);
        setVisible(true);
    }

    @Override
    public void update(Game game) {
        GameState state = game.getState();


        if (state == GameState.CONFIGURATION) {
            cardLayout.show(mainContainer, GameState.CONFIGURATION.toString());
        } else {
            // qu'on joue ou qu'on ait fini, on reste sur l'écran de jeu
            cardLayout.show(mainContainer, GameState.PLAYING.toString());

            // et on met à jour le panneau (pour afficher le message de victoire/défaite)
            gamePanel.updatePanel(game);
        }
    }
}