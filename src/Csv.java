import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** Lecture et écriture de fichiers CSV séparés par des points-virgules, comme Excel en français. */
public class Csv
{
    public static void ecrire (File fichier, List<String[]> lignes) throws IOException
    {
        try (BufferedWriter sortie = Files.newBufferedWriter(fichier.toPath(), StandardCharsets.UTF_8))
        {
            sortie.write('﻿'); // sans cette marque, Excel affiche mal les accents
            for (String[] ligne : lignes)
            {
                for (int i = 0; i < ligne.length; i++)
                {
                    sortie.write((i == 0 ? "" : ";") + proteger(ligne[i]));
                }
                sortie.write("\r\n");
            }
        }
    }

    private static String proteger (String valeur)
    {
        boolean special = valeur.contains(";") || valeur.contains("\"") || valeur.contains("\n") || valeur.contains("\r");
        return special ? "\"" + valeur.replace("\"", "\"\"") + "\"" : valeur;
    }

    public static List<String[]> lire (File fichier) throws IOException
    {
        byte[] octets = Files.readAllBytes(fichier.toPath());
        String texte = new String(octets, StandardCharsets.UTF_8);
        if (texte.indexOf('�') >= 0) // pas de l'UTF-8 : fichier enregistré par un ancien Excel
        {
            texte = new String(octets, "windows-1252");
        }
        if (texte.startsWith("﻿"))
        {
            texte = texte.substring(1);
        }
        String premiere = texte.split("\r?\n", 2)[0];
        char separateur = premiere.indexOf(';') >= 0 ? ';' : ',';

        ArrayList<String[]> lignes = new ArrayList<>();
        ArrayList<String> ligne = new ArrayList<>();
        StringBuilder valeur = new StringBuilder();
        boolean guillemets = false;
        for (int i = 0; i <= texte.length(); i++)
        {
            char c = i < texte.length() ? texte.charAt(i) : '\n';
            if (guillemets && i < texte.length())
            {
                if (c != '"')
                {
                    valeur.append(c);
                }
                else if (i + 1 < texte.length() && texte.charAt(i + 1) == '"')
                {
                    valeur.append('"');
                    i++;
                }
                else
                {
                    guillemets = false;
                }
            }
            else if (c == '"' && valeur.length() == 0)
            {
                guillemets = true;
            }
            else if (c == separateur || c == '\n')
            {
                ligne.add(valeur.toString().trim());
                valeur.setLength(0);
                if (c == '\n')
                {
                    if (!String.join("", ligne).isEmpty())
                    {
                        lignes.add(ligne.toArray(new String[0]));
                    }
                    ligne.clear();
                }
            }
            else
            {
                valeur.append(c);
            }
        }
        return lignes;
    }
}
