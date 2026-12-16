import java.util.ArrayList;
public class Adherant 
{
    private static final int MAX_LIVRES = 5;
    private static final int MAX_ORDINATEURS = 1;

    private int id;
    private String nom;
    private String prenom;
    private Statut statut;
    ArrayList<Livre> livres;
    ArrayList<OrdinateurPortable> ordinateurs;
    

    public Adherant (String nom , String prenom , Statut statut) 
    {
    this.nom = nom;
    this.prenom = prenom;
    this.statut = statut;
    livres = new ArrayList<Livre>();
    ordinateurs = new ArrayList<OrdinateurPortable>();


    }
    public String getnom ()
    {
        return this.nom;
    }
    public void setnom( String nom)
    {
        this.nom = nom;
    }
    public String getprenom ()
    {
        return this.prenom;
    }
    public void setprenom( String prenom)
    {
        this.prenom = prenom;
    }
    public Statut gestatut ()
    {
        return this.statut;
    }
    public void setstatut( Statut statut)
    {
        this.statut = statut;
    }

    public int getId ()
    {
        return this.id;
    }
    public void setId (int id)
    {
        this.id = id;
    }

    @Override
    public String toString ()
    {
        return getprenom() + " " + getnom();
    }

    // Chaque opération affiche son résultat et le renvoie, pour que la fenêtre puisse aussi l'afficher

    public String emprunterLivre (Livre objet)
    {
        if (objet.estDisponible() == false)
        {
            return afficher("Impossible d'emprunter : le livre n'est pas disponible pour le moment !");
        }
        if (livres.size() >= MAX_LIVRES)
        {
            return afficher("Impossible d'emprunter : " + this + " a déjà " + MAX_LIVRES + " livres (le maximum) !");
        }
        livres.add(objet);
        objet.emprunter();
        return afficher("Le livre a bien été emprunté par " + this);
    }

    public String emprunterOrdi (OrdinateurPortable objet)
    {
        if (objet.getEtat() == true)
        {
            return afficher("Impossible d'emprunter : l'ordinateur est en panne !");
        }
        if (objet.estDisponible() == false)
        {
            return afficher("Impossible d'emprunter : l'ordinateur n'est pas disponible pour le moment !");
        }
        if (ordinateurs.size() >= MAX_ORDINATEURS)
        {
            return afficher("Impossible d'emprunter : " + this + " a déjà un ordinateur (le maximum) !");
        }
        ordinateurs.add(objet);
        objet.emprunter();
        return afficher("L'ordinateur a bien été emprunté par " + this);
    }

    public String rendreLivre (Livre objet)
    {
        if (livres.remove(objet) == false)
        {
            return afficher(this + " n'a pas emprunté ce livre !");
        }
        objet.rendre();
        return afficher("Le livre a été rendu avec succès par " + this);
    }

    public String rendreOrdi (OrdinateurPortable objet)
    {
        if (ordinateurs.remove(objet) == false)
        {
            return afficher(this + " n'a pas emprunté cet ordinateur !");
        }
        objet.rendre();
        return afficher("L'ordinateur a été rendu avec succès par " + this);
    }

    private String afficher (String message)
    {
        System.out.println(message);
        return message;
    }
}
