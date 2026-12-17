import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;

/** Nouvel emprunt : qui, quoi et jusqu'à quand. */
public class FenetreEmprunt
{
    /** Une liste avec sa recherche. */
    private static class Choix<T> extends JPanel
    {
        private static final long serialVersionUID = 1L;
        final DefaultListModel<T> modele = new DefaultListModel<>();
        final JList<T> liste = new JList<>(modele);

        Choix (String titre, List<T> tout, Function<T, String> nom, Runnable changement)
        {
            super(new BorderLayout(0, Theme.px(8)));
            JTextField[] recherche = new JTextField[1];
            Runnable filtrer = () -> {
                T avant = liste.getSelectedValue();
                modele.clear();
                for (T element : tout)
                {
                    if (Ui.correspond(nom.apply(element), recherche[0] == null ? "" : recherche[0].getText()))
                    {
                        modele.addElement(element);
                    }
                }
                liste.setSelectedValue(avant, true);
                if (modele.size() == 1) // un seul résultat : c'est forcément lui
                {
                    liste.setSelectedIndex(0);
                }
            };
            recherche[0] = Ui.champRecherche("Rechercher…", filtrer);
            Ui.raccourci(recherche[0], WHEN_FOCUSED, "DOWN", () -> {
                liste.requestFocusInWindow();
                if (liste.isSelectionEmpty())
                {
                    liste.setSelectedIndex(0);
                }
            });
            liste.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            liste.setFixedCellHeight(Theme.px(32));
            liste.setCellRenderer(new DefaultListCellRenderer()
            {
                private static final long serialVersionUID = 1L;
                @Override
                @SuppressWarnings("unchecked")
                public Component getListCellRendererComponent (JList<?> l, Object v, int i, boolean s, boolean f)
                {
                    putClientProperty("html.disable", Boolean.TRUE);
                    super.getListCellRendererComponent(l, nom.apply((T) v), i, s, false);
                    setBorder(Ui.marge(0, 10, 0, 10));
                    return this;
                }
            });
            liste.addListSelectionListener(e -> changement.run());
            filtrer.run();
            JPanel haut = new JPanel(new BorderLayout(0, Theme.px(6)));
            haut.add(Ui.texte(titre, Font.BOLD, 0, Theme.discret), BorderLayout.NORTH);
            haut.add(recherche[0], BorderLayout.SOUTH);
            add(haut, BorderLayout.NORTH);
            JScrollPane zone = Ui.defilement(liste);
            zone.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            zone.setBorder(BorderFactory.createLineBorder(Theme.bord));
            zone.setPreferredSize(new Dimension(Theme.px(310), Theme.px(250)));
            add(zone, BorderLayout.CENTER);
        }
    }

    /** adherant et objet peuvent être choisis d'avance, ou null. */
    public static void ouvrir (FenetrePrincipale app, Component parent, Adherant adherant, Empruntable objet)
    {
        Gestion gestion = app.getGestion();
        List<Empruntable> disponibles = gestion.disponibles();
        if (gestion.adherants().isEmpty())
        {
            app.avertir("Ajoutez d'abord un adhérent.");
            return;
        }
        if (disponibles.isEmpty())
        {
            app.avertir("Aucun livre ni ordinateur n'est disponible pour le moment.");
            return;
        }

        List<Adherant> adherants = new java.util.ArrayList<>(gestion.adherants());
        adherants.sort(java.util.Comparator.comparing(a -> Ui.simplifier(a.toString())));

        JSpinner jours = new JSpinner(new SpinnerNumberModel(gestion.duree(true), 1, 365, 1));
        JLabel retour = Ui.texte(" ", Font.BOLD, 0, Theme.texte);
        JLabel situation = Ui.texte(" ", Font.PLAIN, 0, Theme.discret);
        Formulaire[] fenetre = new Formulaire[1];
        Object[] choix = new Object[2];
        Runnable[] maj = { () -> { } };

        Choix<Adherant> qui = new Choix<>("Adhérent", adherants, Adherant::toString, () -> maj[0].run());
        Choix<Empruntable> quoi = new Choix<>("Livre ou ordinateur", disponibles,
            o -> (o instanceof Livre ? "" : "Ordinateur : ") + o, () -> maj[0].run());

        maj[0] = () -> {
            Adherant a = qui.liste.getSelectedValue();
            Empruntable o = quoi.liste.getSelectedValue();
            if (o != null && o != choix[1])
            {
                jours.setValue(gestion.duree(o instanceof Livre));
            }
            choix[0] = a;
            choix[1] = o;
            retour.setText("à rendre le " + Ui.date(LocalDate.now().plusDays((Integer) jours.getValue())));
            String limite = a == null || o == null ? "" : gestion.limiteAtteinte(a, o);
            int retards = a == null ? 0 : gestion.nombreRetards(a);
            situation.setForeground(limite.isEmpty() && retards == 0 ? Theme.discret : Theme.orange);
            situation.setText(!limite.isEmpty() ? limite
                : a == null ? "Choisissez un adhérent et ce qu'il emprunte."
                : a + " : " + a.livres.size() + " / " + Adherant.MAX_LIVRES + " livres, "
                    + a.ordinateurs.size() + " / " + Adherant.MAX_ORDINATEURS + " ordinateur"
                    + (retards > 0 ? ", " + Ui.pluriel(retards, "retard") : ""));
            if (fenetre[0] != null)
            {
                fenetre[0].boutonValider().setEnabled(a != null && o != null && limite.isEmpty());
            }
        };

        fenetre[0] = new Formulaire(parent, "Nouvel emprunt", "Valider l'emprunt", () -> {
            Adherant a = (Adherant) choix[0];
            Empruntable o = (Empruntable) choix[1];
            gestion.emprunter(a, o, LocalDate.now(), LocalDate.now().plusDays((Integer) jours.getValue()));
            app.change(a + " emprunte " + o + ".");
        });
        JPanel listes = new JPanel(new GridLayout(1, 2, Theme.px(16), 0));
        listes.add(qui);
        listes.add(quoi);
        fenetre[0].ajouterPanneau(listes);
        fenetre[0].ajouter("Durée en jours", Ui.rangee(FlowLayout.LEADING, 10, jours, retour));
        fenetre[0].ajouterPanneau(situation);
        jours.addChangeListener(e -> maj[0].run());
        qui.liste.setSelectedValue(adherant, true);
        quoi.liste.setSelectedValue(objet, true);
        maj[0].run();
        fenetre[0].ouvrir();
    }
}
