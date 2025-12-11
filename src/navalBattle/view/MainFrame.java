package navalBattle.view;

import navalBattle.controller.GameController;
import navalBattle.controller.ShipPlacementController;
import navalBattle.model.Game;
import navalBattle.model.GameState;
import navalBattle.model.ships.Ship;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame implements GameObserver {

    private final CardLayout _cardLayout;
    private final JPanel _mainContainer;
    private final ConfigPanel _configPanel;
    private final GamePanel _gamePanel;
    private  PlacementGridPanel _placementPanel;
    private ShipPlacementController _shipPlacementController;
    private GameController _controller;

    public MainFrame(Game game, GameController controller) {
        game.addObserver(this);

        setTitle("Bataille Navale");
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        _controller = controller;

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
        } else if (state == GameState.PLACEMENT) {
            _shipPlacementController = new ShipPlacementController(); // champ à ajouter à MainFrame
            _placementPanel = new PlacementGridPanel(game.getHumanPlayer(), _shipPlacementController, _controller);

            // panneau de sélection à gauche
            JPanel left = new JPanel();
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
            for (Ship s : game.getHumanPlayer().getShips()) {
                JButton btn = new JButton("bato" + " (" + s.getSize() + ")");
                btn.addActionListener(ev -> {
                    _shipPlacementController.selectShip(s);
                    _placementPanel.requestFocusInWindow();
                    _placementPanel.repaint();
                });
                left.add(btn);
            }
            // bouton pour tourner
            JButton rotate = new JButton("Rotate (R)");
            rotate.addActionListener(ev -> { _shipPlacementController.toggleOrientation(); _placementPanel.repaint(); });
            left.add(rotate);

            // ajouter left & placementPanel dans un panel central
            JPanel wrapper = new JPanel(new BorderLayout());
            wrapper.add(left, BorderLayout.WEST);
            wrapper.add(_placementPanel, BorderLayout.CENTER);

            _mainContainer.add(wrapper, GameState.PLACEMENT.toString());


            _cardLayout.show(_mainContainer, GameState.PLACEMENT.toString());
        } else {
            // qu'on joue ou qu'on ait fini, on reste sur l'écran de jeu
            _cardLayout.show(_mainContainer, GameState.PLAYING.toString());

            // et on met à jour le panneau (pour afficher le message de victoire/défaite)
            _gamePanel.updatePanel(game);
        }
    }
}