package navalBattle.model;

import navalBattle.model.players.ComputerPlayer;
import navalBattle.model.players.HumanPlayer;
import navalBattle.model.players.Player;
import navalBattle.model.tray.Coords;
import navalBattle.model.tray.Grid;
import navalBattle.view.GameObserver;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

public class Game {
    private Player _human;
    private Player _computer;
    private Player _currentPlayer;
    private List<GameObserver> _observers = new ArrayList<>();
    private String _statusMessage;
    private GameState _state;
    private boolean _isGameOver;

    public Game() {
        this.state = GameState.CONFIGURATION;
        this.statusMessage = "Configuration...";
    }

    public void addObserver(GameObserver o) { observers.add(o); }

    // --- MÉTHODES DE NOTIFICATION ---
    private void fireGameStateChanged() {
        for (GameObserver o : observers) o.onGameStateChanged(this.state);
    }
    private void fireGridCellChanged(Grid grid, Coords c) {
        for (GameObserver o : observers) o.onGridCellChanged(grid, c);
    }
    private void fireMessageChanged(String msg) {
        this.statusMessage = msg;
        for (GameObserver o : observers) o.onMessageChanged(msg);
    }
    private void fireTurnChanged() {
        for (GameObserver o : observers) o.onTurnChanged(this.currentPlayer);
    }
    private void fireGameOver(boolean humanWon) {
        for (GameObserver o : observers) o.onGameOver(humanWon);
    }
    // -------------------------------

    public void initializeGame(GameSettings settings) {
        Grid g1 = new Grid(settings);
        Grid g2 = new Grid(settings);

        this._human = new HumanPlayer(g1);
        this._computer = new ComputerPlayer(g2);

        //this._human.placeShipsRandomly();
        this._computer.placeShipsRandomly();

        this.currentPlayer = this.human;
        this.isGameOver = false;

        setState(GameState.PLAYING);
        fireMessageChanged("Nouvelle partie ! À vous de tirer.");
        fireTurnChanged();
    }

    public void processHumanAttack(Coords coords) {
        if (state != GameState.PLAYING || isGameOver || currentPlayer != human) return;

        // Tir
        boolean alreadyHit = !computer.getGrid().receiveShot(coords, human.getCurrentWeapon());
        if(alreadyHit) return; // Si déjà tiré ici, on ne fait rien

        // NOTIF I : La case a changé visuellement
        fireGridCellChanged(computer.getGrid(), coords);

        if (computer.hasLost()) {
            fireMessageChanged("VICTOIRE ! Vous avez coulé tous les navires !");
            isGameOver = true;
            setState(GameState.GAME_OVER);
            fireGameOver(true);
        } else {
            fireMessageChanged("Tir effectué. L'IA réfléchit...");
            this.currentPlayer = computer;
            fireTurnChanged(); // NOTIF II : Changement de tour

            startComputerTurn();
        }
    }

    private void startComputerTurn() {
        new Thread(() -> {
            try {
                Thread.sleep(800); // Petit délai dramatique
            } catch (InterruptedException e) { e.printStackTrace(); }

            ComputerPlayer cp = (ComputerPlayer) computer;
            Coords target = cp.chooseMove(human.getGrid());

            // Tir IA
            human.getGrid().receiveShot(target, cp.getCurrentWeapon());

            // Comme on est dans un Thread séparé, on utilise invokeLater pour les notifs Swing
            SwingUtilities.invokeLater(() -> {
                // NOTIF I : La case du joueur a changé
                fireGridCellChanged(human.getGrid(), target);

                if (human.hasLost()) {
                    fireMessageChanged("DÉFAITE... L'ordinateur a gagné.");
                    isGameOver = true;
                    setState(GameState.GAME_OVER);
                    fireGameOver(false);
                } else {
                    fireMessageChanged("L'IA a tiré en " + (target.getX()+1) + "," + (target.getY()+1) + ". À vous !");
                    currentPlayer = human;
                    fireTurnChanged();
                }
            });
        }).start();
    }

    public Player getComputerPlayer() { return computer; }
    public Player getHumanPlayer() { return human; }
    public GameState getState() { return state; }

    private void setState(GameState newState) {
        this.state = newState;
        fireGameStateChanged();
    }
    public String getStatusMessage() { return statusMessage; }
}