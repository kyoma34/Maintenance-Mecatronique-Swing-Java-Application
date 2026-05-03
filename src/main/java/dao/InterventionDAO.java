package dao;

import database.DatabaseConnection;
import exceptions.MaintenanceException;
import model.Intervention;
import model.Machine;
import model.Technicien;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InterventionDAO {

    private Connection getConn() throws MaintenanceException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public void ajouter(Intervention i) throws MaintenanceException {
        String sql = "INSERT INTO Intervention (date, description, idMachine, idTechnicien) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(i.getDate()));
            ps.setString(2, i.getDescription());
            ps.setInt(3, i.getMachine().getId());
            ps.setInt(4, i.getTechnicien().getId());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) i.setId(rs.getInt(1));
        } catch (SQLException e) {
            throw new MaintenanceException("Erreur ajout intervention : " + e.getMessage(),
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        }
    }

    public List<Intervention> getListe() throws MaintenanceException {
        List<Intervention> liste = new ArrayList<>();
        String sql = "SELECT i.*, m.nom as mNom, m.type, m.etat, m.dateMiseEnService, " +
                "t.nom as tNom, t.specialite " +
                "FROM Intervention i " +
                "JOIN Machine m ON i.idMachine = m.id " +
                "JOIN Technicien t ON i.idTechnicien = t.id " +
                "ORDER BY i.date DESC";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapRow(rs));
        } catch (SQLException e) {
            throw new MaintenanceException("Erreur lecture interventions : " + e.getMessage(),
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        }
        return liste;
    }

    public void supprimer(int id) throws MaintenanceException {
        String sql = "DELETE FROM Intervention WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new MaintenanceException("Erreur suppression intervention : " + e.getMessage(),
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        }
    }

    private Intervention mapRow(ResultSet rs) throws SQLException {
        Machine m = new Machine(
                rs.getInt("idMachine"),
                rs.getString("mNom"),
                rs.getString("type"),
                Machine.parseEtat(rs.getString("etat")),
                rs.getDate("dateMiseEnService").toLocalDate()
        );
        Technicien t = new Technicien(
                rs.getInt("idTechnicien"),
                rs.getString("tNom"),
                rs.getString("specialite")
        );
        return new Intervention(
                rs.getInt("id"),
                rs.getTimestamp("date").toLocalDateTime(),
                rs.getString("description"),
                m, t
        );
    }
}