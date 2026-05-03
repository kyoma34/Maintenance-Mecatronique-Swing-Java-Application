package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Intervention {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int           id;
    private LocalDateTime date;
    private String        description;
    private Machine       machine;
    private Technicien    technicien;

    public Intervention() {
        this.id = 0;
        this.date = LocalDateTime.now();
        this.description = "";
        this.machine = new Machine();
        this.technicien = new Technicien();
    }

    public Intervention(int id, LocalDateTime date, String description,
                        Machine machine, Technicien technicien) {
        this.id = id;
        this.date = date;
        this.description = description;
        this.machine = machine;
        this.technicien = technicien;
    }

    public int getId()                           { return id; }
    public void setId(int id)                    { this.id = id; }
    public LocalDateTime getDate()               { return date; }
    public void setDate(LocalDateTime date)      { this.date = date; }
    public String getDateFormatee()              { return date != null ? date.format(FORMATTER) : ""; }
    public String getDescription()               { return description; }
    public void setDescription(String d)         { this.description = d; }
    public Machine getMachine()                  { return machine; }
    public void setMachine(Machine m)            { this.machine = m; }
    public Technicien getTechnicien()            { return technicien; }
    public void setTechnicien(Technicien t)      { this.technicien = t; }

    @Override
    public String toString() {
        return String.format("Intervention #%d | %s | Machine: %s | Technicien: %s",
                id, getDateFormatee(),
                machine != null ? machine.getNom() : "?",
                technicien != null ? technicien.getNom() : "?");
    }
}