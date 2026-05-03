import ui.MainFrame;
import exceptions.MaintenanceException;
import database.DatabaseConnection;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        // Test connexion BD avant d'ouvrir l'interface
        try {
            DatabaseConnection.getInstance();
        } catch (MaintenanceException e) {
            JOptionPane.showMessageDialog(null,
                    "❌ Connexion BD impossible :\n" + e.getMessage() +
                            "\n\nVérifiez que MySQL (XAMPP) est démarré !",
                    "Erreur de connexion", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Lancer l'interface graphique
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}