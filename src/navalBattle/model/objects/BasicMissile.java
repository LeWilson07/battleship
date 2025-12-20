package navalBattle.model.objects;

import navalBattle.model.Game;
import navalBattle.model.players.Player;
import navalBattle.model.ships.Ship;
import navalBattle.model.ships.ShipPart;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;
import navalBattle.model.tray.Tile;
import navalBattle.model.tray.TileState;

public class BasicMissile extends Weapon {
    //bon le tir basique était vla nécéssaire sinon comment je teste mon jeu moi
    @Override
    public void use(Grid grid, Coords coords) {
        Tile tile = grid.getTile(coords);
        if (tile == null) return;

        TileState current = tile.getState();

        // tir dans l'eau ou sur un piège non découvert (après pr le moment azy piege pas implémenté
        if (current == TileState.WATER || current == TileState.TRAP) {
            tile.setState(TileState.MISS);
        }

        // tir sur un BATO
        else if (current == TileState.SHIPPART) {
            tile.setState(TileState.HIT);

            // maj de la santé d'un bateau
            ShipPart part = tile.getShipPart();
            if (part != null) {
                Ship ship = part.getParentShip();
                ship.registerHit();

                // Si le bateau est coulé, on change l'affichage de toutes ses cases, en gros de la propagation
                //mais jl'ai pas fait car un peu la flemme la j'admets
                if (ship.isSunk()) {
                    markShipAsSunk(grid, ship);
                }
            }
        }

        // cas Île (pas implémenté encore)
        else if (current == TileState.ISLAND) {
            // pour l'instant on considère ça comme un un raté
            tile.setState(TileState.MISS);
            if (current == TileState.ISLAND_ITEM) {
                tile.getWeapon();
                tile.setState(TileState.ISLAND_SEARCHED_ITEM);
            }
            else {
                tile.setState(TileState.ISLAND_SEARCHED_EMPTY);
            }
        }
    }

    private void markShipAsSunk(Grid grid, Ship ship) {
        // il faudrait idéalement stocker les coords dans le Ship,
        // sinon on doit parcourir la grille (couteux un peu mais on y réfléchira mon ptit jean).
        // pour faire simple ici, on ne fait rien, la case restera HIT.
        // si tu veux le faire, il faut que Ship connaisse ses Coords ou que Grid scanne, a méditer.
    }
}
