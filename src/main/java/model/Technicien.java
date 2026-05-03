package model;

public class Technicien {

    private int    id;
    private String nom;
    private String specialite;

    public Technicien() {
        this.id = 0;
        this.nom = "";
        this.specialite = "";
    }

    public Technicien(int id, String nom, String specialite) {
        this.id = id;
        this.nom = nom;
        this.specialite = specialite;
    }

    public int getId()                     { return id; }
    public void setId(int id)              { this.id = id; }
    public String getNom()                 { return nom; }
    public void setNom(String nom)         { this.nom = nom; }
    public String getSpecialite()          { return specialite; }
    public void setSpecialite(String s)    { this.specialite = s; }

    @Override
    public String toString() { return nom + " (" + specialite + ")"; }
}