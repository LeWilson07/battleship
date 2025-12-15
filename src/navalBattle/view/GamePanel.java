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
    private JLabel _statusLabel;

    // On stocke les références directes aux cellules graphiques
    private JPanel[][] _humanCells;
    private JPanel[][] _computerCells;

    private JPanel _humanGridPanel;
    private JPanel _computerGridPanel;

    public GamePanel(GameController controller) {
        this._controller = controller;
        setLayout(new BorderLayout());

        _statusLabel = new JLabel("En attente...");
        _statusLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        _statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(_statusLabel, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 20, 0));
        _humanGridPanel = new JPanel();
        _computerGridPanel = new JPanel();

        center.add(wrap(_humanGridPanel, "Votre Flotte"));
        center.add(wrap(_computerGridPanel, "Zone Ennemie"));
        add(center, BorderLayout.CENTER);
    }

    // Appelé une seule fois au début de la partie (GameState -> PLAYING)
    public void initGrids(Game game) {
        int size = game.getHumanPlayer().getGrid().getSize();

        // Initialisation des tableaux de stockage
        _humanCells = new JPanel[size][size];
        _computerCells = new JPanel[size][size];

        // Construction graphique unique
        buildGridPanel(_humanGridPanel, _humanCells, size, false);
        buildGridPanel(_computerGridPanel, _computerCells, size, true);

        // Premier remplissage des couleurs
        refreshFullGrid(game.getHumanPlayer().getGrid(), _humanCells, false);
        refreshFullGrid(game.getComputerPlayer().getGrid(), _computerCells, true);
    }

    // Construction de la grille (Layout + Listeners)
    private void buildGridPanel(JPanel panel, JPanel[][] cellsArray, int size, boolean isEnemy) {
        panel.removeAll();
        panel.setLayout(new GridLayout(size, size));

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                JPanel cell = new JPanel();
                cell.setBorder(BorderFactory.createLineBorder(Color.GRAY));

                // On ajoute le listener seulement si c'est l'ennemi
                if (isEnemy) {
                    final int cx = x; final int cy = y;
                    cell.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mousePressed(MouseEvent e) {
                            _controller.gridClicked(cx, cy);
                        }
                    });
                }

                cellsArray[x][y] = cell; // On sauvegarde la référence !
                panel.add(cell);
            }
        }
        panel.revalidate();
    }

    // Mise à jour d'UNE SEULE case
    public void updateSingleCell(Grid grid, Coords c, boolean isEnemy) {
        JPanel[][] targetArray = isEnemy ? _computerCells : _humanCells;

        // Sécurité
        if (targetArray == null || c.getX() >= targetArray.length) return;

        TileState state = grid.getTile(c).getState();
        // Pour l'ennemi, on cache les bateaux non touchés
        boolean hideShips = isEnemy && (state == TileState.SHIPPART);

        updateColor(targetArray[c.getX()][c.getY()], state, hideShips);
    }

    private void refreshFullGrid(Grid grid, JPanel[][] cellsArray, boolean isEnemy) {
        for(int x=0; x<grid.getSize(); x++){
            for(int y=0; y<grid.getSize(); y++){
                TileState state = grid.getTile(new Coords(x,y)).getState();
                boolean hideShips = isEnemy && (state == TileState.SHIPPART || state == TileState.TRAP);
                updateColor(cellsArray[x][y], state, hideShips);
            }
        }
    }

    private void updateColor(JPanel cell, TileState state, boolean hide) {
        if(hide) {
            cell.setBackground(new Color(173, 216, 230)); // Eau cachée
            return;
        }

        switch (state) {
            case WATER -> cell.setBackground(new Color(173, 216, 230));
            case SHIPPART -> cell.setBackground(Color.GRAY);
            case MISS -> cell.setBackground(Color.WHITE);
            case HIT -> cell.setBackground(Color.ORANGE);
            case SUNK -> cell.setBackground(Color.RED);
            case TRAP -> cell.setBackground(new Color(100, 0, 100));
            // ... autres cas île ...
            default -> cell.setBackground(Color.BLACK);
        }
        cell.repaint(); // On redessine juste ce petit carré
    }

    public void updateMessage(String msg) {
        _statusLabel.setText(msg);
    }

    // Révéler tout à la fin
    public void showAll(Game game) {
        refreshFullGrid(game.getComputerPlayer().getGrid(), _computerCells, false); // false = ne plus cacher
    }

    private JPanel wrap(JPanel p, String title) {
        JPanel w = new JPanel(new BorderLayout());
        w.add(new JLabel(title, SwingConstants.CENTER), BorderLayout.NORTH);
        w.add(p, BorderLayout.CENTER);
        return w;
    }
}