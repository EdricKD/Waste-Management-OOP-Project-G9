package gui;

import model.Zone;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

public class MapPanel extends JPanel {   
    private static final int RADIUS = 18;
    private static final Color[] ROUTE_COLOURS = {
        new Color(30, 90, 200), new Color(150, 40, 170), new Color(0, 130, 130)
    };

    private List<Zone> zones = new ArrayList<>();
    // each inner list has one route which has the zones in visiting order
    private List<List<Zone>> routes = new ArrayList<>();

    public MapPanel() {
        setPreferredSize(new Dimension(600, 450));
        setBackground(Color.WHITE);
    }

    public void setZones(List<Zone> zones) {
        this.zones = new ArrayList<>(zones);
        repaint();  
    }

    public void setRoutes(List<List<Zone>> routes) {
        this.routes = new ArrayList<>(routes);
        repaint();
    }

    public void clearRoutes() {
        routes.clear();
        repaint();
    }

}
