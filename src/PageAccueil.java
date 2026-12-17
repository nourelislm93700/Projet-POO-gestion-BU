import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Tableau de bord : les chiffres du jour, ce qui doit revenir et l'activité récente. */
public class PageAccueil extends Page
{
    private static final long serialVersionUID = 1L;
    private static final int MOIS = 6;

    private final JPanel corps = Ui.transparent(new BorderLayout());
    private boolean dejaAnime;

    public PageAccueil (FenetrePrincipale app)
    {
        super(app);
        entete("Bibliothèque Paris Nanterre",
            Ui.boutonPrincipal("Nouvel emprunt", Icone.Forme.PLUS, () -> app.nouvelEmprunt(null, null)));
        add(corps, BorderLayout.CENTER);
    }

    @Override
    public void rafraichir ()
    {
        String jour = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH));
        sousTitre(jour.substring(0, 1).toUpperCase() + jour.substring(1));
        corps.removeAll();
        corps.add(gestion.estVide() ? bienvenue() : tableauDeBord(), BorderLayout.CENTER);
        corps.revalidate();
        corps.repaint();
    }

    private Component bienvenue ()
    {
        Ui.Carte carte = new Ui.Carte(new GridBagLayout(), 30);
        GridBagConstraints place = new GridBagConstraints();
        place.gridx = 0;
        place.insets = new Insets(Theme.px(6), 0, Theme.px(6), 0);
        carte.add(Ui.texte("Votre bibliothèque est vide", Font.BOLD, 8, Theme.texte), place);
        carte.add(Ui.texte("Commencez par un livre, ou chargez la démonstration pour découvrir l'application.",
            Font.PLAIN, 1, Theme.discret), place);
        place.insets = new Insets(Theme.px(16), 0, 0, 0);
        carte.add(Ui.rangee(FlowLayout.CENTER, 8,
            Ui.boutonPrincipal("Charger la démonstration", null, app::chargerExemples),
            Ui.bouton("Ajouter un livre", Icone.Forme.PLUS, app::ajouterDocument),
            Ui.bouton("Importer une liste", Icone.Forme.IMPORT, app::importer)), place);
        return carte;
    }

    private Component tableauDeBord ()
    {
        int disponibles = 0;
        int livres = 0;
        for (Document d : gestion.documents())
        {
            if (d instanceof Livre)
            {
                livres++;
                disponibles += ((Livre) d).estDisponible() ? 1 : 0;
            }
        }
        int ordinateurs = 0;
        for (OrdinateurPortable o : gestion.ordinateurs())
        {
            ordinateurs += gestion.estEmpruntable(o) ? 1 : 0;
        }
        List<Emprunt> enCours = new ArrayList<>();
        for (Emprunt e : gestion.emprunts())
        {
            if (e.estEnCours())
            {
                enCours.add(e);
            }
        }
        enCours.sort((a, b) -> a.getDatePrevue().compareTo(b.getDatePrevue()));
        int retards = gestion.nombreRetards(null);

        JPanel chiffres = Ui.transparent(new GridLayout(1, 4, Theme.px(14), 0));
        chiffres.add(new Chiffre(disponibles, "livres libres sur " + livres, Theme.texte,
            () -> app.allerA(FenetrePrincipale.LIVRES, 1)));
        chiffres.add(new Chiffre(ordinateurs, "ordinateurs libres sur " + gestion.ordinateurs().size(), Theme.texte,
            () -> app.allerA(FenetrePrincipale.ORDINATEURS, 1)));
        chiffres.add(new Chiffre(enCours.size(), enCours.size() > 1 ? "emprunts en cours" : "emprunt en cours", Theme.texte,
            () -> app.allerA(FenetrePrincipale.EMPRUNTS, 1)));
        chiffres.add(new Chiffre(retards, retards > 1 ? "retards" : "retard", retards > 0 ? Theme.orange : Theme.texte,
            () -> app.allerA(FenetrePrincipale.EMPRUNTS, 2)));

        JPanel droite = Ui.transparent(new GridLayout(2, 1, 0, Theme.px(14)));
        droite.add(Ui.carteTitre("Emprunts par mois", new Graphique(empruntsParMois(), !dejaAnime)));
        droite.add(Ui.carteTitre("Livres les plus empruntés", new Classement(plusEmpruntes())));
        dejaAnime = true;

        JPanel bas = Ui.transparent(new GridLayout(1, 2, Theme.px(14), 0));
        bas.add(Ui.carteTitre("À rendre en premier", prochainsRetours(enCours)));
        bas.add(droite);

        JPanel tout = Ui.transparent(new BorderLayout(0, Theme.px(14)));
        tout.add(chiffres, BorderLayout.NORTH);
        tout.add(bas, BorderLayout.CENTER);
        return tout;
    }

    private Component prochainsRetours (List<Emprunt> enCours)
    {
        if (enCours.isEmpty())
        {
            return Ui.texte("Rien à rendre : tous les livres et ordinateurs sont là.", Font.PLAIN, 0, Theme.discret);
        }
        JPanel lignes = Ui.transparent(new GridBagLayout());
        GridBagConstraints place = new GridBagConstraints();
        place.gridx = 0;
        place.weightx = 1;
        place.fill = GridBagConstraints.HORIZONTAL;
        for (Emprunt emprunt : enCours.subList(0, Math.min(6, enCours.size())))
        {
            JPanel ligne = Ui.transparent(new BorderLayout(Theme.px(10), 0));
            ligne.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.bord), Ui.marge(8, 0, 8, 0)));
            JPanel textes = Ui.transparent(new BorderLayout(0, Theme.px(1)));
            Component nom = Ui.texte(emprunt.getNomObjet(), Font.BOLD, 0, Theme.texte);
            nom.setMinimumSize(new Dimension(0, 0));
            nom.setPreferredSize(new Dimension(Theme.px(80), nom.getPreferredSize().height));
            textes.add(nom, BorderLayout.NORTH);
            textes.add(Ui.texte(emprunt.getNomAdherant(), Font.PLAIN, 0, Theme.discret), BorderLayout.SOUTH);
            ligne.add(textes, BorderLayout.CENTER);
            JPanel fin = Ui.transparent(new GridBagLayout());
            fin.add(new Etiquette(Pastille.de(emprunt)));
            GridBagConstraints ecart = new GridBagConstraints();
            ecart.insets = new Insets(0, Theme.px(10), 0, 0);
            fin.add(Ui.bouton("Rendre", null, () -> app.rendre(emprunt)), ecart);
            ligne.add(fin, BorderLayout.EAST);
            lignes.add(ligne, place);
        }
        JPanel haut = Ui.transparent(new BorderLayout());
        haut.add(lignes, BorderLayout.NORTH);
        return haut;
    }

    private LinkedHashMap<YearMonth, Integer> empruntsParMois ()
    {
        LinkedHashMap<YearMonth, Integer> parMois = new LinkedHashMap<>();
        for (int i = MOIS - 1; i >= 0; i--)
        {
            parMois.put(YearMonth.now().minusMonths(i), 0);
        }
        for (Emprunt e : gestion.emprunts())
        {
            parMois.computeIfPresent(YearMonth.from(e.getDateEmprunt()), (mois, nombre) -> nombre + 1);
        }
        return parMois;
    }

    private List<Map.Entry<String, Integer>> plusEmpruntes ()
    {
        LinkedHashMap<String, Integer> nombres = new LinkedHashMap<>();
        for (Emprunt e : gestion.emprunts())
        {
            if (e.estUnLivre())
            {
                nombres.merge(e.getNomObjet(), 1, Integer::sum);
            }
        }
        List<Map.Entry<String, Integer>> liste = new ArrayList<>(nombres.entrySet());
        liste.sort((a, b) -> b.getValue() - a.getValue());
        return liste.subList(0, Math.min(4, liste.size()));
    }

    /** Un grand chiffre cliquable, qui mène à la page correspondante. */
    private static class Chiffre extends Ui.Carte
    {
        private static final long serialVersionUID = 1L;
        private boolean survol;

        Chiffre (int valeur, String nom, Color couleur, Runnable action)
        {
            super(new BorderLayout(0, Theme.px(2)), 18);
            add(Ui.texte("" + valeur, Font.BOLD, 20, couleur), BorderLayout.NORTH);
            add(Ui.texte(nom, Font.PLAIN, 0, Theme.discret), BorderLayout.SOUTH);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFocusable(true);
            getAccessibleContext().setAccessibleName(valeur + " " + nom);
            addMouseListener(new MouseAdapter()
            {
                @Override
                public void mouseEntered (MouseEvent e) { survoler(true); }
                @Override
                public void mouseExited (MouseEvent e) { survoler(isFocusOwner()); }
                @Override
                public void mousePressed (MouseEvent e) { action.run(); }
            });
            addFocusListener(new FocusAdapter()
            {
                @Override
                public void focusGained (FocusEvent e) { survoler(true); }
                @Override
                public void focusLost (FocusEvent e) { survoler(false); }
            });
            Ui.raccourci(this, WHEN_FOCUSED, "ENTER", action);
            Ui.raccourci(this, WHEN_FOCUSED, "SPACE", action);
        }

        private void survoler (boolean oui)
        {
            survol = oui;
            repaint();
        }

        @Override
        protected Color couleurBord () { return survol ? Theme.ROUGE : Theme.bord; }
    }

    private static class Etiquette extends JComponent
    {
        private static final long serialVersionUID = 1L;
        private final transient Pastille pastille;

        Etiquette (Pastille pastille)
        {
            this.pastille = pastille;
            setFont(Theme.police(Font.BOLD, -1));
        }

        @Override
        public Dimension getPreferredSize ()
        {
            return new Dimension(pastille.largeur(getFontMetrics(getFont())) + 1, Theme.px(22));
        }

        @Override
        public Dimension getMinimumSize () { return getPreferredSize(); }

        @Override
        protected void paintComponent (Graphics g)
        {
            Graphics2D g2 = Theme.lisser(g);
            g2.setFont(getFont());
            pastille.dessiner(g2, 0, 0, getHeight());
            g2.dispose();
        }
    }

    /** Barres verticales, une par mois. Celle sous la souris est mise en avant. */
    private static class Graphique extends JPanel
    {
        private static final long serialVersionUID = 1L;
        private final List<YearMonth> mois;
        private final List<Integer> valeurs;
        private double avance = 1;
        private int survol = -1;

        Graphique (LinkedHashMap<YearMonth, Integer> donnees, boolean anime)
        {
            setOpaque(false);
            mois = new ArrayList<>(donnees.keySet());
            valeurs = new ArrayList<>(donnees.values());
            getAccessibleContext().setAccessibleName("Emprunts par mois : " + donnees);
            MouseAdapter souris = new MouseAdapter()
            {
                @Override
                public void mouseMoved (MouseEvent e) { survoler(e.getX() * mois.size() / Math.max(1, getWidth())); }
                @Override
                public void mouseExited (MouseEvent e) { survoler(-1); }
            };
            addMouseListener(souris);
            addMouseMotionListener(souris);
            if (anime)
            {
                avance = 0;
                new Timer(16, e -> {
                    avance = Math.min(1, avance + 0.05);
                    repaint();
                    if (avance >= 1)
                    {
                        ((Timer) e.getSource()).stop();
                    }
                }).start();
            }
        }

        private void survoler (int index)
        {
            survol = index;
            repaint();
        }

        @Override
        protected void paintComponent (Graphics g)
        {
            Graphics2D g2 = Theme.lisser(g);
            FontMetrics mesure = g2.getFontMetrics(Theme.police(Font.BOLD, 0));
            int maximum = 1;
            for (int valeur : valeurs)
            {
                maximum = Math.max(maximum, valeur);
            }
            int bas = getHeight() - mesure.getHeight() - Theme.px(6);
            int place = bas - mesure.getHeight() - Theme.px(4);
            double douceur = 1 - Math.pow(1 - avance, 3);
            double pas = getWidth() / (double) mois.size();
            g2.setColor(Theme.bord);
            g2.drawLine(0, bas, getWidth(), bas);
            for (int i = 0; i < mois.size(); i++)
            {
                int hauteur = (int) (Math.max(0, place) * valeurs.get(i) / maximum * douceur);
                int largeur = (int) Math.min(pas * 0.6, Theme.px(54));
                int x = (int) (pas * i + (pas - largeur) / 2);
                g2.setColor(survol < 0 || survol == i ? Theme.ROUGE : Theme.transparent(Theme.ROUGE, 110));
                if (hauteur > 0)
                {
                    java.awt.Shape avant = g2.getClip();
                    g2.clipRect(x, bas - hauteur, largeur, hauteur);
                    g2.fillRoundRect(x, bas - hauteur, largeur, hauteur + Theme.px(8), Theme.px(8), Theme.px(8));
                    g2.setClip(avant);
                }
                g2.setColor(Theme.texte);
                g2.setFont(Theme.police(Font.BOLD, 0));
                centrer(g2, "" + valeurs.get(i), x + largeur / 2, bas - hauteur - Theme.px(5));
                g2.setColor(survol == i ? Theme.texte : Theme.discret);
                g2.setFont(Theme.police(Font.PLAIN, 0));
                centrer(g2, mois.get(i).getMonth().getDisplayName(TextStyle.SHORT, Locale.FRENCH), x + largeur / 2,
                    getHeight() - mesure.getDescent());
            }
            g2.dispose();
        }

        private void centrer (Graphics2D g, String texte, int x, int y)
        {
            g.drawString(texte, x - g.getFontMetrics().stringWidth(texte) / 2, y);
        }
    }

    /** Barres horizontales : le nom, puis le nombre d'emprunts. */
    private static class Classement extends JComponent
    {
        private static final long serialVersionUID = 1L;
        private final transient List<Map.Entry<String, Integer>> donnees;

        Classement (List<Map.Entry<String, Integer>> donnees)
        {
            this.donnees = donnees;
        }

        @Override
        protected void paintComponent (Graphics g)
        {
            Graphics2D g2 = Theme.lisser(g);
            g2.setFont(Theme.police(Font.PLAIN, 0));
            FontMetrics mesure = g2.getFontMetrics();
            if (donnees.isEmpty())
            {
                g2.setColor(Theme.discret);
                g2.drawString("Pas encore d'emprunt.", 0, mesure.getAscent());
            }
            int hauteur = Math.min(Theme.px(36), getHeight() / Math.max(1, donnees.size()));
            for (int i = 0; i < donnees.size(); i++)
            {
                int y = i * hauteur;
                String nombre = "" + donnees.get(i).getValue();
                g2.setColor(Theme.texte);
                g2.drawString(Couverture.raccourcir(donnees.get(i).getKey(), mesure, getWidth() - Theme.px(40)), 0,
                    y + mesure.getAscent());
                g2.drawString(nombre, getWidth() - mesure.stringWidth(nombre), y + mesure.getAscent());
                int barre = y + mesure.getHeight() + Theme.px(2);
                if (barre + Theme.px(5) < y + hauteur)
                {
                    g2.setColor(Theme.bord);
                    g2.fillRoundRect(0, barre, getWidth(), Theme.px(5), Theme.px(5), Theme.px(5));
                    g2.setColor(Theme.ROUGE);
                    g2.fillRoundRect(0, barre, getWidth() * donnees.get(i).getValue() / donnees.get(0).getValue(),
                        Theme.px(5), Theme.px(5), Theme.px(5));
                }
            }
            g2.dispose();
        }
    }
}
