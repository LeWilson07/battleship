package navalBattle.view;

import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;

public interface GridObserver {
        void onGridCellChanged(Grid grid, Coords c);

}
