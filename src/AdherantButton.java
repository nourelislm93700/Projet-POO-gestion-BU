import javax.swing.JTextField;
import javax.swing.JToggleButton;

/** Bouton « Ajouter » des adhérents : ouvre la fiche à remplir, vide (null) ou déjà remplie pour la modifier. */
public class AdherantButton
{
    public static void ouvrir (FenetrePrincipale app, Adherant adherant)
    {
        Gestion gestion = app.getGestion();
        boolean nouveau = adherant == null;
        JTextField[] champs = new JTextField[2];
        JToggleButton[][] statut = new JToggleButton[1][];
        Formulaire formulaire = new Formulaire(app.getContentPane(), nouveau ? "Ajouter un adhérent" : "Modifier",
            nouveau ? "Ajouter" : "Enregistrer", () -> {
                String nom = Formulaire.obligatoire(champs[0], "Nom");
                String prenom = Formulaire.obligatoire(champs[1], "Prénom");
                Statut choisi = Formulaire.choisi(statut[0]) == 0 ? Statut.ETUDIANT : Statut.ENSEIGNANT;
                if (nouveau)
                {
                    gestion.ajouter(new Adherant(nom, prenom, choisi));
                }
                else
                {
                    gestion.modifier(adherant, nom, prenom, choisi);
                }
                app.change("La fiche de " + prenom + " " + nom + (nouveau ? " est créée." : " est modifiée."));
            });
        champs[0] = formulaire.ajouterTexte("Nom", nouveau ? "" : adherant.getnom(), "");
        champs[1] = formulaire.ajouterTexte("Prénom", nouveau ? "" : adherant.getprenom(), "");
        statut[0] = formulaire.ajouterChoix("Statut", !nouveau && adherant.gestatut() == Statut.ENSEIGNANT ? 1 : 0,
            "Etudiant", "Enseignant");
        formulaire.ouvrir();
    }
}
