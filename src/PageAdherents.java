import java.util.List;
import javax.swing.JTextField;
import javax.swing.JToggleButton;

public class PageAdherents extends PageTableau<Adherant>
{
    private static final long serialVersionUID = 1L;

    public PageAdherents (FenetrePrincipale app)
    {
        super(app, new String[] { "Tous", "Etudiants", "Enseignants", "En retard" },
            "Nom", "Prénom", "Statut", "Livres", "Ordinateurs", "Situation");
        entete("Adhérents", Ui.boutonPrincipal("Ajouter", Icone.Forme.PLUS, () -> editer(null)));
        action("Nouvel emprunt", Icone.Forme.EMPRUNT, a -> true, a -> app.nouvelEmprunt(a, null));
        action("Modifier", Icone.Forme.CRAYON, a -> true, this::editer);
        action("Supprimer", Icone.Forme.CORBEILLE, a -> a.livres.isEmpty() && a.ordinateurs.isEmpty(), a -> app.supprimer(a));
        construire();
    }

    @Override
    protected List<Adherant> tout () { return gestion.adherants(); }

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

    private void editer (Adherant adherant)
    {
        boolean nouveau = adherant == null;
        JTextField[] champs = new JTextField[2];
        JToggleButton[][] statut = new JToggleButton[1][];
        Formulaire formulaire = new Formulaire(this, nouveau ? "Ajouter un adhérent" : "Modifier",
            nouveau ? "Ajouter" : "Enregistrer", () -> {
                String nom = Formulaire.obligatoire(champs[0], "Nom");
                String prenom = Formulaire.obligatoire(champs[1], "Prénom");
                Statut choisi = Formulaire.choisi(statut[0]) == 0 ? Statut.ETUDIANT : Statut.ENSEIGNANT;
                if (nouveau)
                {
                    gestion.ajouter(new Adherant(nom, prenom, choisi));
                }
                else
                {
                    gestion.modifier(adherant, nom, prenom, choisi);
                }
                app.change("La fiche de " + prenom + " " + nom + (nouveau ? " est créée." : " est modifiée."));
            });
        champs[0] = formulaire.ajouterTexte("Nom", nouveau ? "" : adherant.getnom(), "");
        champs[1] = formulaire.ajouterTexte("Prénom", nouveau ? "" : adherant.getprenom(), "");
        statut[0] = formulaire.ajouterChoix("Statut", !nouveau && adherant.gestatut() == Statut.ENSEIGNANT ? 1 : 0,
            "Etudiant", "Enseignant");
        formulaire.ouvrir();
    }
}
