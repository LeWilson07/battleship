package navalBattle.view;

import navalBattle.model.GameState;
import navalBattle.model.players.Player;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;

public interface GameObserver {
    // Changement d'écran (Config -> Jeu -> Fin)
    void onGameStateChanged(GameState newState);

    // Changement de tour
    void onTurnChanged(Player currentPlayer);

    // Une case spécifique a changé
    void onGridCellChanged(Grid grid, Coords c);

    // Message de statut
    void onMessageChanged(String message);

    // Fin de partie
    void onGameOver(boolean playerWon);
}
