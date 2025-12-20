package navalBattle.view;

import navalBattle.model.players.Player;

public interface GameInfoObserver {
    void onTurnChanged(Player currentPlayer);
    void onMessageChanged(String message);

    void onArsenalChanged(Player player);
}
