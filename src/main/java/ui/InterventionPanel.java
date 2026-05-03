package ui;

import dao.InterventionDAO;
import dao.MachineDAO;
import dao.TechnicienDAO;
import exceptions.MaintenanceException;
import model.Intervention;
import model.Machine;
import model.Technicien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;

public class InterventionPanel extends JPanel {

    private final InterventionDAO dao        = new InterventionDAO();
    private final MachineDAO    machineDAO   = new MachineDAO();
    private final TechnicienDAO techDAO      = new TechnicienDAO();

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextArea taDescription;
    private JComboBox<Machine>    cbMachine;
    private JComboBox<Technicien> cbTechnicien;
    private JButton btnAjouter, btnSupprimer, btnActualiser;
    private int selectedId = -1;

    public InterventionPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buildFormPanel(),  BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        chargerCombos();
        chargerTableau();
    }

    private JPanel buildFormPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 5));
        p.setBorder(BorderFactory.createTitledBorder("Planifier une Intervention"));

        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        cbMachine    = new JComboBox<>();
        cbTechnicien = new JComboBox<>();
        fields.add(new JLabel("Machine :"));    fields.add(cbMachine);
        fields.add(new JLabel("Technicien :")); fields.add(cbTechnicien);

        taDescription = new JTextArea(3, 40);
        taDescription.setLineWrap(true);
        JScrollPane descScroll = new JScrollPane(taDescription);
        descScroll.setBorder(BorderFactory.createTitledBorder("Description"));

        btnAjouter    = new JButton("➕ Planifier");
        btnSupprimer  = new JButton("🗑️ Supprimer");
        btnActualiser = new JButton("🔄 Actualiser");
        btnAjouter.addActionListener(e    -> actionAjouter());
        btnSupprimer.addActionListener(e  -> actionSupprimer());
        btnActualiser.addActionListener(e -> { chargerCombos(); chargerTableau(); });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btns.add(btnAjouter); btns.add(btnSupprimer); btns.add(btnActualiser);

        p.add(fields,     BorderLayout.NORTH);
        p.add(descScroll, BorderLayout.CENTER);
        p.add(btns,       BorderLayout.SOUTH);
        return p;
    }

    private JScrollPane buildTablePanel() {
        tableModel = new DefaultTableModel(
                new String[]{"ID","Date","Machine","Technicien","Description"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0)
                selectedId = (int) tableModel.getValueAt(table.getSelectedRow(), 0);
        });
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder("Historique des Interventions"));
        return sp;
    }

    private void actionAjouter() {
        Machine m    = (Machine)    cbMachine.getSelectedItem();
        Technicien t = (Technicien) cbTechnicien.getSelectedItem();
        String desc  = taDescription.getText().trim();
        if (m == null || t == null || desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Remplissez tous les champs !");
            return;
        }
        try {
            dao.ajouter(new Intervention(0, LocalDateTime.now(), desc, m, t));
            chargerTableau();
            taDescription.setText("");
            JOptionPane.showMessageDialog(this, "✅ Intervention planifiée !");
        } catch (MaintenanceException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionSupprimer() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Sélectionnez une intervention."); return; }
        int ok = JOptionPane.showConfirmDialog(this, "Supprimer l'intervention #" + selectedId + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            dao.supprimer(selectedId);
            selectedId = -1;
            chargerTableau();
        } catch (MaintenanceException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void chargerTableau() {
        tableModel.setRowCount(0);
        try {
            for (Intervention i : dao.getListe())
                tableModel.addRow(new Object[]{
                        i.getId(), i.getDateFormatee(),
                        i.getMachine().getNom(), i.getTechnicien().getNom(),
                        i.getDescription()
                });
        } catch (MaintenanceException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void chargerCombos() {
        cbMachine.removeAllItems();
        cbTechnicien.removeAllItems();
        try {
            for (Machine m    : machineDAO.getListe()) cbMachine.addItem(m);
            for (Technicien t : techDAO.getListe())    cbTechnicien.addItem(t);
        } catch (MaintenanceException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage());
        }
    }
}