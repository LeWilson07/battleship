package navalBattle.view;

import navalBattle.model.GameState;

public interface GameStateObserver {
    void onGameStateChanged(GameState newState);
    void onGameOver(boolean playerWon);

}
