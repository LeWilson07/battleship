package navalBattle.model.tray;

import navalBattle.model.GameSettings;
import navalBattle.model.objects.Trap;
import navalBattle.model.objects.Weapon;
import navalBattle.model.ships.Orientation;
import navalBattle.model.ships.Ship;
import navalBattle.model.ships.ShipPart;

import java.util.ArrayList;
import java.util.List;

public class Grid {
    private final int _size;
    private final Tile[][] _tiles;

    public Grid(GameSettings settings) {
        this._size = settings.getGridSize();
        this._tiles = new Tile[_size][_size];
        for (int i = 0; i < settings.getGridSize(); i++) {
            for (int j = 0; j < settings.getGridSize(); j++) {
                _tiles[i][j] = new Tile();
            }
        }
        if (settings.isIslandMode()) { this.initIsland(); }
    }

    public Grid(int size) {
        this._size = size;
        this._tiles = new Tile[_size][_size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                _tiles[i][j] = new Tile();
            }
        }
    }

    public int getSize() { return _size; }

    public Tile getTile(Coords coords) {
        if (!isValidCoords(coords)) return null;
        return _tiles[coords.getX()][coords.getY()];
    }

    public boolean isValidCoords(Coords coords) {
        return coords.getX() >= 0 && coords.getX() < _size &&
                coords.getY() >= 0 && coords.getY() < _size;
    }


    public List<Coords> receiveShot(Coords coords, Weapon weapon) {
        if (!isValidCoords(coords)) return new ArrayList<>();

        return weapon.use(this, coords);
    }

    public boolean placeShipPart(ShipPart shipPart, Coords coords) {
        if (!isValidCoords(coords)) return false;

        Tile tile = getTile(coords);
        if (tile.getState() == TileState.WATER) {
            tile.setShipPart(shipPart);
            tile.setState(TileState.SHIPPART);
            return true;
        }
        return false;
    }

    public void placeShip(Ship ship, Coords start, Orientation orientation) {
        int x = start.getX();
        int y = start.getY();

        for (ShipPart part : ship.getParts()) {
            Coords current = new Coords(x, y);
            placeShipPart(part, current);

            if (orientation == Orientation.HORIZONTAL) x++;
            else y++;
        }
        ship.setCoords(start);
        ship.setOrientation(orientation);
    }


    public boolean canPlaceShip(Ship ship, Coords start, Orientation orientation) {
        int shipSize = ship.getSize();

        for (int i = 0; i < shipSize; i++) {
            int x = start.getX() + (orientation == Orientation.HORIZONTAL ? i : 0);
            int y = start.getY() + (orientation == Orientation.VERTICAL ? i : 0);
            Coords currentCoords = new Coords(x, y);

            if (!isValidCoords(currentCoords)) {
                return false;
            }

            Tile tile = getTile(currentCoords);
            if (tile == null || tile.getShipPart() != null) {
                return false;
            }

            if (tile.getState() == TileState.ISLAND) {
                return false;
            }
        }
        return true;
    }

    public boolean placeTrap(Trap trap, Coords coords) {
        int x = coords.getX();
        int y = coords.getY();

        if (_tiles[x][y].getState() == TileState.WATER) {
            _tiles[x][y].setTrap(trap);
            _tiles[x][y].setState(TileState.TRAP);
            return true;
        }
        return false;
    }


    public boolean deployableBoat(Coords coords, Orientation orientation, int shipSize) {
        int[] coordsTile = coords.getCoords();

        if (orientation == Orientation.HORIZONTAL) {
            int horizontalPlacement = coordsTile[0] + shipSize;
            int verticalPlacement = coordsTile[1];
            // on vérifie si on ne dépasse pas de la grille
            if ( (0 <= horizontalPlacement) && (horizontalPlacement <= _size) && (0 <= verticalPlacement) && (verticalPlacement < _size) ) { // Correction <= _size index out of bounds potentiel
                // on vérifie si y'a que de l'eau
                for (int i=coordsTile[0]; i<horizontalPlacement; i++) {
                    // Utilise isValidCoords pour être sûr
                    if (i >= _size) return false;
                    if (_tiles[i][verticalPlacement].getState() != TileState.WATER) { return false; }
                }
            } else { return false; }
        }
        else {
            int horizontalPlacement = coordsTile[0];
            int verticalPlacement = coordsTile[1] + shipSize;
            // on vérifie si on ne dépasse pas de la grille
            if ( (0 <= horizontalPlacement) && (horizontalPlacement < _size) && (0 <= verticalPlacement) && (verticalPlacement <= _size) ) {
                // on vérifie si y'a que de l'eau
                for (int j=coordsTile[1]; j<verticalPlacement; j++) {
                    if (j >= _size) return false;
                    if (_tiles[horizontalPlacement][j].getState() != TileState.WATER) { return false; }
                }
            } else { return false; }
        }
        return true;
    }

    public void cleanShipPart(Coords coords) {
        Tile tile = getTile(coords);
        tile.setShipPart(null);
        tile.setState(TileState.WATER);
    }

    public void initIsland()
    {
        for (int i=1; i<5; i++)
        {
            for (int j=1; j<5; j++)
            {
                _tiles[i][j].setState(TileState.ISLAND);
            }
        }
    }

    public boolean placeWeapon(Coords coords, Weapon weapon)
    {
        Tile tile = getTile(coords);
        if (tile.getState() == TileState.ISLAND) {
            tile.setState(TileState.ISLAND_ITEM);
            tile.setWeapon(weapon);
            return true;
        }
        return false;
    }
}