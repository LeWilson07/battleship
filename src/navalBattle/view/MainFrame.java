package navalBattle.view;

import navalBattle.controller.GameController;
import navalBattle.model.Game;
import navalBattle.model.GameState;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame implements GameObserver {

    private final CardLayout _cardLayout;
    private final JPanel _mainContainer;
    private final ConfigPanel _configPanel;
    private final GamePanel _gamePanel;

    public MainFrame(Game game, GameController controller) {
        game.addObserver(this);

        setTitle("Bataille Navale");
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        _cardLayout = new CardLayout();
        _mainContainer = new JPanel(_cardLayout);

        _configPanel = new ConfigPanel(controller);
        _gamePanel = new GamePanel(controller);

        // On ajoute les panneaux
        _mainContainer.add(_configPanel, GameState.CONFIGURATION.toString());
        _mainContainer.add(_gamePanel, GameState.PLAYING.toString());

        add(_mainContainer);
        update(game);
        setVisible(true);
    }

    @Override
    public void update(Game game) {
        GameState state = game.getState();


        if (state == GameState.CONFIGURATION) {
            _cardLayout.show(_mainContainer, GameState.CONFIGURATION.toString());
        } else {
            // qu'on joue ou qu'on ait fini, on reste sur l'écran de jeu
            _cardLayout.show(_mainContainer, GameState.PLAYING.toString());

            // et on met à jour le panneau (pour afficher le message de victoire/défaite)
            _gamePanel.updatePanel(game);
        }
    }
}