import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.table.AbstractTableModel;

/**
 * Page avec recherche, filtres, tableau triable et actions sur la ligne choisie.
 * Chaque sous-classe dit seulement ce qu'elle affiche et ce que l'on peut y faire.
 */
public abstract class PageTableau<T> extends Page
{
    private static final long serialVersionUID = 1L;

    /** Une action possible sur la fiche choisie : bouton en bas de page et menu du clic droit. */
    private class Action
    {
        final String nom;
        final Icone.Forme icone;
        final Predicate<T> possible;
        final Consumer<T> faire;
        final JButton bouton;

        Action (String nom, Icone.Forme icone, Predicate<T> possible, Consumer<T> faire)
        {
            this.nom = nom;
            this.icone = icone;
            this.possible = possible;
            this.faire = faire;
            this.bouton = Ui.bouton(nom, icone, () -> lancer(this));
            // Le bouton peut se désactiver après le clic : la sélection reste dans le tableau
            this.bouton.setRequestFocusEnabled(false);
        }
    }

    private final transient List<Action> actions = new ArrayList<>();
    private final transient List<JToggleButton> filtres = new ArrayList<>();
    protected transient List<T> visibles = new ArrayList<>();
    private final JTextField recherche = Ui.champRecherche("Rechercher…", this::filtrer);
    private final String[] colonnes;
    private final String[] nomsFiltres;
    private final Modele modele = new Modele();
    protected final JTable table;
    private final CardLayout vues = new CardLayout();
    protected final JPanel centre = Ui.transparent(vues);
    private final JLabel choix = Ui.texte(" ", Font.PLAIN, 0, Theme.discret);
    private final JLabel titreVide = Ui.texte("", Font.BOLD, 4, Theme.texte);
    private final JLabel texteVide = Ui.texte("", Font.PLAIN, 0, Theme.discret);
    protected final JPanel outils = Ui.rangee(FlowLayout.TRAILING, 6);

    protected PageTableau (FenetrePrincipale app, String[] nomsFiltres, String... colonnes)
    {
        super(app);
        this.colonnes = colonnes;
        this.nomsFiltres = nomsFiltres;
        this.table = new JTable(modele);
    }

    protected abstract List<T> tout ();
    protected abstract Object valeur (T fiche, int colonne);
    protected abstract boolean garder (T fiche, int filtre);
    protected abstract void ouvrir (T fiche);
    protected abstract String resume ();
    protected abstract String[] messageVide ();

    /** Texte fouillé par la recherche : toutes les colonnes par défaut. */
    protected String texteCherche (T fiche)
    {
        StringBuilder texte = new StringBuilder();
        for (int i = 0; i < colonnes.length; i++)
        {
            texte.append(valeur(fiche, i)).append(' ');
        }
        return texte.toString();
    }

    protected void action (String nom, Icone.Forme icone, Predicate<T> possible, Consumer<T> faire)
    {
        actions.add(new Action(nom, icone, possible, faire));
    }

    /** À appeler à la fin du constructeur de la sous-classe, une fois les actions déclarées. */
    protected void construire ()
    {
        Ui.habiller(table);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> majActions());
        ecouterSouris(table);

        JPanel barre = Ui.transparent(new BorderLayout(Theme.px(12), 0));
        recherche.setColumns(22);
        JPanel gauche = Ui.rangee(FlowLayout.LEADING, 6, recherche);
        ButtonGroup groupe = new ButtonGroup();
        for (String nom : nomsFiltres)
        {
            JToggleButton bouton = Ui.option(nom, filtres.isEmpty());
            bouton.addActionListener(e -> filtrer());
            groupe.add(bouton);
            filtres.add(bouton);
            gauche.add(bouton);
        }
        outils.add(Ui.bouton("Exporter", Icone.Forme.EXPORT, this::exporter));
        barre.add(gauche, BorderLayout.CENTER);
        barre.add(outils, BorderLayout.EAST);

        JPanel vide = Ui.transparent(new GridBagLayout());
        GridBagConstraints place = new GridBagConstraints();
        place.gridx = 0;
        place.insets = new java.awt.Insets(Theme.px(4), 0, Theme.px(4), 0);
        vide.add(titreVide, place);
        vide.add(texteVide, place);
        centre.add(Ui.defilement(table), "table");
        centre.add(vide, "vide");

        JPanel bas = Ui.transparent(new BorderLayout());
        bas.add(choix, BorderLayout.CENTER);
        JPanel boutons = Ui.rangee(FlowLayout.TRAILING, 6);
        for (Action action : actions)
        {
            boutons.add(action.bouton);
        }
        bas.add(boutons, BorderLayout.EAST);

        Ui.Carte carte = new Ui.Carte(new BorderLayout(0, Theme.px(12)), 16);
        carte.add(barre, BorderLayout.NORTH);
        carte.add(centre, BorderLayout.CENTER);
        carte.add(bas, BorderLayout.SOUTH);
        add(carte, BorderLayout.CENTER);
    }

    /** Double-clic ou Entrée pour ouvrir, clic droit pour le menu. */
    protected void ecouterSouris (JComponent vue)
    {
        vue.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked (MouseEvent e)
            {
                if (e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1 && sous(e.getPoint()) && choisie() != null)
                {
                    ouvrir(choisie());
                }
            }
            @Override
            public void mousePressed (MouseEvent e) { menu(e); }
            @Override
            public void mouseReleased (MouseEvent e) { menu(e); }

            private void menu (MouseEvent e)
            {
                if (e.isPopupTrigger() && sous(e.getPoint()))
                {
                    choisirSous(e.getPoint());
                    menuActions().show(vue, e.getX(), e.getY());
                }
            }
        });
        Ui.raccourci(vue, WHEN_FOCUSED, "ENTER", () -> {
            if (choisie() != null)
            {
                ouvrir(choisie());
            }
        });
        Ui.raccourci(vue, WHEN_FOCUSED, "DELETE", () -> {
            for (Action action : actions)
            {
                if (action.icone == Icone.Forme.CORBEILLE)
                {
                    lancer(action);
                }
            }
        });
    }

    /** Vrai s'il y a une fiche à cet endroit de la vue. */
    protected boolean sous (Point p)
    {
        return table.rowAtPoint(p) >= 0;
    }

    protected void choisirSous (Point p)
    {
        int ligne = table.rowAtPoint(p);
        table.setRowSelectionInterval(ligne, ligne);
    }

    /** La fiche choisie, ou null. */
    protected T choisie ()
    {
        int ligne = table.getSelectedRow();
        return ligne < 0 ? null : visibles.get(table.convertRowIndexToModel(ligne));
    }

    protected void choisir (T fiche)
    {
        int index = visibles.indexOf(fiche);
        if (index < 0)
        {
            table.clearSelection();
            return;
        }
        int ligne = table.convertRowIndexToView(index);
        table.setRowSelectionInterval(ligne, ligne);
        table.scrollRectToVisible(table.getCellRect(ligne, 0, true));
    }

    private JPopupMenu menuActions ()
    {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem fiche = new JMenuItem("Ouvrir la fiche", new Icone(Icone.Forme.FICHE));
        fiche.addActionListener(e -> ouvrir(choisie()));
        menu.add(fiche);
        for (Action action : actions)
        {
            JMenuItem element = new JMenuItem(action.nom, new Icone(action.icone));
            element.setEnabled(action.possible.test(choisie()));
            element.addActionListener(e -> lancer(action));
            menu.add(element);
        }
        return menu;
    }

    private void lancer (Action action)
    {
        T fiche = choisie();
        if (fiche != null && action.possible.test(fiche))
        {
            action.faire.accept(fiche);
        }
    }

    protected void majActions ()
    {
        T fiche = choisie();
        for (Action action : actions)
        {
            action.bouton.setEnabled(fiche != null && action.possible.test(fiche));
        }
        choix.setText(fiche == null ? "Sélectionnez une fiche, ou double-cliquez pour l'ouvrir."
            : nomChoix(fiche));
    }

    protected String nomChoix (T fiche)
    {
        return fiche.toString();
    }

    @Override
    public void rafraichir ()
    {
        sousTitre(resume());
        filtrer();
    }

    private void filtrer ()
    {
        T avant = choisie();
        int filtre = 0;
        for (int i = 0; i < filtres.size(); i++)
        {
            if (filtres.get(i).isSelected())
            {
                filtre = i;
            }
        }
        ArrayList<T> gardees = new ArrayList<>();
        for (T fiche : tout())
        {
            if (garder(fiche, filtre) && Ui.correspond(texteCherche(fiche), recherche.getText()))
            {
                gardees.add(fiche);
            }
        }
        visibles = gardees;
        modele.fireTableDataChanged();
        visiblesChangees();
        choisir(avant);
        majActions();

        if (gardees.isEmpty())
        {
            boolean rien = tout().isEmpty();
            String[] message = messageVide();
            titreVide.setText(rien ? message[0] : "Aucun résultat");
            texteVide.setText(rien ? message[1] : "Essayez un autre mot ou un autre filtre.");
        }
        vues.show(centre, gardees.isEmpty() ? "vide" : vueActive());
    }

    protected String vueActive ()
    {
        return "table";
    }

    protected void montrerVue ()
    {
        vues.show(centre, visibles.isEmpty() ? "vide" : vueActive());
    }

    protected void visiblesChangees () { }

    public void choisirFiltre (int filtre)
    {
        filtres.get(filtre).setSelected(true);
        filtrer();
    }

    @Override
    public void allerALaRecherche ()
    {
        recherche.requestFocusInWindow();
        recherche.selectAll();
    }

    @Override
    public void rechercher (String texte)
    {
        filtres.get(0).setSelected(true);
        recherche.setText(texte);
    }

    protected String nomFichier ()
    {
        return "export.csv";
    }

    /** Écrit dans un fichier CSV les lignes affichées, dans l'ordre affiché. */
    private void exporter ()
    {
        if (visibles.isEmpty())
        {
            app.avertir("Il n'y a rien à exporter.");
            return;
        }
        File fichier = app.choisirFichier(nomFichier(), true);
        if (fichier == null)
        {
            return;
        }
        ArrayList<String[]> lignes = new ArrayList<>();
        lignes.add(colonnes);
        for (int ligne = 0; ligne < table.getRowCount(); ligne++)
        {
            String[] valeurs = new String[colonnes.length];
            for (int i = 0; i < valeurs.length; i++)
            {
                Object valeur = table.getValueAt(ligne, i);
                valeurs[i] = valeur == null ? "" : valeur.toString();
            }
            lignes.add(valeurs);
        }
        try
        {
            Csv.ecrire(fichier, lignes);
            app.informer(Ui.pluriel(lignes.size() - 1, "ligne") + " dans " + fichier.getName());
        }
        catch (IOException ex)
        {
            app.avertir("L'export a échoué : " + ex.getMessage());
        }
    }

    private class Modele extends AbstractTableModel
    {
        private static final long serialVersionUID = 1L;

        @Override
        public int getRowCount () { return visibles.size(); }
        @Override
        public int getColumnCount () { return colonnes.length; }
        @Override
        public String getColumnName (int colonne) { return colonnes[colonne]; }
        @Override
        public Object getValueAt (int ligne, int colonne) { return valeur(visibles.get(ligne), colonne); }

        // Sert au tri : les dates et les nombres ne doivent pas être triés comme du texte
        @Override
        public Class<?> getColumnClass (int colonne)
        {
            for (T fiche : visibles)
            {
                Object valeur = valeur(fiche, colonne);
                if (valeur != null)
                {
                    return valeur.getClass();
                }
            }
            return Object.class;
        }
    }
}
