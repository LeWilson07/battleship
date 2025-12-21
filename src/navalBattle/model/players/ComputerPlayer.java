package navalBattle.model.players;

import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;
import navalBattle.model.tray.TileState;

import java.util.Random;


public class ComputerPlayer extends Player {
    private enum Direction {
        RIGHT, LEFT, UP, DOWN
    }
    private static final Direction[] DIRECTIONS = {
            Direction.RIGHT,
            Direction.LEFT,
            Direction.UP,
            Direction.DOWN
    };

    private Coords _firstHit;      // première case touchée
    private Coords _currentHit;    // dernière case touchée
    private Direction _direction; // direction en cours
    private int _directionIndex;  // pour tester les directions

    public ComputerPlayer(Grid grid) {
        super(grid);
        this._firstHit = null;
        this._currentHit = null;
        this._direction = null;
        this._directionIndex = 0;
    }

    public Coords chooseMove(Grid enemyGrid) {

        // MODE POURSUITE
        if (_firstHit != null) {

            // Si aucune direction choisie → on en teste une
            if (_direction == null) {
                while (_directionIndex < DIRECTIONS.length) {
                    Direction dir = DIRECTIONS[_directionIndex];
                    Coords next = nextInDirection(_firstHit, dir);

                    _directionIndex++;

                    if (isValidTarget(enemyGrid, next)) {
                        _direction = dir;
                        _currentHit = _firstHit;
                        return next;
                    }
                }

                // Aucune direction possible → reset
                resetHunt();
            }
            else {
                // Continuer dans la direction courante
                Coords next = nextInDirection(_currentHit, _direction);

                if (isValidTarget(enemyGrid, next)) {
                    return next;
                } else {
                    // Direction épuisée → revenir au point initial
                    _direction = null;
                    _currentHit = _firstHit;
                }
            }
        }

        // MODE CHASSE (aléatoire)
        return randomShot(enemyGrid);
    }

    public void registerHit(Coords c) {
        if (_firstHit == null) {
            _firstHit = c;
            _currentHit = c;
            _directionIndex = 0;
            _direction = null;
        } else {
            _currentHit = c;
        }
    }

    public void resetHunt() {
        _firstHit = null;
        _currentHit = null;
        _direction = null;
        _directionIndex = 0;
    }

    private Coords nextInDirection(Coords c, Direction d) {
        return switch (d) {
            case RIGHT -> new Coords(c.getX() + 1, c.getY());
            case LEFT  -> new Coords(c.getX() - 1, c.getY());
            case UP    -> new Coords(c.getX(), c.getY() - 1);
            case DOWN  -> new Coords(c.getX(), c.getY() + 1);
        };
    }

    private boolean isValidTarget(Grid grid, Coords c) {
        if (c.getX() < 0 || c.getX() >= grid.getSize()
                || c.getY() < 0 || c.getY() >= grid.getSize()) return false;

        TileState s = grid.getTile(c).getState();
        return s == TileState.WATER || s == TileState.SHIPPART
                || s == TileState.TRAP || s == TileState.ISLAND || s == TileState.ISLAND_ITEM;
    }

    private Coords randomShot(Grid grid) {
        Random rand = new Random();
        int x, y;
        TileState stat;

        do {
            x = rand.nextInt(grid.getSize());
            y = rand.nextInt(grid.getSize());
            stat = grid.getTile(new Coords(x, y)).getState();
        } while (stat != TileState.WATER && stat != TileState.SHIPPART
                && stat != TileState.TRAP && stat != TileState.ISLAND && stat != TileState.ISLAND_ITEM);

        return new Coords(x, y);
    }
}