import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

/** Un état court ("Disponible", "En retard"...) affiché dans une étiquette colorée. */
public class Pastille implements Comparable<Pastille>
{
    public enum Genre { VERT, BLEU, ORANGE, GRIS }

    public final String texte;
    public final Genre genre;
    private final long ordre; // pour trier "Encore 2 j" avant "Encore 16 j"

    public Pastille (String texte, Genre genre)
    {
        this(texte, genre, 0);
    }

    private Pastille (String texte, Genre genre, long ordre)
    {
        this.texte = texte;
        this.genre = genre;
        this.ordre = ordre;
    }

    public static Pastille de (Emprunt emprunt)
    {
        if (!emprunt.estEnCours())
        {
            return new Pastille("Rendu", Genre.GRIS, Long.MAX_VALUE);
        }
        long jours = emprunt.joursRestants();
        if (jours < 0)
        {
            return new Pastille("En retard de " + -jours + " j", Genre.ORANGE, jours);
        }
        return new Pastille(jours == 0 ? "À rendre aujourd'hui" : "Encore " + jours + " j", Genre.BLEU, jours);
    }

    public Color couleur ()
    {
        switch (genre)
        {
            case VERT: return Theme.vert;
            case BLEU: return Theme.bleu;
            case ORANGE: return Theme.orange;
            default: return Theme.gris;
        }
    }

    public int largeur (FontMetrics mesure)
    {
        return mesure.stringWidth(texte) + Theme.px(18);
    }

    public void dessiner (Graphics2D g, int x, int y, int hauteur)
    {
        FontMetrics mesure = g.getFontMetrics();
        g.setColor(Theme.transparent(couleur(), Theme.sombre ? 45 : 28));
        g.fillRoundRect(x, y, largeur(mesure), hauteur, hauteur, hauteur);
        g.setColor(couleur());
        g.drawString(texte, x + Theme.px(9), y + (hauteur - mesure.getHeight()) / 2 + mesure.getAscent());
    }

    @Override
    public int compareTo (Pastille autre)
    {
        return ordre != autre.ordre ? Long.compare(ordre, autre.ordre) : texte.compareTo(autre.texte);
    }

    @Override
    public String toString ()
    {
        return texte;
    }
}
