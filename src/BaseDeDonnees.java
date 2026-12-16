import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Enregistre la bibliothèque dans un fichier SQLite (aucun serveur à installer).
 * Un livre ou un ordinateur emprunté garde l'id de son emprunteur dans adherant_id ;
 * adherant_id vaut NULL quand l'objet est disponible.
 */
public class BaseDeDonnees
{
    private Connection connexion;

    public BaseDeDonnees (String fichier) throws SQLException
    {
        connexion = DriverManager.getConnection("jdbc:sqlite:" + fichier);
        creerTables();
    }

    private void creerTables () throws SQLException
    {
        try (Statement requete = connexion.createStatement())
        {
            requete.execute("CREATE TABLE IF NOT EXISTS adherants ("
                + "id INTEGER PRIMARY KEY, nom TEXT NOT NULL, prenom TEXT NOT NULL, statut TEXT NOT NULL)");
            requete.execute("CREATE TABLE IF NOT EXISTS livres ("
                + "id INTEGER PRIMARY KEY, titre TEXT NOT NULL, auteur TEXT NOT NULL, editeur TEXT NOT NULL, "
                + "adherant_id INTEGER REFERENCES adherants(id))");
            requete.execute("CREATE TABLE IF NOT EXISTS ordinateurs ("
                + "id INTEGER PRIMARY KEY, marque TEXT NOT NULL, system TEXT NOT NULL, en_panne INTEGER NOT NULL, "
                + "adherant_id INTEGER REFERENCES adherants(id))");
        }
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
                    Adherant emprunteur = trouverAdherant(biblio, ligne.getInt("adherant_id"));
                    Livre livre = new Livre(ligne.getString("titre"), ligne.getString("auteur"),
                        ligne.getString("editeur"), emprunteur == null);
                    livre.setId(ligne.getInt("id"));
                    biblio.ListeDocument.add(livre);
                    if (emprunteur != null)
                    {
                        emprunteur.livres.add(livre);
                    }
                }
            }
            try (ResultSet ligne = requete.executeQuery("SELECT * FROM ordinateurs ORDER BY id"))
            {
                while (ligne.next())
                {
                    Adherant emprunteur = trouverAdherant(biblio, ligne.getInt("adherant_id"));
                    OrdinateurPortable ordinateur = new OrdinateurPortable(ligne.getBoolean("en_panne"),
                        ligne.getString("marque"), Os.valueOf(ligne.getString("system")), emprunteur == null);
                    ordinateur.setId(ligne.getInt("id"));
                    biblio.ListeMateriel.add(ordinateur);
                    if (emprunteur != null)
                    {
                        emprunteur.ordinateurs.add(ordinateur);
                    }
                }
            }
        }
    }

    // getInt renvoie 0 pour NULL, et aucun adhérent n'a l'id 0
    private Adherant trouverAdherant (Bibliotheque biblio, int id)
    {
        for (Adherant adherant : biblio.ListeAdherant)
        {
            if (adherant.getId() == id)
            {
                return adherant;
            }
        }
        return null;
    }

    public void ajouterAdherant (Adherant adherant) throws SQLException
    {
        adherant.setId(inserer("INSERT INTO adherants (nom, prenom, statut) VALUES (?, ?, ?)",
            adherant.getnom(), adherant.getprenom(), adherant.gestatut().name()));
    }

    public void ajouterLivre (Livre livre) throws SQLException
    {
        livre.setId(inserer("INSERT INTO livres (titre, auteur, editeur) VALUES (?, ?, ?)",
            livre.getTitre(), livre.getAuteur(), livre.getEditeur()));
    }

    public void ajouterOrdinateur (OrdinateurPortable ordinateur) throws SQLException
    {
        ordinateur.setId(inserer("INSERT INTO ordinateurs (marque, system, en_panne) VALUES (?, ?, ?)",
            ordinateur.getMarque(), ordinateur.getSystem().name(), ordinateur.getEtat()));
    }

    private int inserer (String sql, Object... valeurs) throws SQLException
    {
        try (PreparedStatement requete = connexion.prepareStatement(sql))
        {
            for (int i = 0; i < valeurs.length; i++)
            {
                requete.setObject(i + 1, valeurs[i]);
            }
            requete.executeUpdate();
        }
        try (Statement requete = connexion.createStatement();
             ResultSet ligne = requete.executeQuery("SELECT last_insert_rowid()"))
        {
            ligne.next();
            return ligne.getInt(1);
        }
    }

    /** Enregistre qui a emprunté l'objet ; emprunteur == null veut dire que l'objet est rendu. */
    public void changerEmprunteur (Empruntable objet, Adherant emprunteur) throws SQLException
    {
        String table;
        int id;
        if (objet instanceof Livre)
        {
            table = "livres";
            id = ((Livre) objet).getId();
        }
        else
        {
            table = "ordinateurs";
            id = ((OrdinateurPortable) objet).getId();
        }
        try (PreparedStatement requete = connexion.prepareStatement(
            "UPDATE " + table + " SET adherant_id = ? WHERE id = ?"))
        {
            requete.setObject(1, emprunteur == null ? null : emprunteur.getId());
            requete.setInt(2, id);
            requete.executeUpdate();
        }
    }
}
