import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.event.ActionEvent;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;

/** Petits éléments d'interface partagés par toutes les pages. */
public class Ui
{
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.FRENCH);

    public static String date (LocalDate date)
    {
        return date == null ? "" : date.format(DATE);
    }

    public static String pluriel (int nombre, String mot)
    {
        return nombre + " " + mot + (nombre > 1 ? "s" : "");
    }

    /** Sans accents ni majuscules, pour que "etranger" trouve "L'Étranger". */
    public static String simplifier (String texte)
    {
        return Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.FRENCH);
    }

    /** Vrai si tous les mots cherchés sont dans le texte, dans n'importe quel ordre. */
    public static boolean correspond (String texte, String recherche)
    {
        String simple = simplifier(texte);
        for (String mot : simplifier(recherche).trim().split("\\s+"))
        {
            if (!simple.contains(mot))
            {
                return false;
            }
        }
        return true;
    }

    public static JLabel texte (String contenu, int style, int ecart, Color couleur)
    {
        JLabel label = new JLabel(contenu);
        // Un titre de livre qui commence par <html> doit rester du texte
        label.putClientProperty("html.disable", Boolean.TRUE);
        label.setFont(Theme.police(style, ecart));
        label.setForeground(couleur);
        return label;
    }

    public static JButton bouton (String texte, Icone.Forme icone, Runnable action)
    {
        JButton bouton = new JButton(texte);
        if (icone != null)
        {
            bouton.setIcon(new Icone(icone));
            bouton.setIconTextGap(Theme.px(7));
        }
        bouton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bouton.putClientProperty(FlatClientProperties.STYLE, "margin: 6,12,6,12");
        bouton.addActionListener(e -> action.run());
        return bouton;
    }

    public static JButton boutonPrincipal (String texte, Icone.Forme icone, Runnable action)
    {
        JButton bouton = bouton(texte, icone, action);
        bouton.putClientProperty(FlatClientProperties.STYLE, "margin: 6,14,6,14; background: #D3143F; "
            + "foreground: #FFFFFF; hoverBackground: #B81036; pressedBackground: #9C0C2C; "
            + "borderColor: #D3143F; hoverBorderColor: #B81036; focusedBorderColor: #7A0822; "
            + "focusedBackground: #C2113A; font: bold");
        return bouton;
    }

    /** Bouton de filtre ou de choix : sombre quand il est choisi. */
    public static JToggleButton option (String texte, boolean choisie)
    {
        JToggleButton bouton = new JToggleButton(texte, choisie);
        bouton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bouton.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_ROUND_RECT);
        bouton.putClientProperty(FlatClientProperties.STYLE, "margin: 5,12,5,12; selectedBackground: "
            + (Theme.sombre ? "#E9EBF3; selectedForeground: #1B1E2B" : "#1B1E2B; selectedForeground: #FFFFFF"));
        return bouton;
    }

    public static JTextField champ (String indication)
    {
        JTextField champ = new JTextField();
        champ.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, indication);
        champ.putClientProperty(FlatClientProperties.STYLE, "margin: 6,8,6,8");
        return champ;
    }

    public static JTextField champRecherche (String indication, Runnable changement)
    {
        JTextField champ = champ(indication);
        champ.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON,
            new Icone(Icone.Forme.RECHERCHE, 15, Theme.discret));
        champ.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        surChangement(champ, changement);
        return champ;
    }

    public static void surChangement (JTextField champ, Runnable action)
    {
        champ.getDocument().addDocumentListener(new DocumentListener()
        {
            public void insertUpdate (DocumentEvent e) { action.run(); }
            public void removeUpdate (DocumentEvent e) { action.run(); }
            public void changedUpdate (DocumentEvent e) { action.run(); }
        });
    }

    public static void raccourci (JComponent zone, int condition, String touches, Runnable action)
    {
        zone.getInputMap(condition).put(KeyStroke.getKeyStroke(touches), touches);
        zone.getActionMap().put(touches, new AbstractAction()
        {
            private static final long serialVersionUID = 1L;
            public void actionPerformed (ActionEvent e) { action.run(); }
        });
    }

    public static JPanel rangee (int alignement, int espace, Component... elements)
    {
        JPanel panneau = new JPanel(new FlowLayout(alignement, Theme.px(espace), 0));
        panneau.setOpaque(false);
        for (Component element : elements)
        {
            panneau.add(element);
        }
        return panneau;
    }

    public static JPanel transparent (LayoutManager disposition)
    {
        JPanel panneau = new JPanel(disposition);
        panneau.setOpaque(false);
        return panneau;
    }

    public static javax.swing.border.Border marge (int haut, int gauche, int bas, int droite)
    {
        return BorderFactory.createEmptyBorder(Theme.px(haut), Theme.px(gauche), Theme.px(bas), Theme.px(droite));
    }

    public static JScrollPane defilement (Component contenu)
    {
        JScrollPane zone = new JScrollPane(contenu);
        zone.setBorder(BorderFactory.createEmptyBorder());
        zone.getViewport().setBackground(Theme.carte);
        zone.setBackground(Theme.carte);
        zone.getVerticalScrollBar().setUnitIncrement(Theme.px(18));
        return zone;
    }

    /** Panneau blanc (ou gris foncé) aux coins arrondis. */
    public static class Carte extends JPanel
    {
        private static final long serialVersionUID = 1L;

        public Carte (LayoutManager disposition, int marge)
        {
            super(disposition);
            setOpaque(false);
            setBorder(Ui.marge(marge, marge, marge, marge));
        }

        protected Color couleurBord ()
        {
            return Theme.bord;
        }

        @Override
        protected void paintComponent (Graphics g)
        {
            Graphics2D g2 = Theme.lisser(g);
            int arrondi = Theme.px(16);
            g2.setColor(Theme.carte);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arrondi, arrondi);
            g2.setColor(couleurBord());
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arrondi, arrondi);
            g2.dispose();
        }
    }

    public static Carte carteTitre (String titre, Component contenu)
    {
        Carte carte = new Carte(new BorderLayout(0, Theme.px(12)), 18);
        carte.add(texte(titre, Font.BOLD, 2, Theme.texte), BorderLayout.NORTH);
        carte.add(contenu, BorderLayout.CENTER);
        return carte;
    }

    /** Affiche les dates en français et les états en pastilles. */
    public static class Cellule extends DefaultTableCellRenderer
    {
        private static final long serialVersionUID = 1L;
        private Pastille pastille;

        public Cellule ()
        {
            putClientProperty("html.disable", Boolean.TRUE);
        }

        @Override
        public Component getTableCellRendererComponent (JTable table, Object valeur, boolean choisie, boolean focus,
            int ligne, int colonne)
        {
            super.getTableCellRendererComponent(table, valeur, choisie, false, ligne, colonne);
            pastille = valeur instanceof Pastille ? (Pastille) valeur : null;
            setText(pastille != null || valeur == null ? ""
                : valeur instanceof LocalDate ? date((LocalDate) valeur) : valeur.toString());
            setToolTipText(pastille != null ? pastille.texte : getText());
            setHorizontalAlignment(LEADING);
            setBorder(Ui.marge(0, 12, 0, 12));
            setFont(table.getFont());
            return this;
        }

        @Override
        protected void paintComponent (Graphics g)
        {
            super.paintComponent(g);
            if (pastille != null)
            {
                Graphics2D g2 = Theme.lisser(g);
                g2.setFont(Theme.police(Font.BOLD, -1));
                int hauteur = Theme.px(22);
                pastille.dessiner(g2, Theme.px(10), (getHeight() - hauteur) / 2, hauteur);
                g2.dispose();
            }
        }
    }

    public static void habiller (JTable table)
    {
        table.setRowHeight(Theme.px(40));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(Theme.bord);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new Cellule());
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, Theme.px(36)));
        table.getTableHeader().setFont(Theme.police(Font.BOLD, -1));
        ((JLabel) table.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(JLabel.LEADING);
        table.getTableHeader().putClientProperty(FlatClientProperties.STYLE,
            "cellMargins: 2,12,2,12; separatorColor: " + String.format("#%06x", Theme.carte.getRGB() & 0xFFFFFF));
    }
}
