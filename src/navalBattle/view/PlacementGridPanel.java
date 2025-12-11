package navalBattle.view;

import navalBattle.controller.ShipPlacementController;
import navalBattle.model.Game;
import navalBattle.model.players.Player;
import navalBattle.model.ships.Orientation;
import navalBattle.model.ships.Ship;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class PlacementGridPanel extends JPanel {
    private final Player _player;
    private final Grid _grid;
    private final ShipPlacementController _placementController;
    private int _cellSize;

    private Point hoverPoint = null;

    public PlacementGridPanel(Player player, ShipPlacementController placementController) {
        this._player = player;
        this._grid = _player.getGrid();
        this._placementController = placementController;

        setPreferredSize(new Dimension(400, 400));
        setFocusable(true);
        requestFocusInWindow();

        addMouseListener(mouseClickListener);
        addMouseMotionListener(mouseMoveListener);
        addKeyListener(keyListener);
    }

    // clic -> pose le bateau sélectionné
    private final MouseAdapter mouseClickListener = new MouseAdapter() {
        @Override
        public void mousePressed(MouseEvent e) {
            Ship s = _placementController.getSelectedShip();
            if (s == null) return;

            int x = e.getX() / _cellSize;
            int y = e.getY() / _cellSize;

            boolean ok = _player.placeShipManual(s, new Coords(x, y), _placementController.getOrientation());

            if (ok) {
                // si posé, on désélectionne
                _placementController.clearSelection();
                repaint();

                // si tous posés -> signaler le game (si tu veux démarrer direct)
                boolean allPlaced = _player.getShips().stream().allMatch(Ship::isPlaced);
                if (allPlaced && _player instanceof navalBattle.model.players.HumanPlayer) {
                    // on peut envoyer un event, appeler directement game.setState(...) via controller
                    // laisse le GameController gérer ça : par ex GameController.finishPlacement()
                    // je donne une impl en bas pour GameController + Game.
                }
            } else {
                System.out.println("Impossible de placer le bateau ici.");
            }
        }
    };

    private final MouseAdapter mouseMoveListener = new MouseAdapter() {
        @Override
        public void mouseMoved(MouseEvent e) {
            hoverPoint = e.getPoint();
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

        // background + grille
        for (int y = 0; y < _grid.getSize(); y++) {
            for (int x = 0; x < _grid.getSize(); x++) {
                g.setColor(new Color(173, 216, 230));
                g.fillRect(x * _cellSize, y * _cellSize, _cellSize, _cellSize);
                g.setColor(Color.GRAY);
                g.drawRect(x * _cellSize, y * _cellSize, _cellSize, _cellSize);
            }
        }

        // bateaux déjà posés (dessiner toutes les cases du bateau)
        for (Ship ship : _player.getShips()) {
            if (!ship.isPlaced()) continue;
            Coords start = ship.getCoords();
            Orientation ori = ship.getOrientation();
            g.setColor(Color.DARK_GRAY);
            for (int i = 0; i < ship.getSize(); i++) {
                int px = start.getX() + (ori == Orientation.HORIZONTAL ? i : 0);
                int py = start.getY() + (ori == Orientation.VERTICAL ? i : 0);
                if (px < 0 || py < 0 || px >= _grid.getSize() || py >= _grid.getSize()) continue;
                g.fillRect(px * _cellSize, py * _cellSize, _cellSize, _cellSize);
                g.setColor(Color.BLACK);
                g.drawRect(px * _cellSize, py * _cellSize, _cellSize, _cellSize);
            }
        }

        // prévisualisation du bateau sélectionné sous la souris
        Ship selected = _placementController.getSelectedShip();
        if (selected != null && hoverPoint != null) {
            int cx = hoverPoint.x / _cellSize;
            int cy = hoverPoint.y / _cellSize;
            Orientation ori = _placementController.getOrientation();

            boolean ok = _grid.canPlaceShip(selected, new Coords(cx, cy), ori);
            Color col = ok ? new Color(0, 255, 0, 120) : new Color(255, 0, 0, 120);
            g.setColor(col);

            for (int i = 0; i < selected.getSize(); i++) {
                int px = cx + (ori == Orientation.HORIZONTAL ? i : 0);
                int py = cy + (ori == Orientation.VERTICAL ? i : 0);
                if (px < 0 || py < 0 || px >= _grid.getSize() || py >= _grid.getSize()) continue;
                g.fillRect(px * _cellSize, py * _cellSize, _cellSize, _cellSize);
            }
        }
    }
}
