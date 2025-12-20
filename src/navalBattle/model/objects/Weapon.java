package navalBattle.model.objects;

import navalBattle.model.ships.Orientation;
import navalBattle.model.ships.Ship;
import navalBattle.model.ships.ShipPart;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;
import navalBattle.model.tray.Tile;
import navalBattle.model.tray.TileState;

import java.util.List;

public abstract class Weapon {
    protected int _ammo;
    protected String _name;
    protected WeaponType _type;
    protected String _lastFeedback = null;

    public Weapon(WeaponType type, int defaultAmmo) {
        this._type = type;
        this._ammo = defaultAmmo;
    }

    public abstract List<Coords> use(Grid grid, Coords coords);

    protected void applyHit(Grid grid, Coords c, List<Coords> impacted) {
        Tile tile = grid.getTile(c);
        if (tile == null) return;

        TileState current = tile.getState();

        if (current == TileState.HIT || current == TileState.MISS || current == TileState.SUNK ||
                current == TileState.ISLAND_SEARCHED_EMPTY || current == TileState.ISLAND_SEARCHED_ITEM) {
            return;
        }

        if (current == TileState.WATER || current == TileState.TRAP) {
            tile.setState(TileState.MISS);
        }
        else if (current == TileState.SHIPPART) {
            tile.setState(TileState.HIT);

            ShipPart part = tile.getShipPart();
            if (part != null) {
                Ship ship = part.getParentShip();
                ship.registerHit();

                if (ship.isSunk()) {
                    markShipAsSunk(grid, ship, impacted);
                }
            }
        }
        else if (current == TileState.ISLAND) {
            tile.setState(TileState.ISLAND_SEARCHED_EMPTY);
        }
        else if (current == TileState.ISLAND_ITEM) {
            tile.setState(TileState.ISLAND_SEARCHED_ITEM);
        }
    }

    private void markShipAsSunk(Grid grid, Ship ship, List<Coords> impacted) {
        Coords start = ship.getCoords();
        Orientation ori = ship.getOrientation();
        int size = ship.getSize();

        for (int i = 0; i < size; i++) {
            int x = start.getX() + (ori == Orientation.HORIZONTAL ? i : 0);
            int y = start.getY() + (ori == Orientation.VERTICAL ? i : 0);

            Coords partCoords = new Coords(x, y);
            Tile t = grid.getTile(partCoords);

            if (t != null) {
                t.setState(TileState.SUNK);


                impacted.add(partCoords);
            }
        }
    }

    public boolean requiresSubmarine() {
        return false;
    }

    public String getLastFeedback() {
        return _lastFeedback;
    }


    public boolean hasAmmo() { return _ammo == -1 || _ammo > 0; }

    public void decrementAmmo() {
        if (_ammo > 0) _ammo--;
    }

    public int getAmmo() { return _ammo; }
    public void setAmmo(int ammo) {
        _ammo = ammo;
    }

    public WeaponType getType() {
        return _type;
    }
    public String getName() {
        return _type.getName();
    }


}