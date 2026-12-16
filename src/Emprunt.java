import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Un emprunt, en cours ou terminé. Les noms sont gardés à part : l'historique
 * reste lisible même si le livre ou l'adhérent a été supprimé depuis.
 */
public class Emprunt
{
    private int id;
    private Empruntable objet;   // null si l'objet a été supprimé
    private Adherant adherant;   // null si l'adhérent a été supprimé
    private String nomObjet;
    private String nomAdherant;
    private final boolean livre;
    private final LocalDate dateEmprunt;
    private LocalDate datePrevue;
    private LocalDate dateRetour; // null tant que l'objet n'est pas rendu

    public Emprunt (Empruntable objet, Adherant adherant, LocalDate dateEmprunt, LocalDate datePrevue)
    {
        this(objet, adherant, objet.toString(), adherant.toString(), objet instanceof Livre,
            dateEmprunt, datePrevue, null);
    }

    public Emprunt (Empruntable objet, Adherant adherant, String nomObjet, String nomAdherant, boolean livre,
        LocalDate dateEmprunt, LocalDate datePrevue, LocalDate dateRetour)
    {
        this.objet = objet;
        this.adherant = adherant;
        this.nomObjet = nomObjet;
        this.nomAdherant = nomAdherant;
        this.livre = livre;
        this.dateEmprunt = dateEmprunt;
        this.datePrevue = datePrevue;
        this.dateRetour = dateRetour;
    }

    public int getId () { return id; }
    public void setId (int id) { this.id = id; }
    public Empruntable getObjet () { return objet; }
    public Adherant getAdherant () { return adherant; }
    public boolean estUnLivre () { return livre; }
    public LocalDate getDateEmprunt () { return dateEmprunt; }
    public LocalDate getDatePrevue () { return datePrevue; }
    public void setDatePrevue (LocalDate date) { this.datePrevue = date; }
    public LocalDate getDateRetour () { return dateRetour; }
    public void setDateRetour (LocalDate date) { this.dateRetour = date; }

    public String getNomObjet ()
    {
        return objet != null ? objet.toString() : nomObjet;
    }

    public String getNomAdherant ()
    {
        return adherant != null ? adherant.toString() : nomAdherant;
    }

    public void oublierObjet ()
    {
        nomObjet = getNomObjet();
        objet = null;
    }

    public void oublierAdherant ()
    {
        nomAdherant = getNomAdherant();
        adherant = null;
    }

    public boolean estEnCours ()
    {
        return dateRetour == null;
    }

    public boolean estEnRetard ()
    {
        return estEnCours() && joursRestants() < 0;
    }

    /** Jours avant la date prévue ; négatif si elle est dépassée. */
    public long joursRestants ()
    {
        return ChronoUnit.DAYS.between(LocalDate.now(), datePrevue);
    }
}
