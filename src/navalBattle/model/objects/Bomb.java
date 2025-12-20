package navalBattle.model.objects;

import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;
import java.util.ArrayList;
import java.util.List;

public class Bomb extends Weapon {

    public Bomb() {
        super(WeaponType.BOMB, 1);
    }

    @Override
    public List<Coords> use(Grid grid, Coords coords) {
        List<Coords> impactedTiles = new ArrayList<>();

        int[][] offsets = {
                {0, 0}, {0, -1}, {0, 1}, {-1, 0}, {1, 0}
        };

        for (int[] offset : offsets) {
            int targetX = coords.getX() + offset[0];
            int targetY = coords.getY() + offset[1];
            Coords impactCoords = new Coords(targetX, targetY);

            if (grid.isValidCoords(impactCoords)) {
                applyHit(grid, impactCoords, impactedTiles);

                impactedTiles.add(impactCoords);
            }
        }
        return impactedTiles;
    }
}