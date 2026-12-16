import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Enregistre la bibliothèque dans un fichier SQLite (aucun serveur à installer).
 * La table emprunts dit qui a quoi : un emprunt sans date_retour est en cours.
 */
public class BaseDeDonnees
{
    private static final int VERSION = 3;

    private final Connection connexion;

    public BaseDeDonnees (String fichier) throws SQLException
    {
        File f = new File(fichier);
        boolean existait = f.length() > 0;
        connexion = DriverManager.getConnection("jdbc:sqlite:" + fichier);
        int version = lireEntier("PRAGMA user_version");
        if (version > VERSION)
        {
            throw new SQLException("Ce fichier vient d'une version plus récente de l'application.");
        }
        if (version < VERSION)
        {
            if (existait)
            {
                copierAvantMigration(f);
            }
            enLot(() -> creerTables());
        }
    }

    private void copierAvantMigration (File fichier) throws SQLException
    {
        File copie = new File(fichier.getPath() + ".v2");
        try
        {
            Files.copy(fichier.toPath(), copie.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        catch (IOException ex)
        {
            throw new SQLException("Impossible de sauvegarder l'ancienne base avant la mise à jour : " + ex.getMessage());
        }
    }

    /** Crée les tables, ou met à jour celles de la version 2.0 en gardant leur contenu. */
    private void creerTables () throws SQLException
    {
        executer("CREATE TABLE IF NOT EXISTS adherants (id INTEGER PRIMARY KEY, nom TEXT NOT NULL, "
            + "prenom TEXT NOT NULL, statut TEXT NOT NULL)");
        executer("CREATE TABLE IF NOT EXISTS livres (id INTEGER PRIMARY KEY, titre TEXT NOT NULL, "
            + "auteur TEXT NOT NULL, editeur TEXT NOT NULL, adherant_id INTEGER)");
        executer("CREATE TABLE IF NOT EXISTS ordinateurs (id INTEGER PRIMARY KEY, marque TEXT NOT NULL, "
            + "system TEXT NOT NULL, en_panne INTEGER NOT NULL, adherant_id INTEGER)");
        executer("ALTER TABLE livres ADD COLUMN genre TEXT NOT NULL DEFAULT ''");
        executer("CREATE TABLE bandes_dessinees (id INTEGER PRIMARY KEY, titre TEXT NOT NULL, "
            + "auteur TEXT NOT NULL, dessinateur TEXT NOT NULL, genre TEXT NOT NULL DEFAULT '')");
        executer("CREATE TABLE emprunts (id INTEGER PRIMARY KEY, est_livre INTEGER NOT NULL, objet_id INTEGER, "
            + "nom_objet TEXT NOT NULL, adherant_id INTEGER, nom_adherant TEXT NOT NULL, "
            + "date_emprunt TEXT NOT NULL, date_prevue TEXT NOT NULL, date_retour TEXT)");
        executer("CREATE TABLE parametres (cle TEXT PRIMARY KEY, valeur TEXT NOT NULL)");

        // La version 2.0 notait l'emprunteur sur l'objet, sans date : l'emprunt est daté d'aujourd'hui
        LocalDate jour = LocalDate.now();
        String colonnes = "INSERT INTO emprunts (est_livre, objet_id, nom_objet, adherant_id, nom_adherant, "
            + "date_emprunt, date_prevue) ";
        executer(colonnes + "SELECT 1, o.id, o.titre || ' (' || o.auteur || ')', a.id, a.prenom || ' ' || a.nom, ?, ? "
            + "FROM livres o JOIN adherants a ON a.id = o.adherant_id",
            jour.toString(), jour.plusDays(Gestion.DUREE_LIVRE).toString());
        executer(colonnes + "SELECT 0, o.id, o.marque || ' (' || o.system || ')', a.id, a.prenom || ' ' || a.nom, ?, ? "
            + "FROM ordinateurs o JOIN adherants a ON a.id = o.adherant_id",
            jour.toString(), jour.plusDays(Gestion.DUREE_ORDINATEUR).toString());
        executer("UPDATE livres SET adherant_id = NULL");
        executer("UPDATE ordinateurs SET adherant_id = NULL");
        executer("PRAGMA user_version = " + VERSION);
    }

    /** Remplit la bibliothèque avec ce qui a été enregistré les fois précédentes. */
    public void charger (Bibliotheque biblio) throws SQLException
    {
        try (Statement requete = connexion.createStatement())
        {
            try (ResultSet ligne = requete.executeQuery("SELECT * FROM adherants ORDER BY id"))
            {
                while (ligne.next())
                {
                    Adherant adherant = new Adherant(ligne.getString("nom"), ligne.getString("prenom"),
                        Statut.valueOf(ligne.getString("statut")));
                    adherant.setId(ligne.getInt("id"));
                    biblio.ListeAdherant.add(adherant);
                }
            }
            try (ResultSet ligne = requete.executeQuery("SELECT * FROM livres ORDER BY id"))
            {
                while (ligne.next())
                {
                    Livre livre = new Livre(ligne.getString("titre"), ligne.getString("auteur"),
                        ligne.getString("editeur"), true);
                    livre.setId(ligne.getInt("id"));
                    livre.setGenre(ligne.getString("genre"));
                    biblio.ListeDocument.add(livre);
                }
            }
            try (ResultSet ligne = requete.executeQuery("SELECT * FROM bandes_dessinees ORDER BY id"))
            {
                while (ligne.next())
                {
                    BandeDessinee bande = new BandeDessinee(ligne.getString("titre"), ligne.getString("auteur"),
                        ligne.getString("dessinateur"));
                    bande.setId(ligne.getInt("id"));
                    bande.setGenre(ligne.getString("genre"));
                    biblio.ListeDocument.add(bande);
                }
            }
            try (ResultSet ligne = requete.executeQuery("SELECT * FROM ordinateurs ORDER BY id"))
            {
                while (ligne.next())
                {
                    OrdinateurPortable ordinateur = new OrdinateurPortable(ligne.getBoolean("en_panne"),
                        ligne.getString("marque"), Os.valueOf(ligne.getString("system")), true);
                    ordinateur.setId(ligne.getInt("id"));
                    biblio.ListeMateriel.add(ordinateur);
                }
            }
            chargerEmprunts(biblio, requete);
        }
    }

    private void chargerEmprunts (Bibliotheque biblio, Statement requete) throws SQLException
    {
        java.util.HashMap<Integer, Adherant> adherants = new java.util.HashMap<>();
        for (Adherant adherant : biblio.ListeAdherant)
        {
            adherants.put(adherant.getId(), adherant);
        }
        java.util.HashMap<Integer, Empruntable> livres = new java.util.HashMap<>();
        for (Document document : biblio.ListeDocument)
        {
            if (document instanceof Livre)
            {
                livres.put(document.getId(), (Livre) document);
            }
        }
        java.util.HashMap<Integer, Empruntable> ordinateurs = new java.util.HashMap<>();
        for (Materiel materiel : biblio.ListeMateriel)
        {
            ordinateurs.put(materiel.getId(), (Empruntable) materiel);
        }

        try (ResultSet ligne = requete.executeQuery("SELECT * FROM emprunts ORDER BY id"))
        {
            while (ligne.next())
            {
                boolean estLivre = ligne.getBoolean("est_livre");
                // getInt renvoie 0 pour NULL, et aucune fiche n'a l'id 0
                Empruntable objet = (estLivre ? livres : ordinateurs).get(ligne.getInt("objet_id"));
                Adherant adherant = adherants.get(ligne.getInt("adherant_id"));
                String retour = ligne.getString("date_retour");
                Emprunt emprunt = new Emprunt(objet, adherant, ligne.getString("nom_objet"),
                    ligne.getString("nom_adherant"), estLivre, LocalDate.parse(ligne.getString("date_emprunt")),
                    LocalDate.parse(ligne.getString("date_prevue")), retour == null ? null : LocalDate.parse(retour));
                emprunt.setId(ligne.getInt("id"));
                biblio.ListeEmprunt.add(emprunt);
                if (emprunt.estEnCours() && objet != null && adherant != null)
                {
                    objet.emprunter();
                    if (estLivre)
                    {
                        adherant.livres.add((Livre) objet);
                    }
                    else
                    {
                        adherant.ordinateurs.add((OrdinateurPortable) objet);
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------- Fiches

    public void ajouter (Adherant a) throws SQLException
    {
        a.setId(inserer("INSERT INTO adherants (nom, prenom, statut) VALUES (?, ?, ?)",
            a.getnom(), a.getprenom(), a.gestatut().name()));
    }

    public void modifier (Adherant a) throws SQLException
    {
        executer("UPDATE adherants SET nom = ?, prenom = ?, statut = ? WHERE id = ?",
            a.getnom(), a.getprenom(), a.gestatut().name(), a.getId());
    }

    public void supprimer (Adherant a) throws SQLException
    {
        enLot(() -> {
            executer("UPDATE emprunts SET adherant_id = NULL, nom_adherant = ? WHERE adherant_id = ?",
                a.toString(), a.getId());
            executer("DELETE FROM adherants WHERE id = ?", a.getId());
        });
    }

    public void ajouter (Document d) throws SQLException
    {
        if (d instanceof Livre)
        {
            d.setId(inserer("INSERT INTO livres (titre, auteur, editeur, genre) VALUES (?, ?, ?, ?)",
                d.getTitre(), d.getAuteur(), ((Livre) d).getEditeur(), d.getGenre()));
        }
        else
        {
            d.setId(inserer("INSERT INTO bandes_dessinees (titre, auteur, dessinateur, genre) VALUES (?, ?, ?, ?)",
                d.getTitre(), d.getAuteur(), ((BandeDessinee) d).getDessinateur(), d.getGenre()));
        }
    }

    public void modifier (Document d) throws SQLException
    {
        if (d instanceof Livre)
        {
            executer("UPDATE livres SET titre = ?, auteur = ?, editeur = ?, genre = ? WHERE id = ?",
                d.getTitre(), d.getAuteur(), ((Livre) d).getEditeur(), d.getGenre(), d.getId());
        }
        else
        {
            executer("UPDATE bandes_dessinees SET titre = ?, auteur = ?, dessinateur = ?, genre = ? WHERE id = ?",
                d.getTitre(), d.getAuteur(), ((BandeDessinee) d).getDessinateur(), d.getGenre(), d.getId());
        }
    }

    public void supprimer (Document d) throws SQLException
    {
        enLot(() -> {
            if (d instanceof Livre)
            {
                oublierObjet(true, d.getId(), d.toString());
                executer("DELETE FROM livres WHERE id = ?", d.getId());
            }
            else
            {
                executer("DELETE FROM bandes_dessinees WHERE id = ?", d.getId());
            }
        });
    }

    public void ajouter (OrdinateurPortable o) throws SQLException
    {
        o.setId(inserer("INSERT INTO ordinateurs (marque, system, en_panne) VALUES (?, ?, ?)",
            o.getMarque(), o.getSystem().name(), o.getEtat()));
    }

    public void modifier (OrdinateurPortable o) throws SQLException
    {
        executer("UPDATE ordinateurs SET marque = ?, system = ?, en_panne = ? WHERE id = ?",
            o.getMarque(), o.getSystem().name(), o.getEtat(), o.getId());
    }

    public void supprimer (OrdinateurPortable o) throws SQLException
    {
        enLot(() -> {
            oublierObjet(false, o.getId(), o.toString());
            executer("DELETE FROM ordinateurs WHERE id = ?", o.getId());
        });
    }

    // SQLite peut réutiliser un id supprimé : l'historique ne doit plus pointer dessus
    private void oublierObjet (boolean estLivre, int id, String nom) throws SQLException
    {
        executer("UPDATE emprunts SET objet_id = NULL, nom_objet = ? WHERE est_livre = ? AND objet_id = ?",
            nom, estLivre, id);
    }

    // ---------------------------------------------------------------- Emprunts

    public void ajouter (Emprunt e) throws SQLException
    {
        int idObjet = e.estUnLivre() ? ((Livre) e.getObjet()).getId() : ((OrdinateurPortable) e.getObjet()).getId();
        e.setId(inserer("INSERT INTO emprunts (est_livre, objet_id, nom_objet, adherant_id, nom_adherant, "
            + "date_emprunt, date_prevue, date_retour) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
            e.estUnLivre(), idObjet, e.getNomObjet(), e.getAdherant().getId(), e.getNomAdherant(),
            e.getDateEmprunt().toString(), e.getDatePrevue().toString(), texte(e.getDateRetour())));
    }

    public void modifierDates (Emprunt e, LocalDate prevue, LocalDate retour) throws SQLException
    {
        executer("UPDATE emprunts SET date_prevue = ?, date_retour = ? WHERE id = ?",
            prevue.toString(), texte(retour), e.getId());
    }

    private String texte (LocalDate date)
    {
        return date == null ? null : date.toString();
    }

    // ---------------------------------------------------------------- Paramètres et entretien

    public String lireParametre (String cle, String defaut) throws SQLException
    {
        try (PreparedStatement requete = connexion.prepareStatement("SELECT valeur FROM parametres WHERE cle = ?"))
        {
            requete.setString(1, cle);
            try (ResultSet ligne = requete.executeQuery())
            {
                return ligne.next() ? ligne.getString(1) : defaut;
            }
        }
    }

    public void ecrireParametre (String cle, String valeur) throws SQLException
    {
        executer("INSERT OR REPLACE INTO parametres (cle, valeur) VALUES (?, ?)", cle, valeur);
    }

    /** Supprime toutes les fiches et tous les emprunts, mais garde les paramètres. */
    public void vider () throws SQLException
    {
        enLot(() -> {
            for (String table : new String[] { "emprunts", "livres", "bandes_dessinees", "ordinateurs", "adherants" })
            {
                executer("DELETE FROM " + table);
            }
        });
    }

    /** Écrit une copie complète de la base dans un nouveau fichier. */
    public void copierVers (File fichier) throws SQLException
    {
        executer("VACUUM INTO ?", fichier.getPath());
    }

    public interface Travail
    {
        void faire () throws SQLException;
    }

    /** Fait tout le travail, ou rien du tout si une étape échoue. */
    public void enLot (Travail travail) throws SQLException
    {
        if (connexion.getAutoCommit() == false) // déjà dans un lot
        {
            travail.faire();
            return;
        }
        connexion.setAutoCommit(false);
        try
        {
            travail.faire();
            connexion.commit();
        }
        catch (SQLException | RuntimeException ex)
        {
            connexion.rollback();
            throw ex;
        }
        finally
        {
            connexion.setAutoCommit(true);
        }
    }

    // ---------------------------------------------------------------- Outils SQL

    private void executer (String sql, Object... valeurs) throws SQLException
    {
        try (PreparedStatement requete = connexion.prepareStatement(sql))
        {
            for (int i = 0; i < valeurs.length; i++)
            {
                requete.setObject(i + 1, valeurs[i]);
            }
            requete.execute();
        }
    }

    private int inserer (String sql, Object... valeurs) throws SQLException
    {
        executer(sql, valeurs);
        return lireEntier("SELECT last_insert_rowid()");
    }

    private int lireEntier (String sql) throws SQLException
    {
        try (Statement requete = connexion.createStatement(); ResultSet ligne = requete.executeQuery(sql))
        {
            return ligne.next() ? ligne.getInt(1) : 0;
        }
    }
}
