import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Fenêtre de l'application : le menu à gauche, la page choisie à droite.
 * Les pages passent par elle pour tout ce qui concerne plusieurs pages à la fois.
 *
 * @author nourw
 */
public class FenetrePrincipale extends JFrame
{
    private static final long serialVersionUID = 1L;

    public static final int ACCUEIL = 0;
    public static final int LIVRES = 1;
    public static final int ORDINATEURS = 2;
    public static final int ADHERENTS = 3;
    public static final int EMPRUNTS = 4;
    public static final int REGLAGES = 5;

    private static final String FICHIER = "bibliotheque.db";
    private static final String[] NOMS = { "Accueil", "Livres et BD", "Ordinateurs", "Adhérents", "Emprunts", "Réglages" };
    private static final Icone.Forme[] ICONES = { Icone.Forme.ACCUEIL, Icone.Forme.LIVRE, Icone.Forme.ORDINATEUR,
        Icone.Forme.PERSONNES, Icone.Forme.EMPRUNT, Icone.Forme.REGLAGES };

    private final transient Gestion gestion;
    private final CardLayout cartes = new CardLayout();
    private JPanel zone;
    private Page[] pages;
    private BoutonMenu[] menu;
    private int actuelle = ACCUEIL;

    public FenetrePrincipale (Gestion gestion)
    {
        super("Bibliothèque Paris Nanterre");
        this.gestion = gestion;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(icone());
        construire();
        setMinimumSize(new Dimension(Theme.px(1040), Theme.px(680)));
        setSize(Theme.px(1240), Theme.px(780));
        setLocationRelativeTo(null);

        raccourci("ctrl K", () -> new RechercheRapide(this).setVisible(true));
        raccourci("ctrl N", () -> nouvelEmprunt(null, null));
        raccourci("ctrl F", () -> pages[actuelle].allerALaRecherche());
        for (int i = 0; i < NOMS.length; i++)
        {
            int page = i;
            raccourci("ctrl " + (i + 1), () -> afficher(page));
        }
    }

    private void raccourci (String touches, Runnable action)
    {
        Ui.raccourci(getRootPane(), JComponent.WHEN_IN_FOCUSED_WINDOW, touches, action);
    }

    public Gestion getGestion ()
    {
        return gestion;
    }

    /** Crée le menu et les pages ; appelé de nouveau quand le thème change. */
    private void construire ()
    {
        JPanel boutons = Ui.transparent(new GridBagLayout());
        boutons.setBorder(Ui.marge(22, 12, 16, 12));
        GridBagConstraints place = new GridBagConstraints();
        place.gridx = 0;
        place.weightx = 1;
        place.fill = GridBagConstraints.HORIZONTAL;
        place.insets = new java.awt.Insets(0, Theme.px(10), Theme.px(22), 0);
        JPanel marque = Ui.transparent(new BorderLayout());
        marque.add(Ui.texte("Bibliothèque", Font.BOLD, 6, Color.WHITE), BorderLayout.NORTH);
        marque.add(Ui.texte("Paris Nanterre", Font.PLAIN, 0, Theme.MENU_TEXTE), BorderLayout.SOUTH);
        boutons.add(marque, place);
        place.insets = new java.awt.Insets(0, 0, Theme.px(4), 0);

        menu = new BoutonMenu[NOMS.length];
        for (int i = 0; i < NOMS.length; i++)
        {
            int page = i;
            menu[i] = new BoutonMenu(NOMS[i], ICONES[i], () -> afficher(page));
            boutons.add(menu[i], place);
        }
        place.weighty = 1;
        boutons.add(Ui.transparent(null), place);
        place.weighty = 0;
        boutons.add(new BoutonMenu("Rechercher", Icone.Forme.RECHERCHE,
            () -> new RechercheRapide(this).setVisible(true)), place);
        boutons.add(new BoutonMenu(Theme.sombre ? "Mode clair" : "Mode sombre",
            Theme.sombre ? Icone.Forme.SOLEIL : Icone.Forme.LUNE, this::changerTheme), place);

        JPanel cote = new JPanel(new BorderLayout());
        cote.setBackground(Theme.MENU);
        cote.setPreferredSize(new Dimension(Theme.px(212), 0));
        cote.add(boutons, BorderLayout.CENTER);

        pages = new Page[] { new PageAccueil(this), new PageDocuments(this), new PageOrdinateurs(this),
            new PageAdherents(this), new PageEmprunts(this), new PageReglages(this) };
        zone = new JPanel(cartes);
        zone.setFocusable(true);
        for (int i = 0; i < pages.length; i++)
        {
            zone.add(pages[i], NOMS[i]);
        }
        JPanel contenu = new JPanel(new BorderLayout());
        contenu.add(cote, BorderLayout.WEST);
        contenu.add(zone, BorderLayout.CENTER);
        setContentPane(contenu);
        afficher(actuelle);
    }

    public void afficher (int page)
    {
        actuelle = page;
        for (int i = 0; i < menu.length; i++)
        {
            menu[i].choisir(i == page);
        }
        rafraichir();
        cartes.show(zone, NOMS[page]);
        SwingUtilities.invokeLater(zone::requestFocusInWindow); // après le changement de page
    }

    /** Affiche une page avec un de ses filtres. */
    public void allerA (int page, int filtre)
    {
        afficher(page);
        ((PageTableau<?>) pages[page]).choisirFiltre(filtre);
    }

    private void rafraichir ()
    {
        pages[actuelle].rafraichir();
        menu[EMPRUNTS].compter(gestion.nombreRetards(null));
    }

    // ---------------------------------------------------------------- Messages

    public void informer (String message)
    {
        Toast.montrer(getLayeredPane(), message, false, null);
    }

    public void avertir (String message)
    {
        Toast.montrer(getLayeredPane(), message, true, null);
    }

    /** Les données ont changé : met la page à jour et dit ce qui a été fait. */
    public void change (String message)
    {
        rafraichir();
        informer(message);
    }

    /** Fait une opération et affiche la raison si elle est refusée. */
    public void executer (Gestion.Operations operation)
    {
        try
        {
            operation.faire();
        }
        catch (Refus ex)
        {
            rafraichir();
            avertir(ex.getMessage());
        }
    }

    public void retenir (String cle, String valeur)
    {
        executer(() -> gestion.changerParametre(cle, valeur));
    }

    // ---------------------------------------------------------------- Actions communes

    public void nouvelEmprunt (Adherant adherant, Empruntable objet)
    {
        FenetreEmprunt.ouvrir(this, zone, adherant, objet);
    }

    public void ouvrirFiche (Object fiche)
    {
        new Fiche(this, fiche).setVisible(true);
    }

    public void ajouterDocument ()
    {
        LivreButton.ouvrir(this, null);
    }

    public void rendre (Emprunt emprunt)
    {
        executer(() -> {
            gestion.rendre(emprunt, LocalDate.now());
            rafraichir();
            Toast.montrer(getLayeredPane(), emprunt.getNomObjet() + " est rendu.", false, () -> executer(() -> {
                gestion.annulerRetour(emprunt);
                change("Le retour est annulé.");
            }));
        });
    }

    public void prolonger (Emprunt emprunt)
    {
        executer(() -> {
            gestion.prolonger(emprunt, gestion.duree(emprunt.estUnLivre()));
            change("Prolongé : à rendre le " + Ui.date(emprunt.getDatePrevue()) + ".");
        });
    }

    public void supprimer (Object fiche)
    {
        if (confirmer("Supprimer " + fiche + " ?\nSes anciens emprunts restent dans l'historique.", "Supprimer"))
        {
            executer(() -> {
                gestion.supprimer(fiche);
                change(fiche + " est supprimé.");
            });
        }
    }

    private boolean confirmer (String question, String oui)
    {
        Object[] choix = { oui, "Annuler" };
        return JOptionPane.showOptionDialog(this, question, oui, JOptionPane.DEFAULT_OPTION,
            JOptionPane.WARNING_MESSAGE, null, choix, choix[1]) == 0;
    }

    public void chargerExemples ()
    {
        executer(() -> {
            Exemples.charger(gestion);
            change("Démonstration chargée. Pour la vider : Réglages.");
        });
    }

    public void importer ()
    {
        File fichier = choisirFichier("", false);
        if (fichier == null)
        {
            return;
        }
        executer(() -> {
            try
            {
                int[] bilan = gestion.importer(Csv.lire(fichier));
                change(Ui.pluriel(bilan[0], "document") + (bilan[0] > 1 ? " ajoutés" : " ajouté")
                    + (bilan[1] > 0 ? ", " + bilan[1] + " déjà présent" + (bilan[1] > 1 ? "s" : "") : "")
                    + (bilan[2] > 0 ? ", " + bilan[2] + " sans titre ou sans auteur" : "") + ".");
            }
            catch (IOException ex)
            {
                throw new Refus("Le fichier n'a pas pu être lu : " + ex.getMessage());
            }
        });
    }

    public void sauvegarder ()
    {
        File fichier = choisirFichier("copie-bibliotheque.db", true);
        if (fichier != null)
        {
            executer(() -> {
                gestion.sauvegarder(fichier);
                informer("La copie est enregistrée dans " + fichier.getName() + ".");
            });
        }
    }

    public void vider ()
    {
        if (!confirmer("Effacer toutes les fiches et tous les emprunts ?", "Tout effacer"))
        {
            return;
        }
        executer(() -> {
            String copie = "bibliotheque-" + new SimpleDateFormat("yyyy-MM-dd-HHmmss").format(new Date()) + ".db";
            if (gestion.estEnregistree())
            {
                gestion.sauvegarder(new File(copie));
            }
            gestion.vider();
            change("La bibliothèque est vide." + (gestion.estEnregistree() ? " Copie gardée : " + copie : ""));
        });
    }

    /** Demande où enregistrer (ou quel fichier ouvrir) ; null si l'utilisateur annule. */
    public File choisirFichier (String nom, boolean enregistrer)
    {
        JFileChooser choix = new JFileChooser();
        if (!enregistrer)
        {
            choix.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers CSV", "csv"));
            return choix.showOpenDialog(this) == JFileChooser.APPROVE_OPTION ? choix.getSelectedFile() : null;
        }
        choix.setSelectedFile(new File(choix.getCurrentDirectory(), nom));
        if (choix.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
        {
            return null;
        }
        File fichier = choix.getSelectedFile();
        return !fichier.exists() || confirmer(fichier.getName() + " existe déjà. Le remplacer ?", "Remplacer")
            ? fichier : null;
    }

    public void changerTheme ()
    {
        Theme.appliquer(!Theme.sombre);
        SwingUtilities.updateComponentTreeUI(getRootPane());
        construire(); // les couleurs choisies par les pages passent après celles du thème
        revalidate();
        retenir("sombre", Theme.sombre ? "oui" : "non");
    }

    // ---------------------------------------------------------------- Menu

    private static class BoutonMenu extends JButton
    {
        private static final long serialVersionUID = 1L;
        private final transient Icone icone;
        private final transient Icone iconeActive;
        private boolean actif;
        private int compteur;

        BoutonMenu (String nom, Icone.Forme forme, Runnable action)
        {
            super(nom);
            icone = new Icone(forme, 18, Theme.MENU_TEXTE);
            iconeActive = new Icone(forme, 18, Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setRequestFocusEnabled(false); // le cadre blanc ne sert qu'à la navigation au clavier
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> action.run());
        }

        void choisir (boolean oui)
        {
            actif = oui;
            repaint();
        }

        void compter (int nombre)
        {
            compteur = nombre;
            setToolTipText(nombre > 0 ? Ui.pluriel(nombre, "retard") : null);
            repaint();
        }

        @Override
        public Dimension getPreferredSize ()
        {
            return new Dimension(Theme.px(180), Theme.px(40));
        }

        @Override
        protected void paintComponent (Graphics g)
        {
            Graphics2D g2 = Theme.lisser(g);
            boolean eclaire = actif || getModel().isRollover() || isFocusOwner();
            if (eclaire)
            {
                g2.setColor(actif ? Theme.ROUGE : Theme.MENU_ACTIF);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.px(12), Theme.px(12));
            }
            if (isFocusOwner())
            {
                g2.setColor(Color.WHITE);
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, Theme.px(11), Theme.px(11));
            }
            (eclaire ? iconeActive : icone).paintIcon(this, g2, Theme.px(12), (getHeight() - icone.getIconHeight()) / 2);
            g2.setFont(Theme.police(actif ? Font.BOLD : Font.PLAIN, 1));
            g2.setColor(eclaire ? Color.WHITE : Theme.MENU_TEXTE);
            FontMetrics m = g2.getFontMetrics();
            int y = (getHeight() - m.getHeight()) / 2 + m.getAscent();
            g2.drawString(getText(), Theme.px(42), y);
            if (compteur > 0)
            {
                g2.setFont(Theme.police(Font.BOLD, -1));
                m = g2.getFontMetrics();
                int h = Theme.px(20);
                int l = Math.max(h, m.stringWidth("" + compteur) + Theme.px(10));
                int x = getWidth() - l - Theme.px(10);
                g2.setColor(new Color(0xFFAB61));
                g2.fillRoundRect(x, (getHeight() - h) / 2, l, h, h, h);
                g2.setColor(Theme.MENU);
                g2.drawString("" + compteur, x + (l - m.stringWidth("" + compteur)) / 2,
                    (getHeight() - m.getHeight()) / 2 + m.getAscent());
            }
            g2.dispose();
        }
    }

    private static java.awt.Image icone ()
    {
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(64, 64, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = Theme.lisser(image.getGraphics());
        g.setColor(Theme.ROUGE);
        g.fillRoundRect(2, 2, 60, 60, 18, 18);
        g.setColor(Color.WHITE);
        g.setStroke(new java.awt.BasicStroke(5f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
        g.drawPolyline(new int[] { 32, 25, 13, 13, 25, 32, 39, 51, 51, 39, 32, 32 },
            new int[] { 21, 17, 17, 46, 46, 50, 46, 46, 17, 17, 21, 49 }, 12);
        g.dispose();
        return image;
    }

    public static void main (String[] args)
    {
        Locale.setDefault(Locale.FRANCE);
        SwingUtilities.invokeLater(() -> {
            Gestion gestion = new Gestion();
            String probleme = null;
            boolean premiereFois = !new File(FICHIER).exists();
            try
            {
                gestion.ouvrir(FICHIER);
            }
            catch (SQLException | IllegalArgumentException | java.time.DateTimeException ex)
            {
                probleme = ex.getMessage();
            }
            Theme.appliquer(gestion.parametre("sombre", "non").equals("oui"));
            FenetrePrincipale fenetre = new FenetrePrincipale(gestion);
            fenetre.setVisible(true);
            fenetre.zone.requestFocusInWindow();
            if (probleme == null && premiereFois)
            {
                fenetre.chargerExemples();
            }
            if (probleme != null)
            {
                // L'application reste utilisable, mais rien ne sera gardé après la fermeture
                JOptionPane.showMessageDialog(fenetre, "La base de données n'a pas pu être ouverte : rien ne sera "
                    + "enregistré.\n" + probleme, "Base de données", JOptionPane.WARNING_MESSAGE);
            }
        });
    }
}
