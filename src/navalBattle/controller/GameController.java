package navalBattle.controller;

import navalBattle.model.Game;
import navalBattle.model.GameSettings;
import navalBattle.model.objects.Weapon;
import navalBattle.model.players.Player;
import navalBattle.model.ships.ShipType;
import navalBattle.model.tray.Coords;

import java.util.Map;

public class GameController {
    private final Game _game;
    public GameController(Game game) {
        this._game = game;
    }

    public void validateSettings(GameSettings settings) {
        System.out.println("Configuration validée : Grid " + settings.getGridSize() + "x" + settings.getGridSize());

        // jcrois le nom il parle de lui même
        _game.initializeGame(settings);
    }

    public void gridClicked(int x, int y) {
        // sah c'est juste du debug en détente
        System.out.println("CLIC REÇU en : " + x + ", " + y);

        // baaaam on joue
        _game.processHumanAttack(new Coords(x, y));
    }


    public void onWeaponSelect(Weapon weapon) {
        // On récupère le joueur humain
        Player human = _game.getHumanPlayer();

        // On change son arme active
        human.setCurrentWeapon(weapon);

        // Petit debug pour vérifier
        System.out.println("Arme équipée : " + weapon.getClass().getSimpleName());
    }

    public String attemptToStartGame(int size, boolean isIslandMode, Map<ShipType, Integer> shipCounts) {

        String error = GameSettings.checkConfigurationRules(size, shipCounts);

        if (error != null) {
            return error;
        }

        GameSettings settings = new GameSettings(size, isIslandMode, shipCounts);
        System.out.println("Validation Modèle OK -> Lancement.");
        _game.initializeGame(settings);

        return null;
    }


    public void finishPlacement() {
        _game.finishPlacement();
    }

}