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

public class  Game {
    private Player human;
    private Player computer;
    private Player currentPlayer;
    private List<GameObserver> observers = new ArrayList<>();
    private String statusMessage;
    private GameState state;
    private boolean isGameOver;

    public Game() {
        // init temporaire, sera écrasé par initializeGame
        this.state = GameState.CONFIGURATION;
        this.statusMessage = "Configuration moment";
    }

    public void addObserver(GameObserver o) { observers.add(o); }
    private void notifyObservers() { for (GameObserver o : observers) o.update(this); }

    public void initializeGame(GameSettings settings) {
        System.out.println("Initialisation du jeu moment");

        Grid g1 = new Grid(settings);
        Grid g2 = new Grid(settings);

        this.human = new HumanPlayer(g1);
        this.computer = new ComputerPlayer(g2);

        this.human.placeShipsRandomly();
        this.computer.placeShipsRandomly();

        this.currentPlayer = this.human;
        this.isGameOver = false;
        this.statusMessage = "Nouvelle partie ! À vous de tirer.";

        setState(GameState.PLAYING);
    }

    public void processHumanAttack(Coords coords) {
        // vérifications de base quand mm
        //aussi tout les println c'est du debug pur et dur pour m'assurer que c'était cohérent et que j'était pas fou
        if (state != GameState.PLAYING || isGameOver) {
            System.out.println("Tir refusé : Jeu pas en cours.");
            return;
        }

        // empêcher de tirer pendant que l'ordi réfléchit, car azy me suis dit autant mettre une petite tempo pour simuler l'ia qui réfléchit ptdr
        if (currentPlayer != human) {
            System.out.println("Tir refusé : Ce n'est pas votre tour.");
            return;
        }

        System.out.println("Traitement du tir humain en " + coords.getX() + "," + coords.getY());

        // tir de l'humain
        // on vérifie le résultat pour ne pas compter un tir invalide (hors zone ou déjà touché)
        boolean validShot = computer.getGrid().receiveShot(coords, human.getCurrentWeapon());

        // pour l'instant on laisse couler,mais on pourrait rajouter ici une vérif pr pas jouer 2 fois la même case

        // verif de la victoire
        if (computer.hasLost()) {
            statusMessage = "VICTOIRE ! Vous avez coulé tous les navires !";
            isGameOver = true;
            setState(GameState.GAME_OVER);
        } else {
            // l'ia joue alors
            statusMessage = "Tir effectué. L'IA réfléchit...";
            this.currentPlayer = computer;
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
            ComputerPlayer cp = (ComputerPlayer) computer;
            Coords target = cp.chooseMove(human.getGrid());

            human.getGrid().receiveShot(target, cp.getCurrentWeapon());

            // maj de l'interface
            SwingUtilities.invokeLater(() -> {
                if (human.hasLost()) {
                    statusMessage = "DÉFAITE... L'ordinateur a gagné.";
                    isGameOver = true;
                    setState(GameState.GAME_OVER);
                } else {
                    statusMessage = "L'IA a tiré en " + (target.getX()+1) + "," + (target.getY()+1) + ". À vous !";
                    currentPlayer = human; // on rend la main à l'humain
                    notifyObservers();
                }
            });
        }).start();
    }

    public String getStatusMessage() { return statusMessage; }
    public Player getComputerPlayer() { return computer; }
    public Player getHumanPlayer() { return human; }

    public GameState getState() { return state; }
    private void setState(GameState newState) {
        this.state = newState;
        notifyObservers();
    }
}