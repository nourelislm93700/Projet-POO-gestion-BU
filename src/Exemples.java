import java.time.LocalDate;

/** Remplit une bibliothèque vide avec des exemples. Les adhérents sont inventés. */
public class Exemples
{
    private static final String[][] LIVRES = {
        { "L'appel de l'ange", "Guillaume Musso", "XO éditions", "Roman" },
        { "Demain", "Guillaume Musso", "XO éditions", "Roman" },
        { "Harry Potter à l'école des sorciers", "J.K. Rowling", "Gallimard", "Fantastique" },
        { "La Communauté de l'Anneau", "J.R.R. Tolkien", "Christian Bourgois", "Fantastique" },
        { "1984", "George Orwell", "Gallimard", "Science-fiction" },
        { "Le Petit Prince", "Antoine de Saint-Exupéry", "Gallimard", "Jeunesse" },
        { "Le Parrain", "Mario Puzo", "Robert Laffont", "Policier" },
        { "Orgueil et Préjugés", "Jane Austen", "10/18", "Classique" },
        { "Le Meilleur des mondes", "Aldous Huxley", "Plon", "Science-fiction" },
        { "Les Misérables", "Victor Hugo", "Le Livre de Poche", "Classique" },
        { "L'Étranger", "Albert Camus", "Gallimard", "Classique" },
        { "Quelqu'un d'autre", "Guillaume Musso", "XO éditions", "Roman" },
    };
    private static final String[] MARQUES = { "HP", "Dell XPS", "Lenovo ThinkPad", "Microsoft Surface",
        "Asus ZenBook", "Acer Swift" };
    private static final String[][] ADHERANTS = { { "Martin", "Camille" }, { "Bernard", "Lucas" },
        { "Petit", "Inès" }, { "Moreau", "Adam" }, { "Laurent", "Sofia" }, { "Garnier", "Hugo" } };

    // adhérent, objet (les ordinateurs viennent après les livres), emprunté il y a N jours, rendu il y a N jours (-1 : en cours)
    private static final int[][] EMPRUNTS = {
        { 0, 4, 160, 145 }, { 1, 2, 150, 132 }, { 2, 5, 128, 110 }, { 3, 2, 120, 101 }, { 4, 9, 95, 80 },
        { 0, 12, 92, 86 }, { 1, 4, 88, 70 }, { 5, 7, 70, 52 }, { 2, 2, 65, 47 }, { 3, 10, 60, 41 },
        { 4, 4, 45, 30 }, { 0, 5, 40, 22 }, { 1, 13, 38, 32 }, { 5, 0, 33, 15 },
        { 2, 4, 26, -1 }, { 0, 2, 12, -1 }, { 3, 6, 19, -1 }, { 1, 8, 5, -1 }, { 4, 12, 9, -1 }, { 5, 14, 2, -1 },
    };

    public static void charger (Gestion gestion) throws Refus
    {
        gestion.enLot(() -> {
            for (String[] l : LIVRES)
            {
                Livre livre = new Livre(l[0], l[1], l[2], true);
                livre.setGenre(l[3]);
                gestion.ajouter(livre);
            }
            for (int i = 0; i < MARQUES.length; i++)
            {
                gestion.ajouter(new OrdinateurPortable(i == 5, MARQUES[i], i % 3 == 1 ? Os.LINUX : Os.WINDOWS, true));
            }
            for (int i = 0; i < ADHERANTS.length; i++)
            {
                gestion.ajouter(new Adherant(ADHERANTS[i][0], ADHERANTS[i][1],
                    i == 3 ? Statut.ENSEIGNANT : Statut.ETUDIANT));
            }
            for (int[] e : EMPRUNTS)
            {
                boolean livre = e[1] < LIVRES.length;
                Empruntable objet = livre ? (Empruntable) gestion.documents().get(e[1])
                    : gestion.ordinateurs().get(e[1] - LIVRES.length);
                LocalDate jour = LocalDate.now().minusDays(e[2]);
                Emprunt emprunt = gestion.emprunter(gestion.adherants().get(e[0]), objet, jour,
                    jour.plusDays(gestion.duree(livre)));
                if (e[3] >= 0)
                {
                    gestion.rendre(emprunt, LocalDate.now().minusDays(e[3]));
                }
            }
            BandeDessinee bande = new BandeDessinee("Astérix le Gaulois", "René Goscinny", "Albert Uderzo");
            bande.setGenre("Bande dessinée");
            gestion.ajouter(bande);
        });
    }
}
