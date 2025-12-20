package navalBattle.model.objects;

import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;
import java.util.ArrayList;
import java.util.List;

public class BasicMissile extends Weapon {

    public BasicMissile() {
        super(WeaponType.MISSILE, -1);
    }

    @Override
    public List<Coords> use(Grid grid, Coords coords) {
        List<Coords> impacted = new ArrayList<>();

        if (grid.isValidCoords(coords)) {
            applyHit(grid, coords, impacted);

            impacted.add(coords);

        }
        return impacted;
    }
}