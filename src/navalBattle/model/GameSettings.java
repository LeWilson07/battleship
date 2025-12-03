package navalBattle.model;

import navalBattle.model.ships.ShipType;
import java.util.Map;

public class GameSettings {
    private int gridSize;
    private boolean isIslandMode;
    private Map<ShipType, Integer> shipConfig;

    public GameSettings(int gridSize, boolean isIslandMode, Map<ShipType, Integer> shipConfig) {
        this.gridSize = gridSize;
        this.isIslandMode = isIslandMode;
        this.shipConfig = shipConfig;
    }

    public int getGridSize() {
        return gridSize;
    }

    public boolean isIslandMode() {
        return isIslandMode;
    }

    public Map<ShipType, Integer> getShipConfig() {
        return shipConfig;
    }

    public int getCountForShip(ShipType type) {
        return shipConfig.getOrDefault(type, 0);
    }
}