import java.util.List;

public class PageAdherents extends PageTableau<Adherant>
{
    private static final long serialVersionUID = 1L;

    public PageAdherents (FenetrePrincipale app)
    {
        super(app, new String[] { "Tous", "Etudiants", "Enseignants", "En retard" },
            "Nom", "Prénom", "Statut", "Livres", "Ordinateurs", "Situation");
        entete("Adhérents", Ui.boutonPrincipal("Ajouter", Icone.Forme.PLUS, () -> AdherantButton.ouvrir(app, null)));
        action("Nouvel emprunt", Icone.Forme.EMPRUNT, a -> true, a -> app.nouvelEmprunt(a, null));
        action("Modifier", Icone.Forme.CRAYON, a -> true, a -> AdherantButton.ouvrir(app, a));
        action("Supprimer", Icone.Forme.CORBEILLE, a -> a.livres.isEmpty() && a.ordinateurs.isEmpty(), a -> app.supprimer(a));
        construire();
    }

    @Override
    protected List<Adherant> tout ()
    {
        java.util.ArrayList<Adherant> liste = new java.util.ArrayList<>(gestion.adherants());
        liste.sort(java.util.Comparator.comparing(a -> Ui.simplifier(a.getnom() + " " + a.getprenom())));
        return liste;
    }

    @Override
    protected Object valeur (Adherant a, int colonne)
    {
        switch (colonne)
        {
            case 0: return a.getnom();
            case 1: return a.getprenom();
            case 2: return a.gestatut() == Statut.ETUDIANT ? "Etudiant" : "Enseignant";
            case 3: return a.livres.size() + " / " + Adherant.MAX_LIVRES;
            case 4: return a.ordinateurs.size() + " / " + Adherant.MAX_ORDINATEURS;
            default:
                int retards = gestion.nombreRetards(a);
                return retards > 0 ? new Pastille(Ui.pluriel(retards, "retard"), Pastille.Genre.ORANGE)
                    : a.livres.isEmpty() && a.ordinateurs.isEmpty() ? new Pastille("Aucun emprunt", Pastille.Genre.GRIS)
                    : new Pastille("À jour", Pastille.Genre.VERT);
        }
    }

    @Override
    protected String texteCherche (Adherant a) { return a.getnom() + " " + a.getprenom() + " " + a.gestatut(); }

    @Override
    protected boolean garder (Adherant a, int filtre)
    {
        switch (filtre)
        {
            case 1: return a.gestatut() == Statut.ETUDIANT;
            case 2: return a.gestatut() == Statut.ENSEIGNANT;
            case 3: return gestion.nombreRetards(a) > 0;
            default: return true;
        }
    }

    @Override
    protected void ouvrir (Adherant a) { app.ouvrirFiche(a); }

    @Override
    protected String resume () { return Ui.pluriel(tout().size(), "adhérent"); }

    @Override
    protected String[] messageVide ()
    {
        return new String[] { "Aucun adhérent pour le moment", "Cliquez sur « Ajouter » pour inscrire le premier." };
    }

    @Override
    protected String nomFichier () { return "adherents.csv"; }
}
