import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests lancés par GitHub Actions, sans bibliothèque supplémentaire.
 * Le programme se termine avec le code 1 si un test échoue.
 */
public class TestsAutomatiques
{
    private interface Test
    {
        void faire () throws Exception;
    }

    private static final LocalDate JOUR = LocalDate.now();
    private static int reussis = 0;
    private static int echecs = 0;

    public static void main (String[] args)
    {
        tester("un livre emprunté n'est plus disponible, puis le redevient", TestsAutomatiques::empruntEtRetour);
        tester("5 livres au maximum par adhérent", TestsAutomatiques::maximumLivres);
        tester("1 ordinateur au maximum par adhérent", TestsAutomatiques::maximumOrdinateurs);
        tester("un ordinateur en panne ne s'emprunte pas", TestsAutomatiques::ordinateurEnPanne);
        tester("un livre emprunté ne se supprime pas", TestsAutomatiques::suppressionRefusee);
        tester("les retards sont comptés et la prolongation les règle", TestsAutomatiques::retardEtProlongation);
        tester("un retour fait par erreur s'annule", TestsAutomatiques::annulationRetour);
        tester("l'historique garde le nom d'un livre supprimé", TestsAutomatiques::historiqueConserve);
        tester("les données sont relues depuis la base", TestsAutomatiques::enregistrement);
        tester("un lot qui échoue n'enregistre rien", TestsAutomatiques::lotAnnule);
        tester("l'import ignore les doublons et les lignes incomplètes", TestsAutomatiques::importation);
        tester("un CSV écrit puis relu est identique", TestsAutomatiques::allerRetourCsv);
        tester("la recherche ignore les accents et l'ordre des mots", TestsAutomatiques::recherche);

        System.out.println(reussis + " tests réussis, " + echecs + " en échec");
        System.exit(echecs == 0 ? 0 : 1);
    }

    private static void tester (String nom, Test test)
    {
        try
        {
            test.faire();
            reussis++;
            System.out.println("[OK]    " + nom);
        }
        catch (Exception | AssertionError ex)
        {
            echecs++;
            System.out.println("[ECHEC] " + nom + " : " + ex);
        }
    }

    private static void verifier (boolean condition, String message)
    {
        if (!condition)
        {
            throw new AssertionError(message);
        }
    }

    private static void egal (Object attendu, Object obtenu)
    {
        verifier(attendu.equals(obtenu), "attendu " + attendu + ", obtenu " + obtenu);
    }

    private static void refuse (Gestion.Operations operation)
    {
        try
        {
            operation.faire();
        }
        catch (Refus ex)
        {
            return;
        }
        throw new AssertionError("l'opération aurait dû être refusée");
    }

    private static Livre livre (Gestion gestion, String titre) throws Refus
    {
        Livre livre = new Livre(titre, "Auteur", "Editeur", true);
        gestion.ajouter(livre);
        return livre;
    }

    private static OrdinateurPortable ordinateur (Gestion gestion, boolean enPanne) throws Refus
    {
        OrdinateurPortable ordinateur = new OrdinateurPortable(enPanne, "Dell", Os.LINUX, true);
        gestion.ajouter(ordinateur);
        return ordinateur;
    }

    private static Adherant adherant (Gestion gestion) throws Refus
    {
        Adherant adherant = new Adherant("Test", "Alice", Statut.ETUDIANT);
        gestion.ajouter(adherant);
        return adherant;
    }

    private static File fichier (String extension) throws Exception
    {
        File fichier = File.createTempFile("test-bu", extension);
        fichier.deleteOnExit();
        return fichier;
    }

    // ---------------------------------------------------------------- Emprunts

    private static void empruntEtRetour () throws Exception
    {
        Gestion gestion = new Gestion();
        Livre livre = livre(gestion, "1984");
        Emprunt emprunt = gestion.emprunter(adherant(gestion), livre, JOUR, JOUR.plusDays(21));
        verifier(!livre.estDisponible(), "le livre devrait être emprunté");
        egal(emprunt, gestion.empruntEnCours(livre));
        gestion.rendre(emprunt, JOUR);
        verifier(livre.estDisponible(), "le livre devrait être rendu");
        refuse(() -> gestion.rendre(emprunt, JOUR));
    }

    private static void maximumLivres () throws Exception
    {
        Gestion gestion = new Gestion();
        Adherant adherant = adherant(gestion);
        for (int i = 1; i <= 5; i++)
        {
            gestion.emprunter(adherant, livre(gestion, "Livre " + i), JOUR, JOUR.plusDays(21));
        }
        Livre sixieme = livre(gestion, "Livre 6");
        refuse(() -> gestion.emprunter(adherant, sixieme, JOUR, JOUR.plusDays(21)));
        verifier(sixieme.estDisponible(), "le sixième livre doit rester disponible");
        egal(5, gestion.emprunts().size());
    }

    private static void maximumOrdinateurs () throws Exception
    {
        Gestion gestion = new Gestion();
        Adherant adherant = adherant(gestion);
        gestion.emprunter(adherant, ordinateur(gestion, false), JOUR, JOUR.plusDays(7));
        OrdinateurPortable second = ordinateur(gestion, false);
        refuse(() -> gestion.emprunter(adherant, second, JOUR, JOUR.plusDays(7)));
    }

    private static void ordinateurEnPanne () throws Exception
    {
        Gestion gestion = new Gestion();
        Adherant adherant = adherant(gestion);
        OrdinateurPortable enPanne = ordinateur(gestion, true);
        verifier(gestion.disponibles().isEmpty(), "un ordinateur en panne ne doit pas être proposé");
        refuse(() -> gestion.emprunter(adherant, enPanne, JOUR, JOUR.plusDays(7)));
    }

    private static void suppressionRefusee () throws Exception
    {
        Gestion gestion = new Gestion();
        Adherant adherant = adherant(gestion);
        Livre livre = livre(gestion, "Demain");
        gestion.emprunter(adherant, livre, JOUR, JOUR.plusDays(21));
        refuse(() -> gestion.supprimer(livre));
        refuse(() -> gestion.supprimer(adherant));
        egal(1, gestion.documents().size());
        egal(1, gestion.adherants().size());
    }

    private static void retardEtProlongation () throws Exception
    {
        Gestion gestion = new Gestion();
        Adherant adherant = adherant(gestion);
        Emprunt emprunt = gestion.emprunter(adherant, livre(gestion, "Demain"), JOUR.minusDays(30), JOUR.minusDays(9));
        egal(1, gestion.nombreRetards(adherant));
        gestion.prolonger(emprunt, 7);
        egal(0, gestion.nombreRetards(null));
        egal(JOUR.plusDays(7), emprunt.getDatePrevue());
    }

    private static void annulationRetour () throws Exception
    {
        Gestion gestion = new Gestion();
        Livre livre = livre(gestion, "Demain");
        Emprunt emprunt = gestion.emprunter(adherant(gestion), livre, JOUR, JOUR.plusDays(21));
        gestion.rendre(emprunt, JOUR);
        gestion.annulerRetour(emprunt);
        verifier(emprunt.estEnCours() && !livre.estDisponible(), "l'emprunt devrait avoir repris");
    }

    private static void historiqueConserve () throws Exception
    {
        Gestion gestion = new Gestion();
        Adherant adherant = adherant(gestion);
        Livre livre = livre(gestion, "Demain");
        String nom = livre.toString();
        gestion.rendre(gestion.emprunter(adherant, livre, JOUR, JOUR.plusDays(21)), JOUR);
        gestion.supprimer(livre);
        egal(1, gestion.historique(adherant).size());
        egal(nom, gestion.historique(adherant).get(0).getNomObjet());
    }

    // ---------------------------------------------------------------- Base de données et fichiers

    private static void enregistrement () throws Exception
    {
        String base = fichier(".db").getPath();
        Gestion gestion = new Gestion();
        gestion.ouvrir(base);
        gestion.emprunter(adherant(gestion), livre(gestion, "L'Été"), JOUR, JOUR.plusDays(21));
        gestion.ajouter(new BandeDessinee("Astérix", "Goscinny", "Uderzo"));
        gestion.changerParametre("duree_livre", "14");

        Gestion relue = new Gestion();
        relue.ouvrir(base);
        egal(2, relue.documents().size());
        egal("L'Été", relue.documents().get(0).getTitre());
        egal(1, relue.emprunts().size());
        egal(JOUR.plusDays(21), relue.emprunts().get(0).getDatePrevue());
        verifier(relue.disponibles().isEmpty(), "le livre devrait toujours être emprunté");
        egal(14, relue.duree(true));
    }

    private static void lotAnnule () throws Exception
    {
        Gestion gestion = new Gestion();
        gestion.ouvrir(fichier(".db").getPath());
        refuse(() -> gestion.enLot(() -> {
            livre(gestion, "Demain");
            throw new Refus("arrêt volontaire");
        }));
        verifier(gestion.estVide(), "rien ne devrait avoir été ajouté");
    }

    private static void importation () throws Exception
    {
        Gestion gestion = new Gestion();
        int[] bilan = gestion.importer(Arrays.asList(
            new String[] { "Titre", "Auteur", "Éditeur", "Genre" },
            new String[] { "1984", "George Orwell", "Gallimard", "Roman" },
            new String[] { "1984", "GEORGE ORWELL", "Gallimard", "Roman" },
            new String[] { "Sans auteur", "", "", "" },
            new String[] { "Astérix", "Goscinny", Gestion.DESSIN + "Uderzo", "BD" }));
        egal("[2, 1, 1]", Arrays.toString(bilan));
        verifier(gestion.documents().get(1) instanceof BandeDessinee, "Astérix devrait être une BD");
        refuse(() -> gestion.importer(new ArrayList<>()));
    }

    private static void allerRetourCsv () throws Exception
    {
        File fichier = fichier(".csv");
        List<String[]> lignes = Arrays.asList(
            new String[] { "Titre", "Auteur" },
            new String[] { "Point ; virgule", "Dit \"l'auteur\"" },
            new String[] { "Sur deux\nlignes", "Éàç" });
        Csv.ecrire(fichier, lignes);
        egal(Arrays.deepToString(lignes.toArray()), Arrays.deepToString(Csv.lire(fichier).toArray()));

        Files.write(fichier.toPath(), "Titre,Auteur\nÉté,Zoé".getBytes("windows-1252"));
        egal("Été", Csv.lire(fichier).get(1)[0]);
    }

    private static void recherche ()
    {
        verifier(Ui.correspond("Les Misérables Victor Hugo", "hugo miserables"), "le livre devrait être trouvé");
        verifier(!Ui.correspond("Les Misérables Victor Hugo", "zola"), "le livre ne devrait pas être trouvé");
    }
}
