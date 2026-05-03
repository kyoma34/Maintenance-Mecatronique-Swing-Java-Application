package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public abstract class Equipement {

    protected int       id;
    protected String    nom;
    protected LocalDate dateMiseEnService;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public Equipement() {
        this.id = 0;
        this.nom = "";
        this.dateMiseEnService = LocalDate.now();
    }

    public Equipement(int id, String nom, LocalDate dateMiseEnService) {
        this.id = id;
        this.nom = nom;
        this.dateMiseEnService = dateMiseEnService;
    }

    public abstract String afficherDetails();

    public int getId()                            { return id; }
    public void setId(int id)                     { this.id = id; }
    public String getNom()                        { return nom; }
    public void setNom(String nom)                { this.nom = nom; }
    public LocalDate getDateMiseEnService()       { return dateMiseEnService; }
    public void setDateMiseEnService(LocalDate d) { this.dateMiseEnService = d; }
    public String getDateFormatee() {
        return dateMiseEnService != null ? dateMiseEnService.format(FORMATTER) : "N/A";
    }

    @Override
    public String toString() { return "[" + id + "] " + nom; }
}