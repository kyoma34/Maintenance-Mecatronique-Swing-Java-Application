package database;

import exceptions.MaintenanceException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/maintenance_mecatronique?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER     = "root";
    private static final String PASSWORD = "";

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() throws MaintenanceException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Connexion MySQL établie.");
        } catch (ClassNotFoundException e) {
            throw new MaintenanceException(
                    "Driver MySQL introuvable.",
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        } catch (SQLException e) {
            throw new MaintenanceException(
                    "Impossible de se connecter à MySQL : " + e.getMessage(),
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        }
    }

    public static DatabaseConnection getInstance() throws MaintenanceException {
        if (instance == null || isConnectionClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    private static boolean isConnectionClosed() {
        try {
            return instance.connection == null || instance.connection.isClosed();
        } catch (SQLException e) {
            return true;
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("🔌 Connexion MySQL fermée.");
            }
        } catch (SQLException e) {
            System.err.println("Erreur fermeture : " + e.getMessage());
        }
    }
}