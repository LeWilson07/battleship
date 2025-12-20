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

        JPanel gridPanel = new JPanel(new FlowLayout());
        gridPanel.setBorder(BorderFactory.createTitledBorder("Paramètres du terrain"));

        gridPanel.add(new JLabel("Taille de la grille (6-10) : "));

        _gridSizeSpinner = new JSpinner(new SpinnerNumberModel(10, 6, 10, 1));
        gridPanel.add(_gridSizeSpinner);

        _islandModeParams = new JCheckBox("Activer le mode Île (Bonus)");
        gridPanel.add(_islandModeParams);

        add(gridPanel);
        add(Box.createVerticalStrut(20));

        JPanel fleetPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        fleetPanel.setBorder(BorderFactory.createTitledBorder("Composition de la flotte"));

        addShipConfig(fleetPanel, ShipType.AIRCRAFT_CARRIER, "Porte-Avions (5 cases)", 1);
        addShipConfig(fleetPanel, ShipType.CRUISER, "Croiseur (4 cases)", 1);
        addShipConfig(fleetPanel, ShipType.DESTROYER, "Contre-Torpilleur (3 cases)", 1);
        addShipConfig(fleetPanel, ShipType.SUBMARINE, "Sous-Marin (3 cases)", 1);
        addShipConfig(fleetPanel, ShipType.TORPEDO_BOAT, "Torpilleur (2 cases)", 1);

        JPanel fleetWrapper = new JPanel(new BorderLayout());
        fleetWrapper.add(fleetPanel, BorderLayout.NORTH);
        add(fleetWrapper);
        add(Box.createVerticalStrut(30));

        JButton validateBtn = new JButton("Passer au placement des bateaux ->");
        validateBtn.setFont(new Font("Arial", Font.BOLD, 14));
        validateBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        validateBtn.addActionListener(e -> validateConfiguration());

        add(validateBtn);
    }

    private void addShipConfig(JPanel panel, ShipType type, String label, int defaultVal) {
        panel.add(new JLabel(label));
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(defaultVal, 0, 3, 1));
        _shipCounts.put(type, spinner);
        panel.add(spinner);
    }


    private void validateConfiguration() {
        int size = (Integer) _gridSizeSpinner.getValue();
        boolean isIslandMode = _islandModeParams.isSelected();
        Map<ShipType, Integer> shipCounts = new HashMap<>();

        for (ShipType type : ShipType.values()) {
            if (_shipCounts.containsKey(type)) {
                shipCounts.put(type, (Integer) _shipCounts.get(type).getValue());
            }
        }


        String errorMsg = _controller.attemptToStartGame(size, isIslandMode, shipCounts);

        if (errorMsg != null) {
            JOptionPane.showMessageDialog(this, errorMsg, "Erreur de configuration", JOptionPane.ERROR_MESSAGE);
        }
    }
}