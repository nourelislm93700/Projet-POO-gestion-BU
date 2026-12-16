import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Une page de l'application, affichée à droite du menu. */
public abstract class Page extends JPanel
{
    private static final long serialVersionUID = 1L;

    protected final transient Gestion gestion;
    protected final FenetrePrincipale app;
    private final JLabel sousTitre = Ui.texte(" ", Font.PLAIN, 1, Theme.discret);

    protected Page (FenetrePrincipale app)
    {
        super(new BorderLayout(0, Theme.px(18)));
        this.app = app;
        this.gestion = app.getGestion();
        setBackground(Theme.fond);
        setBorder(Ui.marge(26, 30, 26, 30));
    }

    protected void entete (String titre, Component... boutons)
    {
        JPanel textes = Ui.transparent(new BorderLayout(0, Theme.px(2)));
        textes.add(Ui.texte(titre, Font.BOLD, 12, Theme.texte), BorderLayout.NORTH);
        textes.add(sousTitre, BorderLayout.SOUTH);
        JPanel haut = Ui.transparent(new BorderLayout());
        haut.add(textes, BorderLayout.CENTER);
        haut.add(Ui.rangee(java.awt.FlowLayout.TRAILING, 8, boutons), BorderLayout.EAST);
        add(haut, BorderLayout.NORTH);
    }

    protected void sousTitre (String texte)
    {
        sousTitre.setText(texte);
    }

    /** Relit les données et met l'affichage à jour. */
    public abstract void rafraichir ();

    /** Ctrl+F : met le curseur dans la recherche de la page, s'il y en a une. */
    public void allerALaRecherche () { }

    /** Montre seulement ce qui correspond au texte. */
    public void rechercher (String texte) { }
}
