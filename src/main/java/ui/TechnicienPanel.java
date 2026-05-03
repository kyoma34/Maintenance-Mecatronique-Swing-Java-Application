package ui;

import dao.TechnicienDAO;
import exceptions.MaintenanceException;
import model.Technicien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TechnicienPanel extends JPanel {

    private final TechnicienDAO dao = new TechnicienDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField tfNom, tfSpecialite;
    private JButton btnAjouter, btnModifier, btnSupprimer, btnActualiser;
    private int selectedId = -1;

    public TechnicienPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buildFormPanel(),  BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        chargerTableau();
    }

    private JPanel buildFormPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        p.setBorder(BorderFactory.createTitledBorder("Formulaire Technicien"));

        tfNom        = new JTextField(16);
        tfSpecialite = new JTextField(16);

        p.add(new JLabel("Nom :"));        p.add(tfNom);
        p.add(new JLabel("Spécialité :")); p.add(tfSpecialite);

        btnAjouter    = new JButton("➕ Ajouter");
        btnModifier   = new JButton("✏️ Modifier");
        btnSupprimer  = new JButton("🗑️ Supprimer");
        btnActualiser = new JButton("🔄 Actualiser");

        btnAjouter.addActionListener(e    -> actionAjouter());
        btnModifier.addActionListener(e   -> actionModifier());
        btnSupprimer.addActionListener(e  -> actionSupprimer());
        btnActualiser.addActionListener(e -> chargerTableau());

        p.add(btnAjouter); p.add(btnModifier);
        p.add(btnSupprimer); p.add(btnActualiser);
        return p;
    }

    private JScrollPane buildTablePanel() {
        tableModel = new DefaultTableModel(
                new String[]{"ID","Nom","Spécialité"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) remplirFormulaire();
        });
        return new JScrollPane(table);
    }

    private void actionAjouter() {
        try {
            Technicien t = getFromForm(0);
            dao.ajouter(t);
            chargerTableau(); effacer();
            JOptionPane.showMessageDialog(this, "✅ Technicien ajouté !");
        } catch (MaintenanceException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionModifier() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Sélectionnez un technicien."); return; }
        try {
            dao.modifier(getFromForm(selectedId));
            chargerTableau(); effacer();
            JOptionPane.showMessageDialog(this, "✅ Technicien modifié.");
        } catch (MaintenanceException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionSupprimer() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Sélectionnez un technicien."); return; }
        int ok = JOptionPane.showConfirmDialog(this, "Supprimer le technicien #" + selectedId + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            dao.supprimer(selectedId);
            chargerTableau(); effacer();
        } catch (MaintenanceException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void chargerTableau() {
        tableModel.setRowCount(0);
        try {
            for (Technicien t : dao.getListe())
                tableModel.addRow(new Object[]{t.getId(), t.getNom(), t.getSpecialite()});
        } catch (MaintenanceException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void remplirFormulaire() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (int) tableModel.getValueAt(row, 0);
        tfNom.setText((String) tableModel.getValueAt(row, 1));
        tfSpecialite.setText((String) tableModel.getValueAt(row, 2));
    }

    private void effacer() {
        selectedId = -1;
        tfNom.setText(""); tfSpecialite.setText("");
        table.clearSelection();
    }

    private Technicien getFromForm(int id) throws MaintenanceException {
        String n = tfNom.getText().trim();
        String s = tfSpecialite.getText().trim();
        if (n.isEmpty() || s.isEmpty())
            throw new MaintenanceException("Nom et Spécialité obligatoires.", MaintenanceException.ERREUR_SAISIE);
        return new Technicien(id, n, s);
    }
}