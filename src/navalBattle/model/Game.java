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
        // init temporaire, sera écrasé par initializeGame
        this._state = GameState.CONFIGURATION;
        this._statusMessage = "Configuration moment";
    }

    public void addObserver(GameObserver o) { _observers.add(o); }
    private void notifyObservers() { for (GameObserver o : _observers) o.update(this); }

    public void initializeGame(GameSettings settings) {
        System.out.println("Initialisation du jeu moment");

        Grid g1 = new Grid(settings);
        Grid g2 = new Grid(settings);

        this._human = new HumanPlayer(g1);
        this._computer = new ComputerPlayer(g2);

        //this._human.placeShipsRandomly();
        this._computer.placeShipsRandomly();

        this._currentPlayer = this._human;
        this._isGameOver = false;
        this._statusMessage = "Nouvelle partie ! À vous de tirer.";

        setState(GameState.PLACEMENT);
        //setState(GameState.PLAYING);
    }

    public void processHumanAttack(Coords coords) {
        // vérifications de base quand mm
        //aussi tout les println c'est du debug pur et dur pour m'assurer que c'était cohérent et que j'était pas fou
        if (_state != GameState.PLAYING || _isGameOver) {
            System.out.println("Tir refusé : Jeu pas en cours.");
            return;
        }

        // empêcher de tirer pendant que l'ordi réfléchit, car azy me suis dit autant mettre une petite tempo pour simuler l'ia qui réfléchit ptdr
        if (_currentPlayer != _human) {
            System.out.println("Tir refusé : Ce n'est pas votre tour.");
            return;
        }

        System.out.println("Traitement du tir humain en " + coords.getX() + "," + coords.getY());

        // tir de l'humain
        // on vérifie le résultat pour ne pas compter un tir invalide (hors zone ou déjà touché)
        boolean validShot = _computer.getGrid().receiveShot(coords, _human.getCurrentWeapon());

        // pour l'instant on laisse couler,mais on pourrait rajouter ici une vérif pr pas jouer 2 fois la même case

        // verif de la victoire
        if (_computer.hasLost()) {
            _statusMessage = "VICTOIRE ! Vous avez coulé tous les navires !";
            _isGameOver = true;
            setState(GameState.GAME_OVER);
        } else {
            // l'ia joue alors
            _statusMessage = "Tir effectué. L'IA réfléchit...";
            this._currentPlayer = _computer;
            notifyObservers(); // maj vue (affiche tir j humain

            // tour de l'ordi lancé quand même
            startComputerTurn();
        }
    }


    private void startComputerTurn() {
        new Thread(() -> {
            try {
                // petit délai pour faire "réfléchir" l'ordi (0.5 seconde
                // c'est plus intéressant pr le joueur et comprendre que l'ordi a jouer
                // sinon ta juste les deux affreuses cases qui s'affiche instant c pas ouf
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            // simulation IA en détente
            ComputerPlayer cp = (ComputerPlayer) _computer;
            Coords target = cp.chooseMove(_human.getGrid());

            _human.getGrid().receiveShot(target, cp.getCurrentWeapon());

            // maj de l'interface
            SwingUtilities.invokeLater(() -> {
                if (_human.hasLost()) {
                    _statusMessage = "DÉFAITE... L'ordinateur a gagné.";
                    _isGameOver = true;
                    setState(GameState.GAME_OVER);
                } else {
                    _statusMessage = "L'IA a tiré en " + (target.getX()+1) + "," + (target.getY()+1) + ". À vous !";
                    _currentPlayer = _human; // on rend la main à l'humain
                    notifyObservers();
                }
            });
        }).start();
    }

    public void finishPlacement() {
        this._statusMessage = "Placement terminé ! À vous de tirer.";
        this._currentPlayer = this._human;
        setState(GameState.PLAYING);
    }

    public String getStatusMessage() { return _statusMessage; }
    public Player getComputerPlayer() { return _computer; }
    public Player getHumanPlayer() { return _human; }

    public GameState getState() { return _state; }
    private void setState(GameState newState) {
        this._state = newState;
        notifyObservers();
    }
}