package navalBattle.view;

import navalBattle.controller.GameController;
import navalBattle.controller.ShipPlacementController;
import navalBattle.model.Game;
import navalBattle.model.GameState;
import navalBattle.model.players.Player;
import navalBattle.model.ships.Ship;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;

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
    private final Game _game;

    public MainFrame(Game game, GameController controller) {
        this._game = game;
        game.addObserver(this); // On s'abonne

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
        setVisible(true);
    }

    // --- IMPLEMENTATION OBSERVER ---
    public void onGameStateChanged(GameState newState) {
        if (newState == GameState.PLAYING) {
            // Initialisation unique de la grille quand on lance le jeu
            _gamePanel.initGrids(_game);
            _cardLayout.show(_mainContainer, GameState.PLAYING.toString());
        } else if (newState == GameState.PLACEMENT) {
            _shipPlacementController = new ShipPlacementController(); // champ à ajouter à MainFrame
            _placementPanel = new PlacementGridPanel(_game.getHumanPlayer(), _shipPlacementController, _controller);

            // panneau de sélection à gauche
            JPanel left = new JPanel();
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
            for (Ship s : _game.getHumanPlayer().getShips()) {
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
            rotate.addActionListener(ev -> {
                _shipPlacementController.toggleOrientation();
                _placementPanel.repaint();
            });
            left.add(rotate);

            // ajouter left & placementPanel dans un panel central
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
    public void onGridCellChanged(Grid grid, Coords c) {
        // On détermine si c'est la grille ennemie ou joueur en comparant les objets
        // (Ou plus simplement : si c'est la grid du computer -> isEnemy = true)
        boolean isEnemyGrid = (grid == _game.getComputerPlayer().getGrid());

        _gamePanel.updateSingleCell(grid, c, isEnemyGrid);
    }

    @Override
    public void onMessageChanged(String message) {
        _gamePanel.updateMessage(message);
    }

    @Override
    public void onTurnChanged(Player currentPlayer) {
        // Optionnel : Changer la couleur du texte ou ajouter un indicateur visuel
        if(currentPlayer == _game.getHumanPlayer()) {
            _gamePanel.updateMessage("À vous de jouer !");
        }
    }

    @Override
    public void onGameOver(boolean playerWon) {
        _gamePanel.showAll(_game); // On montre où étaient les bateaux de l'IA
        String msg = playerWon ? "VICTOIRE !" : "DÉFAITE...";
        JOptionPane.showMessageDialog(this, msg);
    }
}