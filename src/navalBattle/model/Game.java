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
        this._state = GameState.CONFIGURATION;
        this._statusMessage = "Configuration...";
    }

    public void addObserver(GameObserver o) { _observers.add(o); }

    // --- MÉTHODES DE NOTIFICATION ---
    private void fireGameStateChanged() {
        for (GameObserver o : _observers) o.onGameStateChanged(this._state);
    }
    private void fireGridCellChanged(Grid grid, Coords c) {
        for (GameObserver o : _observers) o.onGridCellChanged(grid, c);
    }
    private void fireMessageChanged(String msg) {
        this._statusMessage = msg;
        for (GameObserver o : _observers) o.onMessageChanged(msg);
    }
    private void fireTurnChanged() {
        for (GameObserver o : _observers) o.onTurnChanged(this._currentPlayer);
    }
    private void fireGameOver(boolean humanWon) {
        for (GameObserver o : _observers) o.onGameOver(humanWon);
    }
    // -------------------------------

    public void initializeGame(GameSettings settings) {
        Grid g1 = new Grid(settings);
        Grid g2 = new Grid(settings);

        this._human = new HumanPlayer(g1);
        this._computer = new ComputerPlayer(g2);

        this._computer.placeShipsRandomly();

        this._currentPlayer = this._human;
        this._isGameOver = false;

        fireMessageChanged("Placement des bateaux moment.");
        setState(GameState.PLACEMENT);
    }

    public void initializeRandomGame(GameSettings settings) {
        Grid g1 = new Grid(settings);
        Grid g2 = new Grid(settings);

        this._human = new HumanPlayer(g1);
        this._computer = new ComputerPlayer(g2);

        this._human.placeShipsRandomly();
        this._computer.placeShipsRandomly();

        this._currentPlayer = this._human;
        this._isGameOver = false;

        fireMessageChanged("Nouvelle partie ! À vous de tirer.");
        setState(GameState.PLAYING);
    }

    public void processHumanAttack(Coords coords) {
        if (_state != GameState.PLAYING || _isGameOver || _currentPlayer != _human) return;

        // Tir
        boolean alreadyHit = !_computer.getGrid().receiveShot(coords, _human.getCurrentWeapon());
        if(alreadyHit) return; // Si déjà tiré ici, on ne fait rien

        // NOTIF I : La case a changé visuellement
        fireGridCellChanged(_computer.getGrid(), coords);

        if (_computer.hasLost()) {
            fireMessageChanged("VICTOIRE ! Vous avez coulé tous les navires !");
            _isGameOver = true;
            setState(GameState.GAME_OVER);
            fireGameOver(true);
        } else {
            fireMessageChanged("Tir effectué. L'IA réfléchit...");
            this._currentPlayer = _computer;
            fireTurnChanged(); // NOTIF II : Changement de tour

            startComputerTurn();
        }
    }

    private void startComputerTurn() {
        new Thread(() -> {
            try {
                Thread.sleep(800); // Petit délai dramatique
            } catch (InterruptedException e) { e.printStackTrace(); }

            ComputerPlayer cp = (ComputerPlayer) _computer;
            Coords target = cp.chooseMove(_human.getGrid());

            // Tir IA
            _human.getGrid().receiveShot(target, cp.getCurrentWeapon());

            // Comme on est dans un Thread séparé, on utilise invokeLater pour les notifs Swing
            SwingUtilities.invokeLater(() -> {
                // NOTIF I : La case du joueur a changé
                fireGridCellChanged(_human.getGrid(), target);

                if (_human.hasLost()) {
                    fireMessageChanged("DÉFAITE... L'ordinateur a gagné.");
                    _isGameOver = true;
                    setState(GameState.GAME_OVER);
                    fireGameOver(false);
                } else {
                    fireMessageChanged("L'IA a tiré en " + (target.getX()+1) + "," + (target.getY()+1) + ". À vous !");
                    _currentPlayer = _human;
                    fireTurnChanged();
                }
            });
        }).start();
    }

    public Player getComputerPlayer() { return _computer; }
    public Player getHumanPlayer() { return _human; }
    public GameState getState() { return _state; }

    private void setState(GameState newState) {
        this._state = newState;
        fireGameStateChanged();
    }
    public String getStatusMessage() { return _statusMessage; }

    public void finishPlacement() {
        fireMessageChanged("Placement terminé ! À vous de tirer.");
        this._currentPlayer = this._human;
        setState(GameState.PLAYING);
    }
}