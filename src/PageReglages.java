import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

public class PageReglages extends Page
{
    private static final long serialVersionUID = 1L;

    private int nombreLignes = 0;
    private final JPanel lignes = Ui.transparent(new GridBagLayout());

    public PageReglages (FenetrePrincipale app)
    {
        super(app);
        entete("Réglages");
        sousTitre("Apparence, durées d'emprunt et données");
        JPanel haut = new Ui.Carte(new BorderLayout(), 22);
        haut.add(lignes, BorderLayout.NORTH);
        add(haut, BorderLayout.CENTER);

        JCheckBox sombre = new JCheckBox("Activé", Theme.sombre);
        sombre.setOpaque(false);
        sombre.addActionListener(e -> app.changerTheme());
        ligne("Mode sombre", "Plus reposant le soir. Vous pouvez aussi utiliser le bouton en bas du menu.", sombre);
        ligne("Durée d'emprunt d'un livre", "En jours. Utilisée pour les prochains emprunts.", duree(true));
        ligne("Durée d'emprunt d'un ordinateur", "En jours. Utilisée pour les prochains emprunts.", duree(false));
        ligne("Importer des livres", "Fichier CSV avec les colonnes Titre, Auteur, Editeur et Genre. Les livres déjà présents sont ignorés.",
            Ui.bouton("Importer", Icone.Forme.IMPORT, app::importer));
        ligne("Sauvegarder", "Copie toute la bibliothèque dans un fichier de votre choix.",
            Ui.bouton("Faire une copie", Icone.Forme.EXPORT, app::sauvegarder));
        ligne("Tout effacer", "Supprime les fiches et l'historique. Une copie est gardée à côté de l'application.",
            Ui.bouton("Vider la bibliothèque", Icone.Forme.CORBEILLE, app::vider));
        ligne("Raccourcis", "Ctrl+K : recherche partout    Ctrl+N : nouvel emprunt    Ctrl+F : recherche dans la page    Ctrl+1 à 6 : changer de page",
            null);
    }

    private JSpinner duree (boolean livre)
    {
        JSpinner jours = new JSpinner(new SpinnerNumberModel(gestion.duree(livre), 1, 365, 1));
        jours.addChangeListener(e -> app.retenir(livre ? "duree_livre" : "duree_ordinateur", "" + jours.getValue()));
        return jours;
    }

    private void ligne (String nom, String aide, Component reglage)
    {
        JPanel textes = Ui.transparent(new BorderLayout(0, Theme.px(2)));
        textes.add(Ui.texte(nom, Font.BOLD, 1, Theme.texte), BorderLayout.NORTH);
        textes.add(Ui.texte(aide, Font.PLAIN, 0, Theme.discret), BorderLayout.SOUTH);
        GridBagConstraints place = new GridBagConstraints();
        place.gridy = nombreLignes++;
        place.gridx = 0;
        place.weightx = 1;
        place.fill = GridBagConstraints.HORIZONTAL;
        place.insets = new Insets(Theme.px(10), 0, Theme.px(10), Theme.px(20));
        if (reglage == null)
        {
            place.gridwidth = 2;
            lignes.add(textes, place);
            return;
        }
        lignes.add(textes, place);
        place.gridx = 1;
        place.weightx = 0;
        place.fill = GridBagConstraints.NONE;
        place.anchor = GridBagConstraints.EAST;
        place.insets = new Insets(Theme.px(10), 0, Theme.px(10), 0);
        lignes.add(reglage, place);
    }

    @Override
    public void rafraichir () { }
}
