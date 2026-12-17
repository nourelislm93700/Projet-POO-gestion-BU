import java.util.List;

/** Emprunts en cours, en retard et historique complet. */
public class PageEmprunts extends PageTableau<Emprunt>
{
    private static final long serialVersionUID = 1L;

    public PageEmprunts (FenetrePrincipale app)
    {
        super(app, new String[] { "Tous", "En cours", "En retard", "Rendus" },
            "Document ou ordinateur", "Adhérent", "Emprunté le", "À rendre le", "Rendu le", "Etat");
        entete("Emprunts", Ui.boutonPrincipal("Nouvel emprunt", Icone.Forme.PLUS, () -> app.nouvelEmprunt(null, null)));
        action("Rendre", Icone.Forme.RETOUR, Emprunt::estEnCours, e -> app.rendre(e));
        action("Prolonger", Icone.Forme.CALENDRIER, Emprunt::estEnCours, e -> app.prolonger(e));
        construire();
        table.getColumnModel().getColumn(0).setPreferredWidth(Theme.px(230));
        table.getColumnModel().getColumn(1).setPreferredWidth(Theme.px(130));
        for (int date = 2; date <= 4; date++)
        {
            table.getColumnModel().getColumn(date).setMinWidth(Theme.px(116));
        }
        table.getColumnModel().getColumn(5).setPreferredWidth(Theme.px(130));
        choisirFiltre(1);
    }

    @Override
    protected List<Emprunt> tout ()
    {
        // Les plus récents en premier
        java.util.ArrayList<Emprunt> liste = new java.util.ArrayList<>(gestion.emprunts());
        liste.sort((a, b) -> b.getDateEmprunt().compareTo(a.getDateEmprunt()));
        return liste;
    }

    @Override
    protected Object valeur (Emprunt e, int colonne)
    {
        switch (colonne)
        {
            case 0: return e.getNomObjet();
            case 1: return e.getNomAdherant();
            case 2: return e.getDateEmprunt();
            case 3: return e.getDatePrevue();
            case 4: return e.getDateRetour();
            default: return Pastille.de(e);
        }
    }

    @Override
    protected String texteCherche (Emprunt e) { return e.getNomObjet() + " " + e.getNomAdherant(); }

    @Override
    protected String nomChoix (Emprunt e) { return e.getNomObjet() + ", emprunté par " + e.getNomAdherant(); }

    @Override
    protected boolean garder (Emprunt e, int filtre)
    {
        switch (filtre)
        {
            case 1: return e.estEnCours();
            case 2: return e.estEnRetard();
            case 3: return !e.estEnCours();
            default: return true;
        }
    }

    @Override
    protected void ouvrir (Emprunt e)
    {
        if (e.getObjet() != null)
        {
            app.ouvrirFiche(e.getObjet());
        }
        else
        {
            app.avertir("Cette fiche a été supprimée.");
        }
    }

    @Override
    protected String resume ()
    {
        int enCours = 0;
        for (Emprunt e : gestion.emprunts())
        {
            enCours += e.estEnCours() ? 1 : 0;
        }
        return enCours + " en cours, dont " + gestion.nombreRetards(null) + " en retard";
    }

    @Override
    protected String[] messageVide ()
    {
        return new String[] { "Aucun emprunt pour le moment", "Cliquez sur « Nouvel emprunt » pour enregistrer le premier." };
    }

    @Override
    protected String nomFichier () { return "emprunts.csv"; }
}
