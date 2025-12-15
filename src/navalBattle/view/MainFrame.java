package navalBattle.view;

import navalBattle.controller.GameController;
import navalBattle.model.Game;
import navalBattle.model.GameState;
import navalBattle.model.players.Player;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame implements GameObserver {

    private final CardLayout cardLayout;
    private final JPanel mainContainer;
    private final ConfigPanel configPanel;
    private final GamePanel gamePanel;
    private final Game game;

    public MainFrame(Game game, GameController controller) {
        this.game = game;
        game.addObserver(this); // On s'abonne

        setTitle("Bataille Navale");
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        configPanel = new ConfigPanel(controller);
        gamePanel = new GamePanel(controller);

        mainContainer.add(configPanel, GameState.CONFIGURATION.toString());
        mainContainer.add(gamePanel, GameState.PLAYING.toString());

        add(mainContainer);
        setVisible(true);
    }

    // --- IMPLEMENTATION OBSERVER ---

    @Override
    public void onGameStateChanged(GameState newState) {
        if (newState == GameState.PLAYING) {
            // Initialisation unique de la grille quand on lance le jeu
            gamePanel.initGrids(game);
            cardLayout.show(mainContainer, GameState.PLAYING.toString());
        } else if (newState == GameState.CONFIGURATION) {
            cardLayout.show(mainContainer, GameState.CONFIGURATION.toString());
        }
    }

    @Override
    public void onGridCellChanged(Grid grid, Coords c) {
        // On détermine si c'est la grille ennemie ou joueur en comparant les objets
        // (Ou plus simplement : si c'est la grid du computer -> isEnemy = true)
        boolean isEnemyGrid = (grid == game.getComputerPlayer().getGrid());

        gamePanel.updateSingleCell(grid, c, isEnemyGrid);
    }

    @Override
    public void onMessageChanged(String message) {
        gamePanel.updateMessage(message);
    }

    @Override
    public void onTurnChanged(Player currentPlayer) {
        // Optionnel : Changer la couleur du texte ou ajouter un indicateur visuel
        if(currentPlayer == game.getHumanPlayer()) {
            gamePanel.updateMessage("À vous de jouer !");
        }
    }

    @Override
    public void onGameOver(boolean playerWon) {
        gamePanel.showAll(game); // On montre où étaient les bateaux de l'IA
        String msg = playerWon ? "VICTOIRE !" : "DÉFAITE...";
        JOptionPane.showMessageDialog(this, msg);
    }
}