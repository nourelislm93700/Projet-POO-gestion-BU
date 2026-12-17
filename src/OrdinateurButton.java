import javax.swing.JTextField;
import javax.swing.JToggleButton;

/** Bouton « Ajouter » des ordinateurs : ouvre la fiche à remplir, vide (null) ou déjà remplie pour la modifier. */
public class OrdinateurButton
{
    public static void ouvrir (FenetrePrincipale app, OrdinateurPortable ordinateur)
    {
        Gestion gestion = app.getGestion();
        boolean nouveau = ordinateur == null;
        JTextField[] marque = new JTextField[1];
        JToggleButton[][] choix = new JToggleButton[2][];
        Formulaire formulaire = new Formulaire(app.getContentPane(), nouveau ? "Ajouter un ordinateur" : "Modifier",
            nouveau ? "Ajouter" : "Enregistrer", () -> {
                String nom = Formulaire.obligatoire(marque[0], "Marque");
                Os system = Formulaire.choisi(choix[0]) == 0 ? Os.WINDOWS : Os.LINUX;
                boolean enPanne = Formulaire.choisi(choix[1]) == 1;
                if (nouveau)
                {
                    gestion.ajouter(new OrdinateurPortable(enPanne, nom, system, true));
                }
                else
                {
                    gestion.modifier(ordinateur, nom, system, enPanne);
                }
                app.change(nom + (nouveau ? " est ajouté." : " est modifié."));
            });
        marque[0] = formulaire.ajouterTexte("Marque", nouveau ? "" : ordinateur.getMarque(), "Lenovo ThinkPad");
        choix[0] = formulaire.ajouterChoix("Système", !nouveau && ordinateur.getSystem() == Os.LINUX ? 1 : 0, "Windows", "Linux");
        choix[1] = formulaire.ajouterChoix("Etat", !nouveau && ordinateur.getEtat() ? 1 : 0, "Normal", "En panne");
        formulaire.ouvrir();
    }
}
