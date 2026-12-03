package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import logic.CityMap;
import logic.Depot;
import logic.MapFileManager;
import logic.Route;
import logic.RouteOptimizer;
import logic.Scenario;
import model.Truck;
import model.Zone;

public class MainApp extends JFrame {

    private static final String DEFAULT_FILE = "data/sample_accra.csv";

    private MapFileManager files = new MapFileManager();
    private RouteOptimizer optimizer = new RouteOptimizer();
    private CityMap map;
    private Depot depot;
    private List<Route> routes;

    private MapPanel mapPanel;
    private JTextArea fleetArea = new JTextArea(6, 25);
    private JTextArea routeArea = new JTextArea();
    private JLabel statusLabel = new JLabel("Ready");

    public MainApp() {
        super("Waste Collection Route Optimizer");

        // load the starting scenario (map, bins, depot, trucks) from the CSV
        try {
            Scenario scenario = files.loadScenario(DEFAULT_FILE);
            map = scenario.getMap();
            depot = scenario.getDepot();
        } catch (Exception e) {
            throw new RuntimeException("Could not load " + DEFAULT_FILE + ": " + e.getMessage(), e);
        }
        mapPanel = new MapPanel(map);

        // right side: fleet on top, routes below
        fleetArea.setEditable(false);
        routeArea.setEditable(false);
        routeArea.setLineWrap(true);
        JScrollPane fleetScroll = new JScrollPane(fleetArea);
        JScrollPane routeScroll = new JScrollPane(routeArea);
        fleetScroll.setBorder(BorderFactory.createTitledBorder("Fleet"));
        routeScroll.setBorder(BorderFactory.createTitledBorder("Routes"));
        JPanel side = new JPanel(new BorderLayout());
        side.setPreferredSize(new Dimension(350, 0));
        side.add(fleetScroll, BorderLayout.NORTH);
        side.add(routeScroll, BorderLayout.CENTER);

        // bottom: buttons, then the status line
        JPanel buttons = new JPanel();
        buttons.add(button("Optimize Routes", e -> optimize()));
        buttons.add(button("Reset Bins", e -> resetBins()));
        buttons.add(button("Load File", e -> loadFile()));
        buttons.add(button("Save Routes", e -> saveRoutes()));
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(statusLabel, BorderLayout.SOUTH);

        add(mapPanel, BorderLayout.CENTER);
        add(side, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        refresh();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    // ---------- Button actions: ask the model, then update the screen ----------

    private void optimize() {
        routes = optimizer.plan(depot, map);
        mapPanel.setRoutes(routes);

        String report = "";
        for (int i = 0; i < routes.size(); i++) {
            Route r = routes.get(i);
            String colour = MapPanel.ROUTE_COLOR_NAMES[i % MapPanel.ROUTE_COLOR_NAMES.length];
            report += "[" + colour + "] " + r.getTruck().getId()
                    + ": " + optimizer.getPickups(r)
                    + String.format("  %.0f kg, %.1f km, GHS %.2f%n",
                            optimizer.getCollectedKg(r), r.totalDistance(), r.totalCost());
        }
        report += "Still need pickup: " + optimizer.getUnservedZones();
        routeArea.setText(routes.isEmpty() ? "No zone needs a pickup." : report);
        refresh();
    }

    private void resetBins() {
        for (Zone zone : map.getZones()) {
            zone.resetBins();
        }
        routes = null;
        mapPanel.setRoutes(new java.util.ArrayList<>());
        routeArea.setText("All bins emptied.");
        refresh();
    }

    private void loadFile() {
        JFileChooser chooser = new JFileChooser(".");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Scenario scenario = files.loadScenario(chooser.getSelectedFile().getPath());
            map = scenario.getMap();
            depot = scenario.getDepot();
            routes = null;
            mapPanel.setMap(map);
            routeArea.setText("File loaded.");
            refresh();
        } catch (Exception ex) {
            error("Could not load file: " + ex.getMessage());
        }
    }

    private void saveRoutes() {
        if (routes == null || routes.isEmpty()) {
            error("Press Optimize Routes first.");
            return;
        }
        JFileChooser chooser = new JFileChooser(".");
        chooser.setSelectedFile(new File("routes.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            files.saveRoutes(routes, optimizer, chooser.getSelectedFile().getPath());
            statusLabel.setText("Routes saved.");
        } catch (Exception ex) {
            error("Could not save routes: " + ex.getMessage());
        }
    }

    // ---------- Helpers ----------

    private void refresh() {
        String fleet = "";
        for (Truck truck : depot.getFleet()) {
            fleet += truck.getId() + ": " + (int) truck.capacityKg() + " kg, GHS "
                    + truck.costPerKm() + "/km\n";
        }
        fleetArea.setText(fleet);

        double waiting = 0;
        for (Zone zone : map.getZones()) {
            waiting += zone.totalWaste();
        }
        statusLabel.setText((int) waiting + " kg waiting in " + map.getZones().size() + " zones");
        mapPanel.repaint();
    }

    private JButton button(String text, ActionListener action) {
        JButton b = new JButton(text);
        b.addActionListener(action);
        return b;
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp().setVisible(true));
    }
}
