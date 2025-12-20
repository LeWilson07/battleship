package navalBattle.view;

import navalBattle.controller.GameController;
import navalBattle.controller.ShipPlacementController;
import navalBattle.model.Game;
import navalBattle.model.GameState;
import navalBattle.model.ships.Ship;


import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame implements GameStateObserver {

    private final CardLayout _cardLayout;
    private final JPanel _mainContainer;
    private final ConfigPanel _configPanel;
    private final GamePanel _gamePanel;
    private PlacementGridPanel _placementPanel;
    private ShipPlacementController _shipPlacementController;

    private GameController _controller;
    private final Game _game;

    public MainFrame(Game game, GameController controller) {
        this._game = game;
        this._controller = controller;

        game.addStateObserver(this);

        _configPanel = new ConfigPanel(controller);
        _gamePanel = new GamePanel(controller);

        game.addGridObserver(_gamePanel);
        game.addInfoObserver(_gamePanel);

        setTitle("Bataille Navale");
        setSize(1100, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        _cardLayout = new CardLayout();
        _mainContainer = new JPanel(_cardLayout);

        _mainContainer.add(_configPanel, GameState.CONFIGURATION.toString());
        _mainContainer.add(_gamePanel, GameState.PLAYING.toString());

        add(_mainContainer);
        setVisible(true);
    }


    @Override
    public void onGameStateChanged(GameState newState) {
        if (newState == GameState.PLAYING) {
            _gamePanel.initGrids(_game);
            _cardLayout.show(_mainContainer, GameState.PLAYING.toString());

        } else if (newState == GameState.PLACEMENT) {
            _shipPlacementController = new ShipPlacementController();
            _placementPanel = new PlacementGridPanel(_game.getHumanPlayer(), _shipPlacementController, _controller);

            JPanel left = new JPanel();
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
            left.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

            left.add(new JLabel("Sélectionnez :"));
            left.add(Box.createVerticalStrut(10));

            for (Ship s : _game.getHumanPlayer().getShips()) {
                JButton btn = new JButton(s.getClass().getSimpleName() + " (" + s.getSize() + ")");
                btn.setAlignmentX(Component.LEFT_ALIGNMENT);
                btn.addActionListener(ev -> {
                    _shipPlacementController.selectShip(s);
                    _placementPanel.requestFocusInWindow();
                    _placementPanel.repaint();
                });
                left.add(btn);
                left.add(Box.createVerticalStrut(5));
            }

            left.add(Box.createVerticalStrut(20));
            JButton rotate = new JButton("Pivoter (Touche R)");
            rotate.addActionListener(ev -> {
                _shipPlacementController.toggleOrientation();
                _placementPanel.repaint();
            });
            left.add(rotate);

            JPanel wrapper = new JPanel(new BorderLayout());
            wrapper.add(left, BorderLayout.WEST);
            wrapper.add(_placementPanel, BorderLayout.CENTER);

            _mainContainer.add(wrapper, GameState.PLACEMENT.toString());
            _cardLayout.show(_mainContainer, GameState.PLACEMENT.toString());

        } else if (newState == GameState.CONFIGURATION) {
            _cardLayout.show(_mainContainer, GameState.CONFIGURATION.toString());
        }
    }


    @Override
    public void onGameOver(boolean playerWon) {
        _gamePanel.showAll(_game);

        String msg = playerWon ? "BRAVO ! VOUS AVEZ GAGNÉ !" : "PERDU... L'IA A GAGNÉ.";
        JOptionPane.showMessageDialog(this, msg);

        _gamePanel.showRestartButton();
    }
}