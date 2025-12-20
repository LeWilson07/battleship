package navalBattle.view;

import navalBattle.controller.ItemPlacementController;
import navalBattle.controller.ShipPlacementController;
import navalBattle.controller.GameController;
import navalBattle.model.objects.Bomb;
import navalBattle.model.objects.Sonar;
import navalBattle.model.players.Player;
import navalBattle.model.ships.Orientation;
import navalBattle.model.ships.Ship;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;
import navalBattle.model.tray.TileState;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class PlacementGridPanel extends JPanel {
    private final Player _player;
    private final Grid _grid;
    private final ShipPlacementController _placementController;
    private final GameController _gameController;
    private ItemPlacementController _itemController;
    private boolean _placingItems = false;
    private JPanel _itemButtonPanel;

    private int _cellSize;
    private Point _hoverPoint = null;

    public PlacementGridPanel(Player player, ShipPlacementController placementController, GameController gameController) {
        this._player = player;
        this._grid = player.getGrid();
        this._placementController = placementController;
        this._gameController = gameController;

        setLayout(new BorderLayout());

        // Zone de placement
        PlacementCanvas canvas = new PlacementCanvas();
        add(canvas, BorderLayout.CENTER);

        // Bouton "Valider placement"
        JButton validateBtn = new JButton("Valider le placement");
        validateBtn.addActionListener(e -> {
            boolean allPlaced = _player.getShips().stream().allMatch(Ship::isPlaced);

            if (!allPlaced) {
                JOptionPane.showMessageDialog(this,
                        "Vous devez placer tous vos bateaux avant de valider !",
                        "Placement incomplet",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (_gameController.getSettings().isIslandMode()) {
                enableItemPlacement(new ItemPlacementController());
                return;
            }

            _gameController.finishPlacement();
        });

        add(validateBtn, BorderLayout.SOUTH);

        _itemButtonPanel = new JPanel(new FlowLayout());

        JButton bombBtn = new JButton("Bombe");
        bombBtn.addActionListener(e -> {
            if (_itemController != null) {
                _itemController.selectItem(new Bomb());
                requestFocusInWindow();
            }
        });

        JButton sonarBtn = new JButton("Sonar");
        sonarBtn.addActionListener(e -> {
            if (_itemController != null) {
                _itemController.selectItem(new Sonar());
                requestFocusInWindow();
            }
        });

        _itemButtonPanel.add(bombBtn);
        _itemButtonPanel.add(sonarBtn);

        // caché tant qu'on n'est pas en mode items
        _itemButtonPanel.setVisible(false);

        add(_itemButtonPanel, BorderLayout.NORTH);
    }

    public void enableItemPlacement(ItemPlacementController controller) {
        this._itemController = controller;
        this._placingItems = true;
        _itemButtonPanel.setVisible(true);
        repaint();
    }

    private class PlacementCanvas extends JPanel {

        public PlacementCanvas() {
            setPreferredSize(new Dimension(400, 400));
            setFocusable(true);

            addMouseListener(mouseClickListener);
            addMouseMotionListener(mouseMoveListener);
            addKeyListener(keyListener);
        }

        private final MouseAdapter mouseClickListener = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // Sécurité aussi ici pour le clic
                if (_cellSize == 0) return;

                int x = e.getX() / _cellSize;
                int y = e.getY() / _cellSize;

                // Vérif limites
                if (x < 0 || x >= _grid.getSize() || y < 0 || y >= _grid.getSize()) return;

                Coords c = new Coords(x, y);

                // --- PLACEMENT ITEMS ---
                if (_placingItems) {
                    if (!_itemController.canPlace()) return;

                    boolean ok = _grid.placeWeapon(c, _itemController.getSelectedItem());

                    if (ok) {
                        _itemController.consume();
                        repaint();

                        if (_itemController.isFinished()) {
                            _gameController.finishItemPlacement();
                        }
                    }
                    return;
                }

                // --- PLACEMENT BATEAUX ---
                Ship s = _placementController.getSelectedShip();
                if (s == null) return;

                if (s.getCoords() != null) {
                    _player.cleanShip(s,s.getOrientation());
                }
                boolean ok = _player.placeShipManual(s, new Coords(x, y), _placementController.getOrientation());

                if (!ok) {
                    System.out.println("Impossible de placer le bateau ici.");
                    return;
                }

                s.setPlaced(true);
                s.setCoords(new Coords(x, y));
                s.setOrientation(_placementController.getOrientation());

                _placementController.clearSelection();
                repaint();
            }
        };

        private final MouseAdapter mouseMoveListener = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                _hoverPoint = e.getPoint();
                repaint();
            }
        };

        private final KeyAdapter keyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    _placementController.toggleOrientation();
                    repaint();
                }
            }
        };

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (_grid == null) return;

            _cellSize = Math.max(1, Math.min(getWidth(), getHeight()) / _grid.getSize());

            // 1) Dessin de la grille
            for (int y = 0; y < _grid.getSize(); y++) {
                for (int x = 0; x < _grid.getSize(); x++) {

                    TileState state = _grid.getTile(new Coords(x, y)).getState();
                    Color color;

                    switch (state) {
                        case WATER -> color = new Color(173, 216, 230);
                        case SHIPPART -> color = Color.GRAY;
                        case MISS -> color = Color.WHITE;
                        case HIT -> color = Color.ORANGE;
                        case SUNK -> color = Color.RED;
                        case TRAP -> color = new Color(100, 0, 100);
                        case ISLAND -> color = new Color(34, 139, 34);
                        case ISLAND_ITEM -> color = Color.BLACK;
                        default -> color = Color.BLACK;
                    }

                    g.setColor(color);
                    g.fillRect(x * _cellSize, y * _cellSize, _cellSize, _cellSize);

                    g.setColor(Color.GRAY);
                    g.drawRect(x * _cellSize, y * _cellSize, _cellSize, _cellSize);
                }
            }

            // 2) Prévisualisation du bateau
            Ship selected = _placementController.getSelectedShip();
            if (selected != null && _hoverPoint != null) {
                int cx = _hoverPoint.x / _cellSize;
                int cy = _hoverPoint.y / _cellSize;
                Orientation ori = _placementController.getOrientation();

                boolean ok = _grid.canPlaceShip(selected, new Coords(cx, cy), ori);
                Color previewColor = ok
                        ? new Color(0, 255, 0, 120)
                        : new Color(255, 0, 0, 120);

                g.setColor(previewColor);

                for (int i = 0; i < selected.getSize(); i++) {
                    int px = cx + (ori == Orientation.HORIZONTAL ? i : 0);
                    int py = cy + (ori == Orientation.VERTICAL ? i : 0);

                    // Ici tu avais déjà une vérif de bornes (px < size), donc pas de crash
                    if (px >= 0 && py >= 0 && px < _grid.getSize() && py < _grid.getSize()) {
                        g.fillRect(px * _cellSize, py * _cellSize, _cellSize, _cellSize);
                    }
                }
            }

            if (_placingItems && _itemController.getSelectedItem() != null && _hoverPoint != null) {
                int cx = _hoverPoint.x / _cellSize;
                int cy = _hoverPoint.y / _cellSize;

                // On vérifie que la souris est bien DANS la grille avant de demander la case (bug de golmon)
                if (cx >= 0 && cx < _grid.getSize() && cy >= 0 && cy < _grid.getSize()) {

                    Coords c = new Coords(cx, cy);

                    boolean ok = _grid.getTile(c).getState() == TileState.ISLAND;

                    g.setColor(ok
                            ? new Color(0, 255, 0, 120)
                            : new Color(255, 0, 0, 120));

                    g.fillRect(cx * _cellSize, cy * _cellSize, _cellSize, _cellSize);
                }
            }
        }
    }
}