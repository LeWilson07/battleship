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

    public static String checkConfigurationRules(int size, Map<ShipType, Integer> shipCounts) {

        if (size < 6 || size > 10) {
            return "La taille de la grille doit être comprise entre 6 et 10.";
        }

        int totalOccupiedCells = 0;
        for (Map.Entry<ShipType, Integer> entry : shipCounts.entrySet()) {
            if (entry.getValue() > 0) {
                totalOccupiedCells += entry.getValue() * entry.getKey().getSize();
            }
        }

        if (totalOccupiedCells == 0) {
            return "Il faut au moins un bateau pour jouer !";
        }

        if (totalOccupiedCells > 35) {
            return "Trop de bateaux ! (" + totalOccupiedCells + "/35 cases).";
        }

        return null;
    }
}