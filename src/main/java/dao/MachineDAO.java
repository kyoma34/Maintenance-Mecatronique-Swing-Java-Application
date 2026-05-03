package dao;

import database.DatabaseConnection;
import exceptions.MaintenanceException;
import model.Machine;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MachineDAO {

    private Connection getConn() throws MaintenanceException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public void ajouter(Machine m) throws MaintenanceException {
        String sql = "INSERT INTO Machine (nom, type, etat, dateMiseEnService) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getType());
            ps.setString(3, m.getEtatString());
            ps.setDate(4, Date.valueOf(m.getDateMiseEnService()));
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) m.setId(rs.getInt(1));
        } catch (SQLException e) {
            throw new MaintenanceException("Erreur ajout machine : " + e.getMessage(),
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        }
    }

    public List<Machine> getListe() throws MaintenanceException {
        List<Machine> liste = new ArrayList<>();
        String sql = "SELECT * FROM Machine ORDER BY id";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapRow(rs));
        } catch (SQLException e) {
            throw new MaintenanceException("Erreur lecture machines : " + e.getMessage(),
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        }
        return liste;
    }

    public Machine getById(int id) throws MaintenanceException {
        String sql = "SELECT * FROM Machine WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            throw new MaintenanceException("Erreur recherche machine : " + e.getMessage(),
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        }
        throw new MaintenanceException("Machine #" + id + " introuvable.",
                MaintenanceException.MACHINE_NON_TROUVEE);
    }

    public void modifier(Machine m) throws MaintenanceException {
        String sql = "UPDATE Machine SET nom=?, type=?, etat=?, dateMiseEnService=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getType());
            ps.setString(3, m.getEtatString());
            ps.setDate(4, Date.valueOf(m.getDateMiseEnService()));
            ps.setInt(5, m.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new MaintenanceException("Erreur modification machine : " + e.getMessage(),
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        }
    }

    public void supprimer(int id) throws MaintenanceException {
        String sql = "DELETE FROM Machine WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new MaintenanceException("Erreur suppression machine : " + e.getMessage(),
                    MaintenanceException.ERREUR_CONNEXION_DB, e);
        }
    }

    private Machine mapRow(ResultSet rs) throws SQLException {
        return new Machine(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("type"),
                Machine.parseEtat(rs.getString("etat")),
                rs.getDate("dateMiseEnService").toLocalDate()
        );
    }
}