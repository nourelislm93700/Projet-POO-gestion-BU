import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Toutes les opérations de l'application : vérifie les règles, enregistre dans la base,
 * puis met à jour la bibliothèque en mémoire. Les pages passent toujours par cette classe.
 */
public class Gestion
{
    public static final int DUREE_LIVRE = 21;
    public static final int DUREE_ORDINATEUR = 7;
    /** Dans les listes et les exports, distingue le dessinateur d'une BD de l'éditeur d'un livre. */
    public static final String DESSIN = "Dessin : ";

    private Bibliotheque biblio = new Bibliotheque();
    private BaseDeDonnees base; // null si la base n'a pas pu être ouverte : rien n'est alors enregistré
    private String nomFichier;
    private final HashMap<String, String> parametres = new HashMap<>();

    public void ouvrir (String fichier) throws SQLException
    {
        BaseDeDonnees nouvelle = new BaseDeDonnees(fichier);
        Bibliotheque contenu = new Bibliotheque();
        nouvelle.charger(contenu);
        base = nouvelle;
        biblio = contenu;
        nomFichier = fichier;
    }

    public boolean estEnregistree ()
    {
        return base != null;
    }

    private void enregistrer (BaseDeDonnees.Travail travail) throws Refus
    {
        if (base == null)
        {
            return;
        }
        try
        {
            travail.faire();
        }
        catch (SQLException ex)
        {
            throw new Refus("L'enregistrement a échoué, rien n'a été modifié. " + ex.getMessage());
        }
    }

    // ---------------------------------------------------------------- Lecture

    public List<Document> documents ()
    {
        return biblio.ListeDocument;
    }

    public List<OrdinateurPortable> ordinateurs ()
    {
        ArrayList<OrdinateurPortable> liste = new ArrayList<>();
        for (Materiel materiel : biblio.ListeMateriel)
        {
            liste.add((OrdinateurPortable) materiel);
        }
        return liste;
    }

    public List<Adherant> adherants ()
    {
        return biblio.ListeAdherant;
    }

    public List<Emprunt> emprunts ()
    {
        return biblio.ListeEmprunt;
    }

    public boolean estVide ()
    {
        return documents().isEmpty() && biblio.ListeMateriel.isEmpty() && adherants().isEmpty()
            && emprunts().isEmpty();
    }

    /** Livres et ordinateurs que l'on peut emprunter maintenant. */
    public List<Empruntable> disponibles ()
    {
        ArrayList<Empruntable> liste = new ArrayList<>();
        for (Document document : documents())
        {
            if (document instanceof Empruntable && estEmpruntable((Empruntable) document))
            {
                liste.add((Empruntable) document);
            }
        }
        for (OrdinateurPortable ordinateur : ordinateurs())
        {
            if (estEmpruntable(ordinateur))
            {
                liste.add(ordinateur);
            }
        }
        return liste;
    }

    public boolean estEmpruntable (Empruntable objet)
    {
        boolean enPanne = objet instanceof Materiel && ((Materiel) objet).getEtat();
        return objet.estDisponible() && !enPanne;
    }

    public Emprunt empruntEnCours (Object objet)
    {
        for (Emprunt emprunt : emprunts())
        {
            if (emprunt.estEnCours() && emprunt.getObjet() == objet)
            {
                return emprunt;
            }
        }
        return null;
    }

    /** Emprunts de cet adhérent, de ce livre ou de cet ordinateur, du plus récent au plus ancien. */
    public List<Emprunt> historique (Object fiche)
    {
        ArrayList<Emprunt> liste = new ArrayList<>();
        for (Emprunt emprunt : emprunts())
        {
            if (emprunt.getAdherant() == fiche || emprunt.getObjet() == fiche)
            {
                liste.add(emprunt);
            }
        }
        liste.sort((a, b) -> b.getDateEmprunt().compareTo(a.getDateEmprunt()));
        return liste;
    }

    public int nombreRetards (Adherant adherant)
    {
        int nombre = 0;
        for (Emprunt emprunt : emprunts())
        {
            if (emprunt.estEnRetard() && (adherant == null || emprunt.getAdherant() == adherant))
            {
                nombre++;
            }
        }
        return nombre;
    }

    /** Vide si tout va bien, sinon la raison pour laquelle cet adhérent ne peut pas emprunter cet objet. */
    public String limiteAtteinte (Adherant adherant, Empruntable objet)
    {
        if (objet instanceof Livre && adherant.livres.size() >= Adherant.MAX_LIVRES)
        {
            return adherant + " a déjà " + Adherant.MAX_LIVRES + " livres, le maximum.";
        }
        if (objet instanceof OrdinateurPortable && adherant.ordinateurs.size() >= Adherant.MAX_ORDINATEURS)
        {
            return adherant + " a déjà un ordinateur, le maximum.";
        }
        return "";
    }

    // ---------------------------------------------------------------- Fiches

    public void ajouter (Document document) throws Refus
    {
        enregistrer(() -> base.ajouter(document));
        biblio.ajouterDocument(document);
    }

    public void ajouter (OrdinateurPortable ordinateur) throws Refus
    {
        enregistrer(() -> base.ajouter(ordinateur));
        biblio.ajouterMateriel(ordinateur);
    }

    public void ajouter (Adherant adherant) throws Refus
    {
        enregistrer(() -> base.ajouter(adherant));
        biblio.ajouterAdherant(adherant);
    }

    /** precision : l'éditeur d'un livre, ou le dessinateur d'une BD. */
    public void modifier (Document document, String titre, String auteur, String precision, String genre) throws Refus
    {
        Document copie = document instanceof Livre
            ? new Livre(titre, auteur, precision, true) : new BandeDessinee(titre, auteur, precision);
        copie.setGenre(genre);
        copie.setId(document.getId());
        enregistrer(() -> base.modifier(copie));
        document.setTitre(titre);
        document.setAuteur(auteur);
        document.setGenre(genre);
        if (document instanceof Livre)
        {
            ((Livre) document).setEditeur(precision);
        }
        else
        {
            ((BandeDessinee) document).setDessinateur(precision);
        }
    }

    public void modifier (OrdinateurPortable ordinateur, String marque, Os system, boolean enPanne) throws Refus
    {
        OrdinateurPortable copie = new OrdinateurPortable(enPanne, marque, system, true);
        copie.setId(ordinateur.getId());
        enregistrer(() -> base.modifier(copie));
        ordinateur.setMarque(marque);
        ordinateur.setSystem(system);
        ordinateur.setEtat(enPanne);
    }

    public void modifier (Adherant adherant, String nom, String prenom, Statut statut) throws Refus
    {
        Adherant copie = new Adherant(nom, prenom, statut);
        copie.setId(adherant.getId());
        enregistrer(() -> base.modifier(copie));
        adherant.setnom(nom);
        adherant.setprenom(prenom);
        adherant.setstatut(statut);
    }

    public void supprimer (Object fiche) throws Refus
    {
        if (fiche instanceof Adherant)
        {
            Adherant adherant = (Adherant) fiche;
            if (!adherant.livres.isEmpty() || !adherant.ordinateurs.isEmpty())
            {
                throw new Refus(adherant + " a encore des emprunts en cours : il faut d'abord les rendre.");
            }
            enregistrer(() -> base.supprimer(adherant));
            biblio.ListeAdherant.remove(adherant);
        }
        else
        {
            if (empruntEnCours(fiche) != null)
            {
                throw new Refus(fiche + " est emprunté : il faut d'abord le rendre.");
            }
            if (fiche instanceof Document)
            {
                enregistrer(() -> base.supprimer((Document) fiche));
                biblio.ListeDocument.remove(fiche);
            }
            else
            {
                enregistrer(() -> base.supprimer((OrdinateurPortable) fiche));
                biblio.ListeMateriel.remove(fiche);
            }
        }
        for (Emprunt emprunt : emprunts())
        {
            if (emprunt.getAdherant() == fiche)
            {
                emprunt.oublierAdherant();
            }
            if (emprunt.getObjet() == fiche)
            {
                emprunt.oublierObjet();
            }
        }
    }

    // ---------------------------------------------------------------- Emprunts

    public Emprunt emprunter (Adherant adherant, Empruntable objet, LocalDate jour, LocalDate prevue) throws Refus
    {
        // Les règles (5 livres, 1 ordinateur, pas de matériel en panne) sont dans Adherant
        String message = objet instanceof Livre
            ? adherant.emprunterLivre((Livre) objet) : adherant.emprunterOrdi((OrdinateurPortable) objet);
        if (biblio.getEmprunteur(objet) != adherant || empruntEnCours(objet) != null)
        {
            throw new Refus(message);
        }
        Emprunt emprunt = new Emprunt(objet, adherant, jour, prevue);
        try
        {
            enregistrer(() -> base.ajouter(emprunt));
        }
        catch (Refus ex)
        {
            retirer(adherant, objet);
            throw ex;
        }
        biblio.ListeEmprunt.add(emprunt);
        return emprunt;
    }

    public void rendre (Emprunt emprunt, LocalDate jour) throws Refus
    {
        if (!emprunt.estEnCours())
        {
            throw new Refus("Cet emprunt est déjà terminé.");
        }
        enregistrer(() -> base.modifierDates(emprunt, emprunt.getDatePrevue(), jour));
        emprunt.setDateRetour(jour);
        retirer(emprunt.getAdherant(), emprunt.getObjet());
    }

    private void retirer (Adherant adherant, Empruntable objet)
    {
        if (objet instanceof Livre)
        {
            adherant.rendreLivre((Livre) objet);
        }
        else
        {
            adherant.rendreOrdi((OrdinateurPortable) objet);
        }
    }

    /** Annule un retour fait par erreur, si l'objet et l'adhérent le permettent encore. */
    public void annulerRetour (Emprunt emprunt) throws Refus
    {
        Adherant adherant = emprunt.getAdherant();
        Empruntable objet = emprunt.getObjet();
        if (adherant == null || objet == null || !estEmpruntable(objet) || !limiteAtteinte(adherant, objet).isEmpty())
        {
            throw new Refus("Ce retour ne peut plus être annulé.");
        }
        enregistrer(() -> base.modifierDates(emprunt, emprunt.getDatePrevue(), null));
        emprunt.setDateRetour(null);
        if (objet instanceof Livre)
        {
            adherant.emprunterLivre((Livre) objet);
        }
        else
        {
            adherant.emprunterOrdi((OrdinateurPortable) objet);
        }
    }

    /** Repousse la date de retour, à partir d'aujourd'hui si elle est déjà passée. */
    public void prolonger (Emprunt emprunt, int jours) throws Refus
    {
        LocalDate depart = emprunt.estEnRetard() ? LocalDate.now() : emprunt.getDatePrevue();
        LocalDate prevue = depart.plusDays(jours);
        enregistrer(() -> base.modifierDates(emprunt, prevue, null));
        emprunt.setDatePrevue(prevue);
    }

    // ---------------------------------------------------------------- Paramètres

    public String parametre (String cle, String defaut)
    {
        if (!parametres.containsKey(cle))
        {
            String valeur = defaut;
            try
            {
                valeur = base == null ? defaut : base.lireParametre(cle, defaut);
            }
            catch (SQLException ex)
            {
                System.err.println("Paramètre illisible : " + cle + " (" + ex.getMessage() + ")");
            }
            parametres.put(cle, valeur);
        }
        return parametres.get(cle);
    }

    public void changerParametre (String cle, String valeur) throws Refus
    {
        enregistrer(() -> base.ecrireParametre(cle, valeur));
        parametres.put(cle, valeur);
    }

    /** Durée d'emprunt en jours pour ce type d'objet. */
    public int duree (boolean livre)
    {
        return livre ? Integer.parseInt(parametre("duree_livre", "" + DUREE_LIVRE))
            : Integer.parseInt(parametre("duree_ordinateur", "" + DUREE_ORDINATEUR));
    }

    // ---------------------------------------------------------------- Entretien

    public void sauvegarder (File fichier) throws Refus
    {
        if (base == null)
        {
            throw new Refus("La base de données n'est pas ouverte : il n'y a rien à copier.");
        }
        // La copie est d'abord écrite à côté : un échec n'abîme pas un fichier déjà présent
        File provisoire = new File(fichier.getPath() + ".tmp");
        try
        {
            if (fichier.getCanonicalFile().equals(new File(nomFichier).getCanonicalFile()))
            {
                throw new Refus("Choisissez un autre nom : ce fichier est la base utilisée par l'application.");
            }
            Files.deleteIfExists(provisoire.toPath());
            base.copierVers(provisoire);
            Files.move(provisoire.toPath(), fichier.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        catch (SQLException | IOException ex)
        {
            throw new Refus("La copie a échoué. " + ex.getMessage());
        }
    }

    public void vider () throws Refus
    {
        enregistrer(() -> base.vider());
        biblio = new Bibliotheque();
    }

    /**
     * Ajoute les documents d'un fichier CSV dont la première ligne contient au moins Titre et Auteur.
     * Renvoie le nombre de documents ajoutés, déjà présents et incomplets.
     */
    public int[] importer (List<String[]> lignes) throws Refus
    {
        int[] place = { -1, -1, -1, -1 };
        if (!lignes.isEmpty())
        {
            String[] entetes = lignes.get(0);
            for (int i = 0; i < entetes.length; i++)
            {
                int colonne = java.util.Arrays.asList("titre", "auteur", "editeur", "genre")
                    .indexOf(Ui.simplifier(entetes[i].trim()));
                if (colonne >= 0)
                {
                    place[colonne] = i;
                }
            }
        }
        if (place[0] < 0 || place[1] < 0)
        {
            throw new Refus("La première ligne du fichier doit contenir les colonnes Titre et Auteur.");
        }
        java.util.HashSet<String> connus = new java.util.HashSet<>();
        for (Document document : documents())
        {
            connus.add(Ui.simplifier(document.getTitre() + "|" + document.getAuteur()));
        }
        int[] bilan = new int[3];
        enLot(() -> {
            for (String[] ligne : lignes.subList(1, lignes.size()))
            {
                String titre = cellule(ligne, place[0]);
                String auteur = cellule(ligne, place[1]);
                String editeur = cellule(ligne, place[2]);
                if (titre.isEmpty() || auteur.isEmpty())
                {
                    bilan[2]++;
                }
                else if (!connus.add(Ui.simplifier(titre + "|" + auteur)))
                {
                    bilan[1]++;
                }
                else
                {
                    Document document = editeur.startsWith(DESSIN)
                        ? new BandeDessinee(titre, auteur, editeur.substring(DESSIN.length()))
                        : new Livre(titre, auteur, editeur, true);
                    document.setGenre(cellule(ligne, place[3]));
                    ajouter(document);
                    bilan[0]++;
                }
            }
        });
        return bilan;
    }

    private String cellule (String[] ligne, int colonne)
    {
        return colonne >= 0 && colonne < ligne.length ? ligne[colonne] : "";
    }

    public interface Operations
    {
        void faire () throws Refus;
    }

    /** Fait plusieurs opérations d'un coup. Si l'une échoue, aucune n'est gardée. */
    public void enLot (Operations operations) throws Refus
    {
        if (base == null)
        {
            operations.faire();
            return;
        }
        Refus[] refus = new Refus[1];
        try
        {
            base.enLot(() -> {
                try
                {
                    operations.faire();
                }
                catch (Refus ex)
                {
                    refus[0] = ex;
                    throw new SQLException(ex.getMessage());
                }
            });
        }
        catch (SQLException ex)
        {
            recharger();
            throw refus[0] != null ? refus[0] : new Refus("L'enregistrement a échoué. " + ex.getMessage());
        }
    }

    private void recharger () throws Refus
    {
        try
        {
            Bibliotheque contenu = new Bibliotheque();
            base.charger(contenu);
            biblio = contenu;
        }
        catch (SQLException ex)
        {
            throw new Refus("La base de données n'est plus lisible. " + ex.getMessage());
        }
    }
}
