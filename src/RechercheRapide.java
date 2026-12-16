import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Ctrl+K : cherche partout (livres, BD, ordinateurs, adhérents) et ouvre la fiche. */
public class RechercheRapide extends JDialog
{
    private static final long serialVersionUID = 1L;
    private static final int MAXIMUM = 50;

    private final FenetrePrincipale app;
    private final DefaultListModel<Object> modele = new DefaultListModel<>();
    private final JList<Object> liste = new JList<>(modele);
    private final JTextField champ;
    private final JLabel aide = Ui.texte(" ", Font.PLAIN, -1, Theme.discret);

    public RechercheRapide (FenetrePrincipale app)
    {
        super(app, "Recherche rapide", ModalityType.MODELESS);
        this.app = app;
        setUndecorated(true);
        champ = Ui.champRecherche("Un titre, un auteur, un nom, une marque…", this::chercher);
        champ.setFont(Theme.police(Font.PLAIN, 4));
        liste.setFixedCellHeight(Theme.px(36));
        liste.setCellRenderer(new DefaultListCellRenderer()
        {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getListCellRendererComponent (JList<?> l, Object v, int i, boolean s, boolean f)
            {
                putClientProperty("html.disable", Boolean.TRUE);
                super.getListCellRendererComponent(l, v.toString(), i, s, false);
                setIcon(new Icone(v instanceof Document ? Icone.Forme.LIVRE
                    : v instanceof Adherant ? Icone.Forme.PERSONNES : Icone.Forme.ORDINATEUR, 16, Theme.discret));
                setIconTextGap(Theme.px(12));
                setBorder(Ui.marge(0, 12, 0, 12));
                return this;
            }
        });
        liste.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked (MouseEvent e) { ouvrirChoix(); }
        });
        Ui.raccourci(champ, JComponent.WHEN_FOCUSED, "DOWN", () -> deplacer(1));
        Ui.raccourci(champ, JComponent.WHEN_FOCUSED, "UP", () -> deplacer(-1));
        Ui.raccourci(champ, JComponent.WHEN_FOCUSED, "ENTER", this::ouvrirChoix);
        Ui.raccourci(liste, JComponent.WHEN_FOCUSED, "ENTER", this::ouvrirChoix);
        Ui.raccourci(getRootPane(), JComponent.WHEN_IN_FOCUSED_WINDOW, "ESCAPE", this::dispose);

        JPanel contenu = new JPanel(new BorderLayout(0, Theme.px(10)));
        contenu.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.discret),
            Ui.marge(14, 14, 10, 14)));
        contenu.add(champ, BorderLayout.NORTH);
        contenu.add(Ui.defilement(liste), BorderLayout.CENTER);
        contenu.add(aide, BorderLayout.SOUTH);
        setContentPane(contenu);
        setSize(new Dimension(Theme.px(600), Theme.px(420)));
        setLocationRelativeTo(app);
        addWindowFocusListener(new WindowAdapter()
        {
            @Override
            public void windowLostFocus (WindowEvent e) { dispose(); }
        });
        chercher();
    }

    private void chercher ()
    {
        Gestion gestion = app.getGestion();
        List<Object> tout = new ArrayList<>();
        tout.addAll(gestion.adherants());
        tout.addAll(gestion.documents());
        tout.addAll(gestion.ordinateurs());
        modele.clear();
        int trouves = 0;
        for (Object fiche : tout)
        {
            if (Ui.correspond(fiche.toString(), champ == null ? "" : champ.getText()))
            {
                trouves++;
                if (modele.size() < MAXIMUM)
                {
                    modele.addElement(fiche);
                }
            }
        }
        liste.setSelectedIndex(0);
        aide.setText(trouves == 0 ? "Aucun résultat"
            : (trouves > MAXIMUM ? MAXIMUM + " premiers résultats sur " + trouves : Ui.pluriel(trouves, "résultat"))
                + "     ↑ ↓ choisir     Entrée ouvrir     Échap fermer");
    }

    private void deplacer (int pas)
    {
        int index = Math.max(0, Math.min(modele.size() - 1, liste.getSelectedIndex() + pas));
        liste.setSelectedIndex(index);
        liste.ensureIndexIsVisible(index);
    }

    private void ouvrirChoix ()
    {
        Object fiche = liste.getSelectedValue();
        if (fiche != null)
        {
            dispose();
            app.ouvrirFiche(fiche);
        }
    }
}
