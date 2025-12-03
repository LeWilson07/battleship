package navalBattle.model.objects;

import navalBattle.model.Game;
import navalBattle.model.players.Player;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;

public abstract class Weapon {
    public Weapon() {}

    //j'ai modifié la signature car en vrai pas nécessaire de passer GAME en entier ? grille et cords devrait suffit jpense
    public abstract void use(Grid targetGrid, Coords coords);
}

