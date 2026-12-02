package gui;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class MainApp extends JFrame{
    public static void main(String[] args) {
                SwingUtilities.invokeLater(() -> new MapPanel().setVisible(true));

    }
}