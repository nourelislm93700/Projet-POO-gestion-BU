import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ListCellRenderer;

/** Livres et bandes dessinées, en couvertures ou en tableau. */
public class PageDocuments extends PageTableau<Document>
{
    private static final long serialVersionUID = 1L;

    private static final int LARGEUR = 164;
    private static final int HAUTEUR = 280;

    private final DefaultListModel<Document> modeleGrille = new DefaultListModel<>();
    private final JList<Document> grille = new JList<>(modeleGrille);
    private boolean enGrille;
    private int survol = -1;

    public PageDocuments (FenetrePrincipale app)
    {
        super(app, new String[] { "Tous", "Disponibles", "Empruntés", "BD" },
            "Titre", "Auteur", "Editeur", "Genre", "Etat");
        entete("Livres et BD", Ui.boutonPrincipal("Ajouter", Icone.Forme.PLUS, () -> editer(null)));
        action("Emprunter", Icone.Forme.EMPRUNT,
            d -> d instanceof Empruntable && gestion.estEmpruntable((Empruntable) d),
            d -> app.nouvelEmprunt(null, (Empruntable) d));
        action("Rendre", Icone.Forme.RETOUR, d -> gestion.empruntEnCours(d) != null,
            d -> app.rendre(gestion.empruntEnCours(d)));
        action("Modifier", Icone.Forme.CRAYON, d -> true, this::editer);
        action("Supprimer", Icone.Forme.CORBEILLE, d -> gestion.empruntEnCours(d) == null, d -> app.supprimer(d));

        enGrille = gestion.parametre("grille", "oui").equals("oui");
        ButtonGroup groupe = new ButtonGroup();
        ajouterVue(groupe, Icone.Forme.GRILLE, "Voir les couvertures", true);
        ajouterVue(groupe, Icone.Forme.LISTE, "Voir en tableau", false);
        construire();
        construireGrille();
    }

    private void ajouterVue (ButtonGroup groupe, Icone.Forme icone, String aide, boolean versGrille)
    {
        JToggleButton bouton = new JToggleButton(new Icone(icone), enGrille == versGrille);
        bouton.setToolTipText(aide);
        bouton.getAccessibleContext().setAccessibleName(aide);
        bouton.putClientProperty("FlatLaf.style", "margin: 6,8,6,8");
        bouton.addActionListener(e -> {
            Document avant = choisie();
            enGrille = versGrille;
            app.retenir("grille", versGrille ? "oui" : "non");
            choisir(avant);
            montrerVue();
            majActions();
        });
        groupe.add(bouton);
        outils.add(bouton);
    }

    private void construireGrille ()
    {
        grille.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        grille.setVisibleRowCount(-1);
        grille.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        grille.setFixedCellWidth(Theme.px(LARGEUR));
        grille.setFixedCellHeight(Theme.px(HAUTEUR));
        grille.setBackground(Theme.carte);
        grille.setCellRenderer(new Vignette());
        grille.addListSelectionListener(e -> majActions());
        ecouterSouris(grille);
        MouseAdapter souris = new MouseAdapter()
        {
            @Override
            public void mouseMoved (MouseEvent e) { survoler(sous(e.getPoint()) ? grille.locationToIndex(e.getPoint()) : -1); }
            @Override
            public void mouseExited (MouseEvent e) { survoler(-1); }
        };
        grille.addMouseListener(souris);
        grille.addMouseMotionListener(souris);
        JScrollPane zone = Ui.defilement(grille);
        zone.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        // Les vignettes s'écartent pour remplir toute la largeur
        zone.getViewport().addComponentListener(new java.awt.event.ComponentAdapter()
        {
            @Override
            public void componentResized (java.awt.event.ComponentEvent e)
            {
                int largeur = zone.getViewport().getWidth();
                grille.setFixedCellWidth(largeur / Math.max(1, largeur / Theme.px(LARGEUR)));
            }
        });
        centre.add(zone, "grille");
    }

    private void survoler (int index)
    {
        if (index != survol)
        {
            survol = index;
            grille.repaint();
        }
    }

    @Override
    protected boolean sous (Point p)
    {
        if (!enGrille)
        {
            return super.sous(p);
        }
        int index = grille.locationToIndex(p);
        return index >= 0 && grille.getCellBounds(index, index).contains(p);
    }

    @Override
    protected void choisirSous (Point p)
    {
        if (enGrille)
        {
            grille.setSelectedIndex(grille.locationToIndex(p));
        }
        else
        {
            super.choisirSous(p);
        }
    }

    @Override
    protected Document choisie ()
    {
        return enGrille ? grille.getSelectedValue() : super.choisie();
    }

    @Override
    protected void choisir (Document document)
    {
        if (!enGrille)
        {
            super.choisir(document);
            return;
        }
        grille.clearSelection();
        if (document != null)
        {
            grille.setSelectedValue(document, true);
        }
    }

    @Override
    protected String vueActive () { return enGrille ? "grille" : "table"; }

    @Override
    protected void visiblesChangees ()
    {
        survol = -1;
        modeleGrille.clear();
        for (Document document : visibles)
        {
            modeleGrille.addElement(document);
        }
    }

    @Override
    protected List<Document> tout () { return gestion.documents(); }

    @Override
    protected Object valeur (Document d, int colonne)
    {
        switch (colonne)
        {
            case 0: return d.getTitre();
            case 1: return d.getAuteur();
            case 2: return d instanceof Livre ? ((Livre) d).getEditeur() : Gestion.DESSIN + ((BandeDessinee) d).getDessinateur();
            case 3: return d.getGenre();
            default: return etat(d);
        }
    }

    private Pastille etat (Document d)
    {
        if (d instanceof BandeDessinee)
        {
            return new Pastille("Sur place", Pastille.Genre.GRIS);
        }
        if (((Livre) d).estDisponible())
        {
            return new Pastille("Disponible", Pastille.Genre.VERT);
        }
        Emprunt emprunt = gestion.empruntEnCours(d);
        return emprunt != null && emprunt.estEnRetard() ? new Pastille("En retard", Pastille.Genre.ORANGE)
            : new Pastille("Emprunté", Pastille.Genre.BLEU);
    }

    @Override
    protected boolean garder (Document d, int filtre)
    {
        switch (filtre)
        {
            case 1: return d instanceof Livre && ((Livre) d).estDisponible();
            case 2: return d instanceof Livre && !((Livre) d).estDisponible();
            case 3: return d instanceof BandeDessinee;
            default: return true;
        }
    }

    @Override
    protected void ouvrir (Document d) { app.ouvrirFiche(d); }

    @Override
    protected String resume ()
    {
        int livres = 0;
        for (Document d : tout())
        {
            livres += d instanceof Livre ? 1 : 0;
        }
        return Ui.pluriel(livres, "livre") + " et " + (tout().size() - livres) + " BD";
    }

    @Override
    protected String[] messageVide ()
    {
        return new String[] { "Aucun livre pour le moment", "Cliquez sur « Ajouter », ou importez une liste depuis les réglages." };
    }

    @Override
    protected String nomFichier () { return "livres.csv"; }

    /** Ajoute un document (null) ou modifie celui donné. */
    public void editer (Document document)
    {
        boolean nouveau = document == null;
        boolean bande = document instanceof BandeDessinee;
        JToggleButton[][] type = new JToggleButton[1][];
        JTextField[] champs = new JTextField[4];
        Formulaire formulaire = new Formulaire(this, nouveau ? "Ajouter un document" : "Modifier",
            nouveau ? "Ajouter" : "Enregistrer", () -> {
                String titre = Formulaire.obligatoire(champs[0], "Titre");
                String auteur = Formulaire.obligatoire(champs[1], "Auteur");
                String precision = Formulaire.obligatoire(champs[2], "Editeur ou dessinateur");
                String genre = champs[3].getText().trim();
                if (nouveau)
                {
                    Document ajoute = Formulaire.choisi(type[0]) == 0
                        ? new Livre(titre, auteur, precision, true) : new BandeDessinee(titre, auteur, precision);
                    ajoute.setGenre(genre);
                    gestion.ajouter(ajoute);
                    app.change("« " + titre + " » est ajouté.");
                }
                else
                {
                    gestion.modifier(document, titre, auteur, precision, genre);
                    app.change("« " + titre + " » est modifié.");
                }
            });
        if (nouveau)
        {
            type[0] = formulaire.ajouterChoix("Type", 0, "Livre", "Bande dessinée");
        }
        champs[0] = formulaire.ajouterTexte("Titre", nouveau ? "" : document.getTitre(), "Le Petit Prince");
        champs[1] = formulaire.ajouterTexte("Auteur", nouveau ? "" : document.getAuteur(), "Antoine de Saint-Exupéry");
        champs[2] = formulaire.ajouterTexte(nouveau ? "Editeur (livre) ou dessinateur (BD)" : bande ? "Dessinateur" : "Editeur",
            nouveau ? "" : bande ? ((BandeDessinee) document).getDessinateur() : ((Livre) document).getEditeur(), "");
        champs[3] = formulaire.ajouterTexte("Genre (facultatif)", nouveau ? "" : document.getGenre(), "Roman, Policier…");
        formulaire.ouvrir();
    }

    /** Couverture, titre, auteur et état d'un document dans la grille. */
    private class Vignette extends JPanel implements ListCellRenderer<Document>
    {
        private static final long serialVersionUID = 1L;
        private transient Document document;
        private boolean choisie;
        private boolean survolee;

        Vignette ()
        {
            setOpaque(false);
        }

        @Override
        public Component getListCellRendererComponent (JList<? extends Document> liste, Document d, int index,
            boolean selection, boolean focus)
        {
            document = d;
            choisie = selection;
            survolee = index == survol;
            getAccessibleContext().setAccessibleName(d + ", " + etat(d));
            return this;
        }

        @Override
        public Dimension getPreferredSize ()
        {
            return new Dimension(Theme.px(LARGEUR), Theme.px(HAUTEUR));
        }

        @Override
        protected void paintComponent (Graphics g)
        {
            Graphics2D g2 = Theme.lisser(g);
            int m = Theme.px(5);
            int l = getWidth() - 2 * m;
            if (choisie || survolee)
            {
                g2.setColor(choisie ? javax.swing.UIManager.getColor("List.selectionBackground") : Theme.fond);
                g2.fillRoundRect(m, m, l, getHeight() - 2 * m, Theme.px(14), Theme.px(14));
            }
            if (choisie)
            {
                g2.setColor(Theme.ROUGE);
                g2.drawRoundRect(m, m, l - 1, getHeight() - 2 * m - 1, Theme.px(14), Theme.px(14));
            }
            int largeur = Theme.px(124);
            int x = (getWidth() - largeur) / 2;
            int y = Theme.px(survolee ? 11 : 14);
            g2.setColor(new java.awt.Color(0, 0, 0, survolee ? 60 : 30));
            g2.fillRoundRect(x + Theme.px(2), y + Theme.px(4), largeur, Theme.px(172), Theme.px(8), Theme.px(8));
            Couverture.dessiner(g2, document, x, y, largeur, Theme.px(172));

            int dispo = largeur + Theme.px(8);
            y = Theme.px(207);
            g2.setFont(Theme.police(Font.BOLD, 0));
            FontMetrics mesure = g2.getFontMetrics();
            g2.setColor(Theme.texte);
            g2.drawString(Couverture.raccourcir(document.getTitre(), mesure, dispo), x, y);
            g2.setFont(Theme.police(Font.PLAIN, -1));
            mesure = g2.getFontMetrics();
            g2.setColor(Theme.discret);
            g2.drawString(Couverture.raccourcir(document.getAuteur(), mesure, dispo), x, y + Theme.px(17));
            g2.setFont(Theme.police(Font.BOLD, -1));
            etat(document).dessiner(g2, x, y + Theme.px(28), Theme.px(21));
            g2.dispose();
        }
    }
}
