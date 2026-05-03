package exceptions;

public class MaintenanceException extends Exception {

    public static final int MACHINE_NON_TROUVEE      = 100;
    public static final int TECHNICIEN_NON_TROUVE    = 101;
    public static final int INTERVENTION_NON_TROUVEE = 102;
    public static final int ERREUR_CONNEXION_DB      = 200;
    public static final int ERREUR_SAISIE            = 300;

    private final int codeErreur;

    public MaintenanceException(String message) {
        super(message);
        this.codeErreur = -1;
    }

    public MaintenanceException(String message, int codeErreur) {
        super(message);
        this.codeErreur = codeErreur;
    }

    public MaintenanceException(String message, int codeErreur, Throwable cause) {
        super(message, cause);
        this.codeErreur = codeErreur;
    }

    public int getCodeErreur() { return codeErreur; }
}