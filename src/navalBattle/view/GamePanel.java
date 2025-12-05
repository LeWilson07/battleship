package navalBattle.view;

import navalBattle.controller.GameController;
import navalBattle.model.Game;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;
import navalBattle.model.tray.TileState;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GamePanel extends JPanel {
    private final GameController _controller;
    private JPanel _humanGridPanel;
    private JPanel _computerGridPanel;
    private JLabel _statusLabel;
    private int _currentGridSize = -1;

    public GamePanel(GameController controller) {
        this._controller = controller;
        setLayout(new BorderLayout());

        // texte de statut (le truc tout en haut de l'écran la tu connais)
        _statusLabel = new JLabel("Initialisation...");
        _statusLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        _statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        _statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(_statusLabel, BorderLayout.NORTH);

        // zone centrale aka les deux grilles
        JPanel center = new JPanel(new GridLayout(1, 2, 20, 0));
        center.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // initialisation des panels en vif
        _humanGridPanel = new JPanel();
        _computerGridPanel = new JPanel();

        center.add(wrap(_humanGridPanel, "Votre Flotte"));
        center.add(wrap(_computerGridPanel, "Chez le méchant"));
        add(center, BorderLayout.CENTER);
    }

    public void updatePanel(Game game) {
        // maj du message
        _statusLabel.setText(game.getStatusMessage());

        // truc de designer la : on va juste adapter la couleur du texte de défaite ou victoire mdrr
        if (game.getState() == navalBattle.model.GameState.GAME_OVER) {
            _statusLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

            if (game.getStatusMessage().contains("VICTOIRE") || game.getStatusMessage().contains("GAGNÉ")) {
                _statusLabel.setForeground(new Color(0, 150, 0)); // Vert foncé
            } else {
                _statusLabel.setForeground(Color.RED);
            }
        } else {
            // dans le cas ou on relance une partie en gros
            _statusLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
            _statusLabel.setForeground(Color.BLACK);
        }

        // gestion taille de la grille
        int newSize = game.getHumanPlayer().getGrid().getSize();
        if (this._currentGridSize != newSize) {
            updateLayouts(newSize);
            this._currentGridSize = newSize;
        }

        drawGrid(_humanGridPanel, game.getHumanPlayer().getGrid(), false);

        // pr afficher les bateaux dans le cas on ou on a perdu en gros, on voudrait bien voir les bateau de l'adversaire
        boolean hideEnemyBoats = (game.getState() != navalBattle.model.GameState.GAME_OVER);

        drawGrid(_computerGridPanel, game.getComputerPlayer().getGrid(), hideEnemyBoats);
    }
    private void updateLayouts(int size) {
        _humanGridPanel.setLayout(new GridLayout(size, size));
        _computerGridPanel.setLayout(new GridLayout(size, size));
        // On force la validation pour que Swing prenne en compte le changement
        _humanGridPanel.revalidate();
        _computerGridPanel.revalidate();
    }

    private JPanel wrap(JPanel p, String title) {
        JPanel w = new JPanel(new BorderLayout());
        w.add(new JLabel(title, SwingConstants.CENTER), BorderLayout.NORTH);
        w.add(p, BorderLayout.CENTER);
        return w;
    }

    private void drawGrid(JPanel panel, Grid grid, boolean isEnemy) {
        panel.removeAll();

        //normalement updatePanel devrait garantir d'être tjrs sur le bon écran

        for (int y = 0; y < grid.getSize(); y++) {
            for (int x = 0; x < grid.getSize(); x++) {
                JPanel cell = new JPanel();
                cell.setBorder(BorderFactory.createLineBorder(Color.GRAY));

                // on récup l'état en vif
                TileState state = grid.getTile(new Coords(x, y)).getState();

                // azy pour l'instant on met des couleurs pour les cases car j'ai pas de spriiiite
                switch (state) {
                    case WATER -> cell.setBackground(new Color(173, 216, 230));
                    case SHIPPART -> cell.setBackground(isEnemy ? new Color(173, 216, 230) : Color.GRAY);
                    case TRAP -> cell.setBackground(isEnemy ? new Color(173, 216, 230) : new Color(100, 0, 100));
                    case MISS -> cell.setBackground(Color.WHITE);
                    case HIT -> cell.setBackground(Color.ORANGE);
                    case SUNK -> cell.setBackground(Color.RED);
                    case ISLAND -> cell.setBackground(new Color(34, 139, 34));
                    case ISLAND_ITEM -> cell.setBackground(isEnemy ? new Color(34, 139, 34) : new Color(50, 205, 50));
                    case ISLAND_SEARCHED_EMPTY -> cell.setBackground(new Color(107, 142, 35));
                    case ISLAND_SEARCHED_ITEM -> cell.setBackground(Color.YELLOW);
                }

                // interaction avec la grille moment
                if (isEnemy) {
                    final int cx = x; final int cy = y;
                    cell.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mousePressed(MouseEvent e) {
                            _controller.gridClicked(cx, cy);
                        }
                    });
                }
                panel.add(cell);
            }
        }
        panel.revalidate();
        panel.repaint();
    }
}