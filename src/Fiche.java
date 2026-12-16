import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Fiche d'un adhérent, d'un document ou d'un ordinateur, avec tous ses emprunts. */
public class Fiche extends JDialog
{
    private static final long serialVersionUID = 1L;

    private final transient Object sujet;

    public Fiche (FenetrePrincipale app, Object sujet)
    {
        super(app, sujet.toString(), ModalityType.APPLICATION_MODAL);
        this.sujet = sujet;
        Gestion gestion = app.getGestion();
        List<Emprunt> emprunts = gestion.historique(sujet);

        JPanel infos = new JPanel();
        infos.setLayout(new BoxLayout(infos, BoxLayout.Y_AXIS));
        String titre = sujet instanceof Document ? ((Document) sujet).getTitre()
            : sujet instanceof OrdinateurPortable ? ((OrdinateurPortable) sujet).getMarque() : sujet.toString();
        infos.add(Ui.texte(titre, Font.BOLD, 8, Theme.texte));
        infos.add(Box.createVerticalStrut(Theme.px(6)));
        for (String ligne : details(gestion))
        {
            infos.add(Ui.texte(ligne, Font.PLAIN, 1, Theme.discret));
            infos.add(Box.createVerticalStrut(Theme.px(3)));
        }

        JPanel haut = new JPanel(new BorderLayout(Theme.px(20), 0));
        haut.add(new Portrait(), BorderLayout.WEST);
        haut.add(infos, BorderLayout.CENTER);

        boolean adherant = sujet instanceof Adherant;
        DefaultTableModel modele = new DefaultTableModel(new String[] { adherant ? "Emprunt" : "Adhérent",
            "Emprunté le", "Rendu le", "Etat" }, 0)
        {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable (int ligne, int colonne) { return false; }
        };
        for (Emprunt e : emprunts)
        {
            modele.addRow(new Object[] { adherant ? e.getNomObjet() : e.getNomAdherant(), e.getDateEmprunt(),
                e.getDateRetour(), Pastille.de(e) });
        }
        JTable table = new JTable(modele);
        Ui.habiller(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(Theme.px(200));
        table.getColumnModel().getColumn(1).setMinWidth(Theme.px(125));
        table.getColumnModel().getColumn(2).setMinWidth(Theme.px(125));
        table.getColumnModel().getColumn(3).setMinWidth(Theme.px(150));

        JPanel milieu = new JPanel(new BorderLayout(0, Theme.px(8)));
        milieu.add(Ui.texte(emprunts.isEmpty() ? "Aucun emprunt enregistré" : "Emprunts (" + emprunts.size() + ")",
            Font.BOLD, 1, Theme.texte), BorderLayout.NORTH);
        if (!emprunts.isEmpty())
        {
            JScrollPane zone = Ui.defilement(table);
            zone.setPreferredSize(new Dimension(Theme.px(680), Theme.px(Math.min(260, 40 + 41 * emprunts.size()))));
            milieu.add(zone, BorderLayout.CENTER);
        }

        JPanel boutons = Ui.rangee(FlowLayout.TRAILING, 8, Ui.bouton("Fermer", null, this::dispose));
        Component action = action(app, gestion);
        if (action != null)
        {
            boutons.add(action);
        }

        JPanel contenu = new JPanel(new BorderLayout(0, Theme.px(18)));
        contenu.setBorder(Ui.marge(24, 24, 20, 24));
        contenu.add(haut, BorderLayout.NORTH);
        contenu.add(milieu, BorderLayout.CENTER);
        contenu.add(boutons, BorderLayout.SOUTH);
        setContentPane(contenu);
        Ui.raccourci(getRootPane(), JComponent.WHEN_IN_FOCUSED_WINDOW, "ESCAPE", this::dispose);
        pack();
        setSize(Math.min(Math.max(getWidth(), Theme.px(560)), Theme.px(860)), getHeight());
        setLocationRelativeTo(app);
    }

    private Component action (FenetrePrincipale app, Gestion gestion)
    {
        Emprunt enCours = gestion.empruntEnCours(sujet);
        if (enCours != null)
        {
            return Ui.boutonPrincipal("Rendre", Icone.Forme.RETOUR, () -> {
                dispose();
                app.rendre(enCours);
            });
        }
        boolean adherant = sujet instanceof Adherant;
        if (adherant || sujet instanceof Empruntable && gestion.estEmpruntable((Empruntable) sujet))
        {
            return Ui.boutonPrincipal("Nouvel emprunt", Icone.Forme.EMPRUNT, () -> {
                dispose();
                app.nouvelEmprunt(adherant ? (Adherant) sujet : null, adherant ? null : (Empruntable) sujet);
            });
        }
        return null;
    }

    private String[] details (Gestion gestion)
    {
        if (sujet instanceof Adherant)
        {
            Adherant a = (Adherant) sujet;
            int retards = gestion.nombreRetards(a);
            return new String[] { a.gestatut() == Statut.ETUDIANT ? "Etudiant" : "Enseignant",
                a.livres.size() + " / " + Adherant.MAX_LIVRES + " livres, " + a.ordinateurs.size() + " / "
                    + Adherant.MAX_ORDINATEURS + " ordinateur",
                retards == 0 ? "Aucun retard" : Ui.pluriel(retards, "retard") };
        }
        Emprunt enCours = gestion.empruntEnCours(sujet);
        String etat = enCours == null ? "Disponible"
            : "Emprunté par " + enCours.getNomAdherant() + ", à rendre le " + Ui.date(enCours.getDatePrevue());
        if (sujet instanceof OrdinateurPortable)
        {
            OrdinateurPortable o = (OrdinateurPortable) sujet;
            return new String[] { o.getSystem() == Os.WINDOWS ? "Windows" : "Linux", o.getEtat() ? "En panne" : etat };
        }
        Document d = (Document) sujet;
        String genre = d.getGenre().isEmpty() ? "Genre non précisé" : d.getGenre();
        if (d instanceof Livre)
        {
            return new String[] { d.getAuteur(), ((Livre) d).getEditeur(), genre, etat };
        }
        return new String[] { d.getAuteur(), "Dessin : " + ((BandeDessinee) d).getDessinateur(), genre,
            "À consulter sur place" };
    }

    /** Couverture du livre, initiales de l'adhérent ou dessin d'ordinateur. */
    private class Portrait extends JComponent
    {
        private static final long serialVersionUID = 1L;

        Portrait ()
        {
            boolean livre = sujet instanceof Document;
            setPreferredSize(new Dimension(Theme.px(livre ? 101 : 84), Theme.px(livre ? 140 : 84)));
        }

        @Override
        protected void paintComponent (Graphics g)
        {
            Graphics2D g2 = Theme.lisser(g);
            if (sujet instanceof Document)
            {
                Couverture.dessiner(g2, (Document) sujet, 0, 0, Theme.px(100), Theme.px(139));
                g2.dispose();
                return;
            }
            int cote = Theme.px(80);
            g2.setColor(sujet instanceof Adherant ? Theme.ROUGE : Theme.MENU_ACTIF);
            g2.fillRoundRect(0, 0, cote, cote, Theme.px(22), Theme.px(22));
            g2.setColor(Color.WHITE);
            if (sujet instanceof Adherant)
            {
                Adherant a = (Adherant) sujet;
                String initiales = (a.getprenom().trim() + " ").substring(0, 1) + (a.getnom().trim() + " ").substring(0, 1);
                g2.setFont(Theme.police(Font.BOLD, 16));
                FontMetrics m = g2.getFontMetrics();
                g2.drawString(initiales.toUpperCase(), (cote - m.stringWidth(initiales.toUpperCase())) / 2,
                    (cote - m.getHeight()) / 2 + m.getAscent());
            }
            else
            {
                new Icone(Icone.Forme.ORDINATEUR, 44, Color.WHITE).paintIcon(this, g2, Theme.px(18), Theme.px(18));
            }
            g2.dispose();
        }
    }
}
