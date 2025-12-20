package navalBattle.view;

import navalBattle.controller.GameController;
import navalBattle.model.Game;
import navalBattle.model.objects.Weapon;
import navalBattle.model.players.Player;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;
import navalBattle.model.tray.TileState;

import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel implements GridObserver, GameInfoObserver {
    private final GameController _controller;
    private JLabel _statusLabel;

    private JPanel _arsenalPanel;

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

        _arsenalPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        _arsenalPanel.setBorder(BorderFactory.createTitledBorder("Arsenal"));
        add(_arsenalPanel, BorderLayout.SOUTH);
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

        // On utilise la méthode unique dès le début
        updateWeaponsPanel(game.getHumanPlayer());
    }

    private void updateWeaponsPanel(Player player) {
        _arsenalPanel.removeAll();

        if (player != null && player.getArsenal() != null) {
            for (Weapon w : player.getArsenal()) {

                // Gestion du Label (Infini ou Nombre)
                String label = w.getName() + " (" + (w.getAmmo() == -1 ? "Infini" : w.getAmmo()) + ")";
                JButton btn = new JButton(label);

                // estion des Couleurs (Priorité à la sélection)
                if (w == player.getCurrentWeapon()) {
                    // Arme sélectionnée : Vert vif + Bordure épaisse
                    btn.setBackground(new Color(144, 238, 144));
                    btn.setBorder(BorderFactory.createLineBorder(new Color(0, 100, 0), 2));
                    btn.setFont(btn.getFont().deriveFont(Font.BOLD));
                }
                else if (!w.getClass().getSimpleName().contains("Basic")) {
                    // Armes spéciales non sélectionnées : Violet clair
                    btn.setBackground(new Color(230, 230, 250));
                    btn.setBorder(UIManager.getBorder("Button.border")); // Bordure normale
                }
                else {
                    // Missile de base non sélectionné
                    btn.setBackground(UIManager.getColor("Button.background"));
                    btn.setBorder(UIManager.getBorder("Button.border"));
                }

                // Action
                btn.addActionListener(e -> {
                    if (w.hasAmmo()) {
                        _controller.onWeaponSelect(w);
                        // On force le rafraîchissement immédiat pour voir la sélection verte
                        updateWeaponsPanel(player);
                    } else {
                        Toolkit.getDefaultToolkit().beep();
                    }
                });

                _arsenalPanel.add(btn);
            }
        }
        _arsenalPanel.revalidate();
        _arsenalPanel.repaint();
    }

    @Override
    public void onArsenalChanged(Player player) {
        // Appelé quand on loot ou qu'on tire
        updateWeaponsPanel(player);
    }

    @Override
    public void onTurnChanged(Player currentPlayer) {
        if(currentPlayer == _game.getHumanPlayer()) {
            _statusLabel.setForeground(new Color(0, 100, 0));
            _statusLabel.setText(_statusLabel.getText() + " (À VOUS)");

            // Appelé au début du tour
            updateWeaponsPanel(currentPlayer);
        } else {
            _statusLabel.setForeground(Color.RED);
        }
    }


    public void showRestartButton() {
        // On enlève le panneau des armes (BorderLayout.SOUTH)
        if (_arsenalPanel != null) {
            remove(_arsenalPanel);
        }

        // On crée un gros bouton bien visible
        JButton restartBtn = new JButton("RECOMMENCER UNE PARTIE");
        restartBtn.setFont(new Font("SansSerif", Font.BOLD, 20));
        restartBtn.setBackground(new Color(50, 205, 50)); // Vert Lime
        restartBtn.setForeground(Color.WHITE);
        restartBtn.setFocusPainted(false);
        restartBtn.setPreferredSize(new Dimension(200, 60));

        restartBtn.addActionListener(e -> {
            // On remet l'arsenal pour la prochaine fois (important sinon tu comprends pas pk ça marche pas pendant 30min genre!)
            remove(restartBtn);
            add(_arsenalPanel, BorderLayout.SOUTH);
            _controller.restart();
        });

        add(restartBtn, BorderLayout.SOUTH);
        revalidate();
        repaint();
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
                case ISLAND_ITEM -> color = new Color(34, 139, 34);

                // Ici tes couleurs pour le feedback visuel du trésor
                case ISLAND_SEARCHED_EMPTY -> color = new Color(139,69,19);
                case ISLAND_SEARCHED_ITEM -> color = Color.YELLOW; // Trésor trouvé !

                default -> color = Color.BLACK;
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