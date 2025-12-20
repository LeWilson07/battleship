package navalBattle.view;

import navalBattle.controller.GameController;
import navalBattle.model.Game;
import navalBattle.model.players.Player;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;
import navalBattle.model.tray.TileState;

import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel implements GridObserver, GameInfoObserver {
    private final GameController _controller;
    private JLabel _statusLabel;

    // g remplacer mes panel par des jbutton car c logique pour le coup
    private JButton[][] _humanCells;
    private JButton[][] _computerCells;

    private JPanel _humanGridPanel;
    private JPanel _computerGridPanel;

    private Game _game;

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

    public void initGrids(Game game) {
        this._game = game;
        int size = game.getHumanPlayer().getGrid().getSize();

        _humanCells = new JButton[size][size];
        _computerCells = new JButton[size][size];

        buildGridPanel(_humanGridPanel, _humanCells, size, false);
        buildGridPanel(_computerGridPanel, _computerCells, size, true);

        refreshFullGrid(game.getHumanPlayer().getGrid(), _humanCells, false);
        refreshFullGrid(game.getComputerPlayer().getGrid(), _computerCells, true);
    }

    @Override
    public void onGridCellChanged(Grid grid, Coords c) {
        boolean isEnemy = (grid == _game.getComputerPlayer().getGrid());
        updateSingleCell(grid, c, isEnemy);
    }

    @Override
    public void onMessageChanged(String message) {
        _statusLabel.setText(message);
    }

    @Override
    public void onTurnChanged(Player currentPlayer) {
        if(currentPlayer == _game.getHumanPlayer()) {
            _statusLabel.setForeground(new Color(0, 100, 0));
            _statusLabel.setText(_statusLabel.getText() + " (À VOUS)");
        } else {
            _statusLabel.setForeground(Color.RED);
        }
    }

    private void buildGridPanel(JPanel panel, JButton[][] cellsArray, int size, boolean isEnemy) {
        panel.removeAll();
        panel.setLayout(new GridLayout(size, size));

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                JButton btn = new JButton();

                btn.setPreferredSize(new Dimension(30, 30));
                btn.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                btn.setOpaque(true);
                btn.setFocusPainted(false);

                if (isEnemy) {
                    final int cx = x; final int cy = y;
                    btn.addActionListener(e -> _controller.gridClicked(cx, cy));

                    btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                } else {
                    btn.setEnabled(false);
                }

                cellsArray[x][y] = btn;
                panel.add(btn);
            }
        }
        panel.revalidate();
        panel.repaint();
    }

    private void updateSingleCell(Grid grid, Coords c, boolean isEnemy) {
        JButton[][] targetArray = isEnemy ? _computerCells : _humanCells;
        if (targetArray == null || c.getX() >= targetArray.length) return;

        TileState state = grid.getTile(c).getState();
        boolean hideShips = isEnemy && (state == TileState.SHIPPART);
        updateColor(targetArray[c.getX()][c.getY()], state, hideShips);
    }

    private void refreshFullGrid(Grid grid, JButton[][] cellsArray, boolean isEnemy) {
        for(int x=0; x<grid.getSize(); x++){
            for(int y=0; y<grid.getSize(); y++){
                TileState state = grid.getTile(new Coords(x,y)).getState();
                boolean hideShips = isEnemy && (state == TileState.SHIPPART || state == TileState.TRAP);
                updateColor(cellsArray[x][y], state, hideShips);
            }
        }
    }

    private void updateColor(JButton cell, TileState state, boolean hide) {
        Color color;

        if(hide) {
            color = new Color(173, 216, 230); // EAU
        } else {
            switch (state) {
                case WATER -> color = new Color(173, 216, 230);
                case SHIPPART -> color = Color.GRAY;
                case MISS -> color = Color.WHITE;
                case HIT -> color = Color.ORANGE;
                case SUNK -> color = Color.RED;
                case TRAP -> color = new Color(100, 0, 100);
                case ISLAND -> color = new Color(34, 139, 34);
                case ISLAND_SEARCHED_EMPTY -> color = new Color(139,69,19);
                case ISLAND_SEARCHED_ITEM -> color = Color.YELLOW;
                default -> color = Color.BLACK;
                // faudra surement d'autre type dans l'énum plus tard
            }
        }

        cell.setBackground(color);

        if (state == TileState.HIT || state == TileState.SUNK || state == TileState.MISS) {
            cell.setEnabled(false);
        }
    }

    public void showAll(Game game) {
        refreshFullGrid(game.getComputerPlayer().getGrid(), _computerCells, false);
    }

    private JPanel wrap(JPanel p, String title) {
        JPanel w = new JPanel(new BorderLayout());
        w.add(new JLabel(title, SwingConstants.CENTER), BorderLayout.NORTH);
        w.add(p, BorderLayout.CENTER);
        return w;
    }
}