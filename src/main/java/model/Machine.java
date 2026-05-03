package model;

import interfaces.Maintenable;
import java.time.LocalDate;

public class Machine extends Equipement implements Maintenable {

    public enum Etat {
        OPERATIONNEL("Opérationnel"),
        EN_PANNE("En Panne"),
        EN_MAINTENANCE("En Maintenance"),
        HORS_SERVICE("Hors Service");

        private final String libelle;
        Etat(String libelle) { this.libelle = libelle; }
        public String getLibelle() { return libelle; }

        @Override
        public String toString() { return libelle; }
    }

    private String type;
    private Etat   etat;

    public Machine() {
        super();
        this.type = "";
        this.etat = Etat.OPERATIONNEL;
    }

    public Machine(int id, String nom, String type, Etat etat, LocalDate dateMiseEnService) {
        super(id, nom, dateMiseEnService);
        this.type = type;
        this.etat = etat;
    }

    @Override
    public String afficherDetails() {
        return String.format("Machine #%d | Nom: %s | Type: %s | État: %s | Mise en service: %s",
                id, nom, type, etat.getLibelle(), getDateFormatee());
    }

    @Override
    public String diagnostiquer() {
        return switch (etat) {
            case OPERATIONNEL   -> "✅ Machine " + nom + " : fonctionnement normal.";
            case EN_PANNE       -> "🔴 Machine " + nom + " : panne détectée. Intervention requise.";
            case EN_MAINTENANCE -> "🟡 Machine " + nom + " : en cours de maintenance.";
            case HORS_SERVICE   -> "⚫ Machine " + nom + " : hors service définitif.";
        };
    }

    @Override
    public boolean reparer() {
        if (etat == Etat.EN_PANNE || etat == Etat.EN_MAINTENANCE) {
            this.etat = Etat.OPERATIONNEL;
            return true;
        }
        return false;
    }

    public String getType()          { return type; }
    public void setType(String type) { this.type = type; }
    public Etat getEtat()            { return etat; }
    public void setEtat(Etat etat)   { this.etat = etat; }
    public String getEtatString()    { return etat.name(); }

    public static Etat parseEtat(String s) {
        try { return Etat.valueOf(s); }
        catch (Exception e) { return Etat.OPERATIONNEL; }
    }
}