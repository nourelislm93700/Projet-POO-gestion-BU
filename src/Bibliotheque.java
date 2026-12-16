import java.util.ArrayList;
public class Bibliotheque 
{
    ArrayList<Document> ListeDocument;
    ArrayList<Materiel> ListeMateriel;
    ArrayList<Adherant> ListeAdherant;
    ArrayList<Emprunt> ListeEmprunt; // en cours et terminés
    public Bibliotheque()
    {
        ListeDocument = new ArrayList<Document>();
        ListeMateriel = new ArrayList<Materiel>();
        ListeAdherant = new ArrayList<Adherant>();
        ListeEmprunt = new ArrayList<Emprunt>();

    }
    public void ajouterDocument (Document doc)
    {
        ListeDocument.add(doc);
        System.out.println("le document :  " + doc.getTitre() + " a été bien enregistré dans la Bibliothèque " );
    }
    public void ajouterMateriel (Materiel materiel)
    {
        ListeMateriel.add(materiel);
        System.out.println("le matériel  a été bien enregistré dans la Bibliothèque " );
    }
    public void ajouterAdherant (Adherant adherant)
    {
        ListeAdherant.add(adherant);
        System.out.println("l'Adhérent :  " + adherant.getprenom() + " " + adherant.getnom() + " a été bien enregistré dans la Bibliothèque " );
    }

    /** Renvoie l'adhérent qui a emprunté cet objet, ou null s'il n'est pas emprunté. */
    public Adherant getEmprunteur (Empruntable objet)
    {
        for (Adherant adherant : ListeAdherant)
        {
            if (adherant.livres.contains(objet) || adherant.ordinateurs.contains(objet))
            {
                return adherant;
            }
        }
        return null;
    }
}
