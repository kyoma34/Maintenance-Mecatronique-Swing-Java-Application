package ui;

import dao.MachineDAO;
import exceptions.MaintenanceException;
import model.Machine;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class MachinePanel extends JPanel {

    private final MachineDAO dao = new MachineDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField tfNom, tfType, tfDate;
    private JComboBox<Machine.Etat> cbEtat;
    private JButton btnAjouter, btnModifier, btnSupprimer, btnDiagnostic, btnActualiser;
    private int selectedId = -1;

    public MachinePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buildFormPanel(),  BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        chargerTableau();
    }

    private JPanel buildFormPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        p.setBorder(BorderFactory.createTitledBorder("Formulaire Machine"));

        tfNom  = new JTextField(14);
        tfType = new JTextField(14);
        tfDate = new JTextField("2024-01-01", 10);
        cbEtat = new JComboBox<>(Machine.Etat.values());

        p.add(new JLabel("Nom :"));              p.add(tfNom);
        p.add(new JLabel("Type :"));             p.add(tfType);
        p.add(new JLabel("Date (yyyy-MM-dd) :")); p.add(tfDate);
        p.add(new JLabel("État :"));             p.add(cbEtat);

        btnAjouter    = new JButton("➕ Ajouter");
        btnModifier   = new JButton("✏️ Modifier");
        btnSupprimer  = new JButton("🗑️ Supprimer");
        btnDiagnostic = new JButton("🔍 Diagnostic");
        btnActualiser = new JButton("🔄 Actualiser");

        btnAjouter.addActionListener(e    -> actionAjouter());
        btnModifier.addActionListener(e   -> actionModifier());
        btnSupprimer.addActionListener(e  -> actionSupprimer());
        btnDiagnostic.addActionListener(e -> actionDiagnostic());
        btnActualiser.addActionListener(e -> chargerTableau());

        p.add(btnAjouter); p.add(btnModifier); p.add(btnSupprimer);
        p.add(btnDiagnostic); p.add(btnActualiser);
        return p;
    }

    private JScrollPane buildTablePanel() {
        tableModel = new DefaultTableModel(
                new String[]{"ID","Nom","Type","État","Date mise en service"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) remplirFormulaire();
        });
        return new JScrollPane(table);
    }

    private void actionAjouter() {
        try {
            Machine m = buildMachineFromForm(-1);
            dao.ajouter(m);
            chargerTableau();
            effacerFormulaire();
            JOptionPane.showMessageDialog(this, "✅ Machine ajoutée !");
        } catch (MaintenanceException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionModifier() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Sélectionnez une machine."); return; }
        try {
            dao.modifier(buildMachineFromForm(selectedId));
            chargerTableau();
            effacerFormulaire();
            JOptionPane.showMessageDialog(this, "✅ Machine modifiée.");
        } catch (MaintenanceException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionSupprimer() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Sélectionnez une machine."); return; }
        int ok = JOptionPane.showConfirmDialog(this, "Supprimer la machine #" + selectedId + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            dao.supprimer(selectedId);
            chargerTableau();
            effacerFormulaire();
        } catch (MaintenanceException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionDiagnostic() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Sélectionnez une machine."); return; }
        try {
            Machine m = dao.getById(selectedId);
            JOptionPane.showMessageDialog(this, m.diagnostiquer(), "Diagnostic", JOptionPane.INFORMATION_MESSAGE);
        } catch (MaintenanceException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void chargerTableau() {
        tableModel.setRowCount(0);
        try {
            for (Machine m : dao.getListe())
                tableModel.addRow(new Object[]{
                        m.getId(), m.getNom(), m.getType(),
                        m.getEtat().getLibelle(), m.getDateFormatee()
                });
        } catch (MaintenanceException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void remplirFormulaire() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (int) tableModel.getValueAt(row, 0);
        tfNom.setText((String) tableModel.getValueAt(row, 1));
        tfType.setText((String) tableModel.getValueAt(row, 2));
    }

    private void effacerFormulaire() {
        selectedId = -1;
        tfNom.setText(""); tfType.setText(""); tfDate.setText("2024-01-01");
        cbEtat.setSelectedIndex(0);
        table.clearSelection();
    }

    private Machine buildMachineFromForm(int id) throws MaintenanceException {
        String nom = tfNom.getText().trim();
        String type = tfType.getText().trim();
        String dateStr = tfDate.getText().trim();
        if (nom.isEmpty() || type.isEmpty())
            throw new MaintenanceException("Nom et Type sont obligatoires.", MaintenanceException.ERREUR_SAISIE);
        LocalDate date;
        try { date = LocalDate.parse(dateStr); }
        catch (Exception e) {
            throw new MaintenanceException("Date invalide (format yyyy-MM-dd).", MaintenanceException.ERREUR_SAISIE);
        }
        return new Machine(id, nom, type, (Machine.Etat) cbEtat.getSelectedItem(), date);
    }
}