import java.util.List;
import javax.swing.JTextField;
import javax.swing.JToggleButton;

public class PageOrdinateurs extends PageTableau<OrdinateurPortable>
{
    private static final long serialVersionUID = 1L;

    public PageOrdinateurs (FenetrePrincipale app)
    {
        super(app, new String[] { "Tous", "Disponibles", "Empruntés", "En panne" },
            "Marque", "Système", "Emprunté par", "Etat");
        entete("Ordinateurs", Ui.boutonPrincipal("Ajouter", Icone.Forme.PLUS, () -> editer(null)));
        action("Emprunter", Icone.Forme.EMPRUNT, o -> gestion.estEmpruntable(o), o -> app.nouvelEmprunt(null, o));
        action("Rendre", Icone.Forme.RETOUR, o -> gestion.empruntEnCours(o) != null,
            o -> app.rendre(gestion.empruntEnCours(o)));
        action("Panne / réparé", Icone.Forme.OUTIL, o -> true, this::changerPanne);
        action("Modifier", Icone.Forme.CRAYON, o -> true, this::editer);
        action("Supprimer", Icone.Forme.CORBEILLE, o -> gestion.empruntEnCours(o) == null, o -> app.supprimer(o));
        construire();
    }

    private void changerPanne (OrdinateurPortable o)
    {
        app.executer(() -> {
            gestion.modifier(o, o.getMarque(), o.getSystem(), !o.getEtat());
            app.change(o + (o.getEtat() ? " est signalé en panne." : " est réparé."));
        });
    }

    @Override
    protected List<OrdinateurPortable> tout () { return gestion.ordinateurs(); }

    @Override
    protected Object valeur (OrdinateurPortable o, int colonne)
    {
        Emprunt emprunt = gestion.empruntEnCours(o);
        switch (colonne)
        {
            case 0: return o.getMarque();
            case 1: return o.getSystem() == Os.WINDOWS ? "Windows" : "Linux";
            case 2: return emprunt == null ? "" : emprunt.getNomAdherant();
            default:
                return o.getEtat() ? new Pastille("En panne", Pastille.Genre.GRIS)
                    : emprunt != null ? Pastille.de(emprunt) : new Pastille("Disponible", Pastille.Genre.VERT);
        }
    }

    @Override
    protected boolean garder (OrdinateurPortable o, int filtre)
    {
        switch (filtre)
        {
            case 1: return gestion.estEmpruntable(o);
            case 2: return !o.estDisponible();
            case 3: return o.getEtat();
            default: return true;
        }
    }

    @Override
    protected void ouvrir (OrdinateurPortable o) { app.ouvrirFiche(o); }

    @Override
    protected String resume ()
    {
        int disponibles = 0;
        for (OrdinateurPortable o : tout())
        {
            disponibles += gestion.estEmpruntable(o) ? 1 : 0;
        }
        return Ui.pluriel(tout().size(), "ordinateur") + ", dont " + Ui.pluriel(disponibles, "disponible");
    }

    @Override
    protected String[] messageVide ()
    {
        return new String[] { "Aucun ordinateur pour le moment", "Cliquez sur « Ajouter » pour enregistrer le premier." };
    }

    @Override
    protected String nomFichier () { return "ordinateurs.csv"; }

    private void editer (OrdinateurPortable ordinateur)
    {
        boolean nouveau = ordinateur == null;
        JTextField[] marque = new JTextField[1];
        JToggleButton[][] choix = new JToggleButton[2][];
        Formulaire formulaire = new Formulaire(this, nouveau ? "Ajouter un ordinateur" : "Modifier",
            nouveau ? "Ajouter" : "Enregistrer", () -> {
                String nom = Formulaire.obligatoire(marque[0], "Marque");
                Os system = Formulaire.choisi(choix[0]) == 0 ? Os.WINDOWS : Os.LINUX;
                boolean enPanne = Formulaire.choisi(choix[1]) == 1;
                if (nouveau)
                {
                    gestion.ajouter(new OrdinateurPortable(enPanne, nom, system, true));
                }
                else
                {
                    gestion.modifier(ordinateur, nom, system, enPanne);
                }
                app.change(nom + (nouveau ? " est ajouté." : " est modifié."));
            });
        marque[0] = formulaire.ajouterTexte("Marque", nouveau ? "" : ordinateur.getMarque(), "Lenovo ThinkPad");
        choix[0] = formulaire.ajouterChoix("Système", !nouveau && ordinateur.getSystem() == Os.LINUX ? 1 : 0, "Windows", "Linux");
        choix[1] = formulaire.ajouterChoix("Etat", !nouveau && ordinateur.getEtat() ? 1 : 0, "Normal", "En panne");
        formulaire.ouvrir();
    }
}
