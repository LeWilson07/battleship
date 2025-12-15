package navalBattle.view;

import navalBattle.controller.GameController;
import navalBattle.model.GameSettings;
import navalBattle.model.ships.ShipType;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class ConfigPanel extends JPanel {
    private final GameController _controller;
    private JSpinner _gridSizeSpinner;
    private JCheckBox _islandModeParams;
    // on stocke les spinners dans une Map pour les retrouver facilement par type de bateau, g pas eu d'autre idée j'admets
    private Map<ShipType, JSpinner> _shipCounts;

    public ConfigPanel(GameController controller) {
        this._controller = controller;
        this._shipCounts = new HashMap<>();

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Configuration de la Partie");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(title);
        add(Box.createVerticalStrut(30));

        // paramètres grille ---
        JPanel gridPanel = new JPanel(new FlowLayout());
        gridPanel.setBorder(BorderFactory.createTitledBorder("Paramètres du terrain"));

        gridPanel.add(new JLabel("Taille de la grille (6-20) : "));
        // Modèle : valeur par défaut 10, min 6, max 20, pas de 1
        _gridSizeSpinner = new JSpinner(new SpinnerNumberModel(10, 6, 20, 1));
        gridPanel.add(_gridSizeSpinner);

        _islandModeParams = new JCheckBox("Activer le mode Île (Bonus)");
        gridPanel.add(_islandModeParams);

        add(gridPanel);
        add(Box.createVerticalStrut(20));

        // tt ce qui concerne la flotte ---
        JPanel fleetPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        fleetPanel.setBorder(BorderFactory.createTitledBorder("Composition de la flotte"));

        // on crée une ligne pour chaque type de bateau
        addShipConfig(fleetPanel, ShipType.AIRCRAFT_CARRIER, "Porte-Avions (5 cases)", 1);
        addShipConfig(fleetPanel, ShipType.CRUISER, "Croiseur (4 cases)", 1);
        addShipConfig(fleetPanel, ShipType.DESTROYER, "Contre-Torpilleur (3 cases)", 1);
        addShipConfig(fleetPanel, ShipType.SUBMARINE, "Sous-Marin (3 cases)", 1);
        addShipConfig(fleetPanel, ShipType.TORPEDO_BOAT, "Torpilleur (2 cases)", 1);

        // wrapper pour éviter que le gridlayout prenne toute la hauteur
        JPanel fleetWrapper = new JPanel(new BorderLayout());
        fleetWrapper.add(fleetPanel, BorderLayout.NORTH);
        add(fleetWrapper);
        add(Box.createVerticalStrut(30));

        // le petit bouton valideeeeeer
        JButton validateBtn = new JButton("Passer au placement des bateaux ->");
        validateBtn.setFont(new Font("Arial", Font.BOLD, 14));
        validateBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        validateBtn.addActionListener(e -> validateConfiguration());

        add(validateBtn);
    }

    private void addShipConfig(JPanel panel, ShipType type, String label, int defaultVal) {
        panel.add(new JLabel(label));
        // max 3 bateau de meme type normalement
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(defaultVal, 0, 3, 1));
        _shipCounts.put(type, spinner);
        panel.add(spinner);
    }

    private void validateConfiguration() {
        // récup des valeurs
        int size = (int) _gridSizeSpinner.getValue();
        boolean island = _islandModeParams.isSelected();
        Map<ShipType, Integer> fleet = new HashMap<>();

        int totalCases = 0;

        for (Map.Entry<ShipType, JSpinner> entry : _shipCounts.entrySet()) {
            int count = (int) entry.getValue().getValue();
            fleet.put(entry.getKey(), count);


        }

        // on crée les settings
        GameSettings settings = new GameSettings(size, island, fleet);

        // bim le controleur va pouvoir faire son boulot :D
        _controller.validateSettings(settings);
    }
}