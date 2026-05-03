package ui;

import database.DatabaseConnection;
import exceptions.MaintenanceException;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("🔧 Gestion Maintenance Mécatronique");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        initUI();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                try {
                    DatabaseConnection.getInstance().closeConnection();
                } catch (MaintenanceException ex) {
                    System.err.println(ex.getMessage());
                }
            }
        });
    }

    private void initUI() {
        JLabel header = new JLabel("  🏭 Système de Maintenance Mécatronique", JLabel.LEFT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(Color.WHITE);
        header.setBackground(new Color(33, 64, 104));
        header.setOpaque(true);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabs.addTab("⚙️  Machines",     new MachinePanel());
        tabs.addTab("👷  Techniciens",   new TechnicienPanel());
        tabs.addTab("📋  Interventions", new InterventionPanel());

        JLabel statusBar = new JLabel("  Prêt");
        statusBar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusBar.setBorder(BorderFactory.createLoweredBevelBorder());

        setLayout(new BorderLayout());
        add(header,    BorderLayout.NORTH);
        add(tabs,      BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
    }
}