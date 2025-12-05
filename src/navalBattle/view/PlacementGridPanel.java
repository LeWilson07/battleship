package navalBattle.view;

import navalBattle.controller.ShipPlacementController;
import navalBattle.model.players.Player;
import navalBattle.model.ships.Orientation;
import navalBattle.model.ships.Ship;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PlacementGridPanel extends JPanel {
    private final Grid _grid;
    private Player _player;
    private final ShipPlacementController _placementController;
    private int _cellSize;

    public PlacementGridPanel(Player player, ShipPlacementController ctrl) {
        _player = player;
        _grid = _player.getGrid();
        this._placementController = ctrl;

        setLayout(null); // nécessaire pour positionner les bateaux graphiques
        setPreferredSize(new Dimension(400, 400));

        addMouseListener(mouseClickListener);
        addMouseMotionListener(mouseMoveListener);
    }

    private Point hoverPoint = null;

    private final MouseAdapter mouseClickListener = new MouseAdapter() {

        @Override
        public void mousePressed(MouseEvent e) {
            Ship b = _placementController.getSelectedShip();
            if (b == null) return;

            int x = e.getX() / _cellSize;
            int y = e.getY() / _cellSize;

            boolean ok = _player.placeShipManual(b, new Coords(x,y), _placementController.getOrientation());

            if (ok) {
                // On valide → on redessine
                repaint();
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

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        _cellSize = Math.min(getWidth(), getHeight()) / _grid.getSize();

        // grille
        for (int y = 0; y < _grid.getSize(); y++) {
            for (int x = 0; x < _grid.getSize(); x++) {
                g.setColor(Color.CYAN);
                g.fillRect(x * _cellSize, y * _cellSize, _cellSize, _cellSize);
                g.setColor(Color.GRAY);
                g.drawRect(x * _cellSize, y * _cellSize, _cellSize, _cellSize);
            }
        }

        // bateaux déjà posés
        for (Ship b : _player.getShips()) {
            g.setColor(Color.DARK_GRAY);
            for (Coords c : b.getCoords()) {
                g.fillRect(c.getX() * _cellSize, c.getY() * _cellSize, _cellSize, _cellSize);
            }
        }

        // prévisualisation
        Ship selected = _placementController.getSelectedShip();
        if (selected != null && hoverPoint != null) {
            int cx = hoverPoint.x / _cellSize;
            int cy = hoverPoint.y / _cellSize;

            boolean ok = _grid.canPlaceShip(selected, new Coords(cx,cy), _placementController.getOrientation());
            g.setColor(ok ? new Color(0, 255, 0, 100) : new Color(255, 0, 0, 100));

            for (int i = 0; i < selected.getSize(); i++) {
                int px = cx + (_placementController.getOrientation() == Orientation.HORIZONTAL ? i : 0);
                int py = cy + (_placementController.getOrientation() == Orientation.VERTICAL ? i : 0);

                g.fillRect(px * _cellSize, py * _cellSize, _cellSize, _cellSize);
            }
        }
    }
}

