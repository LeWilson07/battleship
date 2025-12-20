package navalBattle.model.objects;

import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;
import navalBattle.model.tray.Tile;
import navalBattle.model.tray.TileState;
import java.util.ArrayList;
import java.util.List;

public class Sonar extends Weapon {

    public Sonar() {
        super(WeaponType.SONAR, 1);
    }

    @Override
    public boolean requiresSubmarine() {
        return true;
    }

    @Override
    public List<Coords> use(Grid grid, Coords coords) {
        int scanCount = 0;

        for (int xOffset = -1; xOffset <= 1; xOffset++) {
            for (int yOffset = -1; yOffset <= 1; yOffset++) {
                Coords target = new Coords(coords.getX() + xOffset, coords.getY() + yOffset);
                if (grid.isValidCoords(target)) {
                    TileState s = grid.getTile(target).getState();
                    if (s == TileState.SHIPPART || s == TileState.HIT || s == TileState.SUNK) {
                        scanCount++;
                    }
                }
            }
        }

        this._lastFeedback = "SONAR : " + scanCount + " case(s) occupée(s) détectée(s).";

        List<Coords> dummy = new ArrayList<>();
        dummy.add(coords);
        return dummy;
    }

    @Override
    protected void applyHit(Grid grid, Coords c, List<Coords> impacted) {
    }
}