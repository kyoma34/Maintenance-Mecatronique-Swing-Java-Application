package dao;

import database.DatabaseConnection;
import exceptions.MaintenanceException;
import model.Technicien;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TechnicienDAO {

    private Connection getConn() throws MaintenanceException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public void ajouter(Technicien t) throws MaintenanceException {
        String sql = "INSERT INTO Technicien (nom, specialite) VALUES (?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getNom());
            ps.setString(2, t.getSpecialite());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) t.setId(rs.getInt(1));
        } catch (SQLException e) {
            throw new MaintenanceException("Erreur ajout technicien : " + e.getMessage(),
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        }
    }

    public List<Technicien> getListe() throws MaintenanceException {
        List<Technicien> liste = new ArrayList<>();
        String sql = "SELECT * FROM Technicien ORDER BY id";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                liste.add(new Technicien(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("specialite")
                ));
        } catch (SQLException e) {
            throw new MaintenanceException("Erreur lecture techniciens : " + e.getMessage(),
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        }
        return liste;
    }

    public Technicien getById(int id) throws MaintenanceException {
        String sql = "SELECT * FROM Technicien WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return new Technicien(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("specialite")
                );
        } catch (SQLException e) {
            throw new MaintenanceException("Erreur recherche technicien : " + e.getMessage(),
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        }
        throw new MaintenanceException("Technicien #" + id + " introuvable.",
                MaintenanceException.TECHNICIEN_NON_TROUVE);
    }

    public void modifier(Technicien t) throws MaintenanceException {
        String sql = "UPDATE Technicien SET nom=?, specialite=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, t.getNom());
            ps.setString(2, t.getSpecialite());
            ps.setInt(3, t.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new MaintenanceException("Erreur modification technicien : " + e.getMessage(),
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        }
    }

    public void supprimer(int id) throws MaintenanceException {
        String sql = "DELETE FROM Technicien WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new MaintenanceException("Erreur suppression technicien : " + e.getMessage(),
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        }
    }
}