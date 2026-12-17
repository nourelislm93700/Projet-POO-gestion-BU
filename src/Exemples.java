import java.io.OutputStream;
import java.io.PrintStream;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

/**
 * Bibliothèque de démonstration : un catalogue, 200 étudiants, 30 enseignants et six mois d'emprunts.
 * Les adhérents sont inventés, en associant au hasard un prénom et un nom.
 * Les dates partent du jour de création, pour que la démonstration ne vieillisse pas avant d'être ouverte.
 */
public class Exemples
{
    public static final int ETUDIANTS = 200;
    public static final int ENSEIGNANTS = 30;

    // Titre | auteur | éditeur (ou dessinateur pour une BD)
    private static final String[][] CATALOGUE = {
        { "Informatique",
            "Programmer en Java|Claude Delannoy|Eyrolles",
            "Introduction à l'algorithmique|Thomas H. Cormen|Dunod",
            "Clean Code|Robert C. Martin|Pearson",
            "Design Patterns|Erich Gamma|Addison-Wesley",
            "Effective Java|Joshua Bloch|Addison-Wesley",
            "Refactoring|Martin Fowler|Addison-Wesley",
            "The Pragmatic Programmer|Andrew Hunt|Addison-Wesley",
            "Le Langage C|Brian W. Kernighan|Dunod",
            "Systèmes d'exploitation|Andrew Tanenbaum|Pearson",
            "Réseaux|Andrew Tanenbaum|Pearson",
            "Les Réseaux|Guy Pujolle|Eyrolles",
            "Apprendre à programmer avec Python 3|Gérard Swinnen|Eyrolles",
            "UML 2 par la pratique|Pascal Roques|Eyrolles",
            "Intelligence artificielle|Stuart Russell|Pearson",
            "Deep Learning|Ian Goodfellow|MIT Press" },
        { "Economie et gestion",
            "Le Capital au XXIe siècle|Thomas Piketty|Seuil",
            "La Richesse des nations|Adam Smith|Flammarion",
            "Principes de l'économie|Gregory Mankiw|De Boeck",
            "Macroéconomie|Olivier Blanchard|Pearson",
            "Marketing Management|Philip Kotler|Pearson",
            "Stratégique|Gerry Johnson|Pearson",
            "L'Avantage concurrentiel|Michael Porter|Dunod",
            "Structure et dynamique des organisations|Henry Mintzberg|Eyrolles" },
        { "Sciences humaines",
            "La Distinction|Pierre Bourdieu|Minuit",
            "Surveiller et punir|Michel Foucault|Gallimard",
            "Le Suicide|Emile Durkheim|PUF",
            "Le Deuxième Sexe|Simone de Beauvoir|Gallimard",
            "Tristes Tropiques|Claude Lévi-Strauss|Plon",
            "Du contrat social|Jean-Jacques Rousseau|Flammarion",
            "Sapiens|Yuval Noah Harari|Albin Michel",
            "Système 1, système 2|Daniel Kahneman|Flammarion" },
        { "Sciences",
            "Une brève histoire du temps|Stephen Hawking|Flammarion",
            "L'Origine des espèces|Charles Darwin|Flammarion",
            "Cosmos|Carl Sagan|Mazarine",
            "Le Gène égoïste|Richard Dawkins|Odile Jacob",
            "Le Grand Roman des maths|Mickaël Launay|Flammarion",
            "Théorème vivant|Cédric Villani|Grasset" },
        { "Classique",
            "Les Misérables|Victor Hugo|Le Livre de Poche",
            "Notre-Dame de Paris|Victor Hugo|Folio",
            "Madame Bovary|Gustave Flaubert|Folio",
            "Germinal|Emile Zola|Le Livre de Poche",
            "Au Bonheur des Dames|Emile Zola|Folio",
            "Le Rouge et le Noir|Stendhal|Folio",
            "Le Père Goriot|Honoré de Balzac|Le Livre de Poche",
            "Bel-Ami|Guy de Maupassant|Folio",
            "Candide|Voltaire|Folio",
            "Le Comte de Monte-Cristo|Alexandre Dumas|Le Livre de Poche",
            "Les Trois Mousquetaires|Alexandre Dumas|Folio",
            "Orgueil et Préjugés|Jane Austen|10/18",
            "Jane Eyre|Charlotte Brontë|Le Livre de Poche",
            "Crime et Châtiment|Fiodor Dostoïevski|Folio",
            "Anna Karénine|Léon Tolstoï|Folio" },
        { "Roman",
            "L'Étranger|Albert Camus|Gallimard",
            "La Peste|Albert Camus|Gallimard",
            "Voyage au bout de la nuit|Louis-Ferdinand Céline|Gallimard",
            "L'Amant|Marguerite Duras|Minuit",
            "La Promesse de l'aube|Romain Gary|Gallimard",
            "La Vie devant soi|Emile Ajar|Mercure de France",
            "Bonjour tristesse|Françoise Sagan|Julliard",
            "L'Écume des jours|Boris Vian|Le Livre de Poche",
            "Cent ans de solitude|Gabriel García Márquez|Seuil",
            "Chanson douce|Leïla Slimani|Gallimard",
            "Petit Pays|Gaël Faye|Grasset",
            "L'Élégance du hérisson|Muriel Barbery|Gallimard",
            "Gatsby le Magnifique|F. Scott Fitzgerald|Folio",
            "L'Attrape-cœurs|J.D. Salinger|Robert Laffont",
            "L'appel de l'ange|Guillaume Musso|XO éditions",
            "Demain|Guillaume Musso|XO éditions",
            "Et si c'était vrai...|Marc Levy|Robert Laffont" },
        { "Science-fiction",
            "1984|George Orwell|Gallimard",
            "Le Meilleur des mondes|Aldous Huxley|Plon",
            "Fahrenheit 451|Ray Bradbury|Denoël",
            "Dune|Frank Herbert|Robert Laffont",
            "Fondation|Isaac Asimov|Denoël",
            "Les Robots|Isaac Asimov|J'ai lu",
            "Ravage|René Barjavel|Denoël",
            "La Horde du Contrevent|Alain Damasio|La Volte",
            "Le Problème à trois corps|Liu Cixin|Actes Sud" },
        { "Fantastique",
            "Harry Potter à l'école des sorciers|J.K. Rowling|Gallimard",
            "Harry Potter et la Chambre des secrets|J.K. Rowling|Gallimard",
            "Harry Potter et le Prisonnier d'Azkaban|J.K. Rowling|Gallimard",
            "La Communauté de l'Anneau|J.R.R. Tolkien|Christian Bourgois",
            "Le Hobbit|J.R.R. Tolkien|Christian Bourgois",
            "Dracula|Bram Stoker|Le Livre de Poche",
            "Frankenstein|Mary Shelley|Le Livre de Poche",
            "Ça|Stephen King|Albin Michel" },
        { "Policier",
            "Le Crime de l'Orient-Express|Agatha Christie|Le Masque",
            "Mort sur le Nil|Agatha Christie|Le Masque",
            "Le Chien des Baskerville|Arthur Conan Doyle|Le Livre de Poche",
            "Le Parrain|Mario Puzo|Robert Laffont",
            "Les Rivières pourpres|Jean-Christophe Grangé|Albin Michel",
            "Pars vite et reviens tard|Fred Vargas|Viviane Hamy",
            "Le Nom de la rose|Umberto Eco|Grasset",
            "Da Vinci Code|Dan Brown|JC Lattès" },
        { "Jeunesse",
            "Le Petit Prince|Antoine de Saint-Exupéry|Gallimard",
            "Le Petit Nicolas|René Goscinny|Denoël",
            "Charlie et la Chocolaterie|Roald Dahl|Gallimard",
            "Vingt mille lieues sous les mers|Jules Verne|Le Livre de Poche",
            "Le Tour du monde en 80 jours|Jules Verne|Le Livre de Poche" },
        { "Bande dessinée",
            "Astérix le Gaulois|René Goscinny|Albert Uderzo",
            "Astérix et Cléopâtre|René Goscinny|Albert Uderzo",
            "Lucky Luke : Dalton City|René Goscinny|Morris",
            "Les Bijoux de la Castafiore|Hergé|Hergé",
            "On a marché sur la Lune|Hergé|Hergé",
            "Persepolis|Marjane Satrapi|Marjane Satrapi",
            "Maus|Art Spiegelman|Art Spiegelman",
            "Le Chat du rabbin|Joann Sfar|Joann Sfar",
            "L'Arabe du futur|Riad Sattouf|Riad Sattouf",
            "Le Monde sans fin|Jean-Marc Jancovici|Christophe Blain" },
    };

    private static final String[] MARQUES = { "HP EliteBook", "HP ProBook", "Dell XPS", "Dell Latitude",
        "Lenovo ThinkPad", "Lenovo IdeaPad", "Microsoft Surface", "Asus ZenBook", "Asus VivoBook", "Acer Swift" };
    private static final int ORDINATEURS = 40;

    private static final String[] PRENOMS = { "Adam", "Alice", "Amina", "Antoine", "Arthur", "Aya", "Baptiste",
        "Camille", "Chloé", "Clara", "Clément", "David", "Elise", "Emma", "Enzo", "Fatou", "Gabriel", "Hugo", "Inès",
        "Jade", "Jeanne", "Julien", "Karim", "Kenza", "Laura", "Léa", "Lina", "Louis", "Lucas", "Lucie", "Malik",
        "Manon", "Marie", "Mathis", "Maxime", "Mehdi", "Mélanie", "Nathan", "Nina", "Noah", "Noémie", "Omar",
        "Paul", "Pauline", "Rania", "Raphaël", "Romain", "Salomé", "Samuel", "Sarah", "Simon", "Sofia", "Théo",
        "Thomas", "Valentin", "Victor", "Wassim", "Yanis", "Yasmine", "Zoé" };
    private static final String[] NOMS = { "Albert", "André", "Arnaud", "Aubert", "Barbier", "Benali", "Bernard",
        "Berger", "Blanc", "Bonnet", "Boucher", "Bouvier", "Brun", "Carpentier", "Chevalier", "Cissé", "Colin",
        "Costa", "Da Silva", "David", "Denis", "Diallo", "Dubois", "Dufour", "Dupuis", "Durand", "Fabre", "Faure",
        "Fernandes", "Fontaine", "Fournier", "Garnier", "Gauthier", "Girard", "Guerin", "Haddad", "Henry", "Huet",
        "Joly", "Lambert", "Laurent", "Leclerc", "Lefebvre", "Legrand", "Lemaire", "Leroy", "Lopez", "Mansouri",
        "Marchand", "Martin", "Masson", "Mercier", "Meyer", "Moreau", "Morel", "Nguyen", "Noël", "Olivier",
        "Perrin", "Petit", "Pereira", "Picard", "Renard", "Rey", "Riviere", "Robert", "Roche", "Rousseau", "Roux",
        "Schmitt", "Simon", "Tran", "Traoré", "Vidal", "Vincent" };

    private final Gestion gestion;
    // Toujours la même suite de nombres : la démonstration est la même pour tout le monde
    private final Random hasard = new Random(2023);

    private Exemples (Gestion gestion)
    {
        this.gestion = gestion;
    }

    public static void charger (Gestion gestion) throws Refus
    {
        // Chaque opération écrit une ligne dans la console : inutile pour plus d'un millier d'opérations
        PrintStream console = System.out;
        System.setOut(new PrintStream(new OutputStream()
        {
            @Override
            public void write (int octet) { }
        }));
        try
        {
            Exemples exemples = new Exemples(gestion);
            gestion.enLot(() -> {
                exemples.ajouterCatalogue();
                exemples.ajouterOrdinateurs();
                exemples.ajouterAdherants();
                exemples.simulerEmprunts();
            });
        }
        finally
        {
            System.setOut(console);
        }
    }

    private void ajouterCatalogue () throws Refus
    {
        for (String[] rayon : CATALOGUE)
        {
            for (int i = 1; i < rayon.length; i++)
            {
                String[] d = rayon[i].split("\\|");
                Document document = rayon[0].equals("Bande dessinée")
                    ? new BandeDessinee(d[0], d[1], d[2]) : new Livre(d[0], d[1], d[2], true);
                document.setGenre(rayon[0]);
                gestion.ajouter(document);
            }
        }
    }

    private void ajouterOrdinateurs () throws Refus
    {
        for (int i = 0; i < ORDINATEURS; i++)
        {
            boolean enPanne = i % 11 == 7;
            gestion.ajouter(new OrdinateurPortable(enPanne, MARQUES[i % MARQUES.length] + " n° " + (i + 1),
                i % 4 == 3 ? Os.LINUX : Os.WINDOWS, true));
        }
    }

    private void ajouterAdherants () throws Refus
    {
        HashSet<String> dejaPris = new HashSet<>();
        while (dejaPris.size() < ETUDIANTS + ENSEIGNANTS)
        {
            String prenom = PRENOMS[hasard.nextInt(PRENOMS.length)];
            String nom = NOMS[hasard.nextInt(NOMS.length)];
            if (dejaPris.add(prenom + " " + nom))
            {
                gestion.ajouter(new Adherant(nom, prenom,
                    dejaPris.size() <= ETUDIANTS ? Statut.ETUDIANT : Statut.ENSEIGNANT));
            }
        }
    }

    /** Rejoue les six derniers mois, jour après jour : d'abord les retours, puis les nouveaux emprunts. */
    private void simulerEmprunts () throws Refus
    {
        LocalDate aujourdhui = LocalDate.now();
        HashMap<LocalDate, List<Emprunt>> retours = new HashMap<>();
        for (LocalDate jour = aujourdhui.minusMonths(5).withDayOfMonth(1); !jour.isAfter(aujourdhui); jour = jour.plusDays(1))
        {
            for (Emprunt emprunt : retours.getOrDefault(jour, new ArrayList<>()))
            {
                gestion.rendre(emprunt, jour);
            }
            if (jour.getDayOfWeek() == DayOfWeek.SATURDAY || jour.getDayOfWeek() == DayOfWeek.SUNDAY)
            {
                continue;
            }
            List<Empruntable> disponibles = gestion.disponibles();
            int nombre = 1 + hasard.nextInt(jour.getMonthValue() == 7 || jour.getMonthValue() == 8 ? 3 : 8);
            for (int i = 0; i < nombre && !disponibles.isEmpty(); i++)
            {
                // Le plus petit de deux tirages : certains documents sont plus demandés que d'autres
                int choix = Math.min(hasard.nextInt(disponibles.size()), hasard.nextInt(disponibles.size()));
                if (hasard.nextInt(4) == 0)
                {
                    choix = disponibles.size() - 1 - hasard.nextInt(Math.min(20, disponibles.size()));
                }
                Empruntable objet = disponibles.get(choix);
                Adherant adherant = gestion.adherants().get(hasard.nextInt(gestion.adherants().size()));
                if (!gestion.limiteAtteinte(adherant, objet).isEmpty())
                {
                    continue;
                }
                int duree = gestion.duree(objet instanceof Livre);
                Emprunt emprunt = gestion.emprunter(adherant, objet, jour, jour.plusDays(duree));
                disponibles.remove(choix);
                // Un emprunt sur douze est rendu en retard
                int jours = hasard.nextInt(12) == 0 ? duree + 2 + hasard.nextInt(9) : 1 + hasard.nextInt(duree);
                retours.computeIfAbsent(jour.plusDays(jours), j -> new ArrayList<>()).add(emprunt);
            }
        }
    }
}
