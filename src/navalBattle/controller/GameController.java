package navalBattle.controller;

import navalBattle.model.Game;
import navalBattle.model.GameSettings;
import navalBattle.model.tray.Coords;

public class GameController {
    private final Game game;
    private GameSettings _settings;
    public GameController(Game game) {
        this.game = game;
    }

    public void validateSettings(GameSettings settings) {
        System.out.println("Configuration validée : Grid " + settings.getGridSize() + "x" + settings.getGridSize());
        _settings = settings;

        // jcrois le nom il parle de lui même
        game.initializeGame(settings);
    }

    public GameSettings getSettings() { return _settings; }

    public void gridClicked(int x, int y) {
        // sah c'est juste du debug en détente
        System.out.println("CLIC REÇU en : " + x + ", " + y);

        // baaaam on joue
        game.processHumanAttack(new Coords(x, y));
    }

    public void finishPlacement() {
        game.finishPlacement(_settings);
    }

    public void finishItemPlacement() {
        game.finishItemPlacement();
    }
}