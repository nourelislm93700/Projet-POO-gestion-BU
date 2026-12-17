import javax.swing.JTextField;
import javax.swing.JToggleButton;

/** Bouton « Ajouter » des livres et des BD : ouvre la fiche à remplir, vide (null) ou déjà remplie pour la modifier. */
public class LivreButton
{
    public static void ouvrir (FenetrePrincipale app, Document document)
    {
        Gestion gestion = app.getGestion();
        boolean nouveau = document == null;
        boolean bande = document instanceof BandeDessinee;
        JToggleButton[][] type = new JToggleButton[1][];
        JTextField[] champs = new JTextField[4];
        Formulaire formulaire = new Formulaire(app.getContentPane(), nouveau ? "Ajouter un document" : "Modifier",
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
}
