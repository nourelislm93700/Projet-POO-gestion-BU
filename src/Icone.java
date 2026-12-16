import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/** Icônes au trait, dessinées sur une grille de 24 x 24. */
public class Icone implements Icon
{
    public enum Forme
    {
        ACCUEIL, LIVRE, ORDINATEUR, PERSONNES, EMPRUNT, REGLAGES, RECHERCHE, PLUS, CRAYON, CORBEILLE, RETOUR,
        CALENDRIER, ALERTE, GRILLE, LISTE, EXPORT, IMPORT, LUNE, SOLEIL, OUTIL, FICHE
    }

    private final Forme forme;
    private final int taille;
    private final Color couleur; // null : couleur du texte du composant

    public Icone (Forme forme, int taille, Color couleur)
    {
        this.forme = forme;
        this.taille = Theme.px(taille);
        this.couleur = couleur;
    }

    public Icone (Forme forme)
    {
        this(forme, 16, null);
    }

    @Override
    public int getIconWidth () { return taille; }

    @Override
    public int getIconHeight () { return taille; }

    @Override
    public void paintIcon (Component c, Graphics g, int x, int y)
    {
        Graphics2D g2 = Theme.lisser(g);
        g2.translate(x, y);
        g2.scale(taille / 24.0, taille / 24.0);
        Color trait = couleur != null ? couleur : c.getForeground();
        g2.setColor(c.isEnabled() ? trait : Theme.transparent(trait, 90));
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        dessiner(g2);
        g2.dispose();
    }

    private void dessiner (Graphics2D g)
    {
        switch (forme)
        {
            case ACCUEIL:
                ligne(g, 3, 11, 12, 3, 21, 11);
                ligne(g, 5, 10, 5, 20, 19, 20, 19, 10);
                ligne(g, 10, 20, 10, 14, 14, 14, 14, 20);
                break;
            case LIVRE:
                ligne(g, 12, 6, 9, 4, 3, 4, 3, 18, 9, 18, 12, 20, 15, 18, 21, 18, 21, 4, 15, 4, 12, 6, 12, 20);
                break;
            case ORDINATEUR:
                cadre(g, 4, 4, 16, 11);
                ligne(g, 2, 19, 22, 19);
                break;
            case PERSONNES:
                rond(g, 9, 8, 4);
                g.draw(new java.awt.geom.Arc2D.Double(2, 14, 14, 14, 0, 180, java.awt.geom.Arc2D.OPEN));
                g.draw(new java.awt.geom.Arc2D.Double(12, 4, 8, 8, -80, 160, java.awt.geom.Arc2D.OPEN));
                ligne(g, 19, 15, 21, 17, 22, 21);
                break;
            case EMPRUNT:
                ligne(g, 4, 8, 20, 8);
                ligne(g, 16, 4, 20, 8, 16, 12);
                ligne(g, 20, 16, 4, 16);
                ligne(g, 8, 12, 4, 16, 8, 20);
                break;
            case REGLAGES:
                ligne(g, 3, 7, 21, 7);
                ligne(g, 3, 17, 21, 17);
                plein(g, 9, 7, 3);
                plein(g, 15, 17, 3);
                break;
            case RECHERCHE:
                rond(g, 10.5, 10.5, 6.5);
                ligne(g, 15.5, 15.5, 21, 21);
                break;
            case PLUS:
                ligne(g, 12, 5, 12, 19);
                ligne(g, 5, 12, 19, 12);
                break;
            case CRAYON:
                ligne(g, 4, 20, 5, 15, 16, 4, 20, 8, 9, 19, 4, 20);
                break;
            case CORBEILLE:
                ligne(g, 4, 7, 20, 7);
                ligne(g, 9, 7, 9, 4, 15, 4, 15, 7);
                ligne(g, 6, 7, 7, 20, 17, 20, 18, 7);
                break;
            case RETOUR:
                ligne(g, 9, 5, 4, 10, 9, 15);
                ligne(g, 4, 10, 15, 10, 20, 14, 20, 19);
                break;
            case CALENDRIER:
                cadre(g, 4, 5, 16, 15);
                ligne(g, 4, 10, 20, 10);
                ligne(g, 8, 3, 8, 6);
                ligne(g, 16, 3, 16, 6);
                break;
            case ALERTE:
                ligne(g, 12, 4, 22, 20, 2, 20, 12, 4);
                ligne(g, 12, 10, 12, 14);
                ligne(g, 12, 17, 12, 17.1);
                break;
            case GRILLE:
                cadre(g, 4, 4, 6, 6);
                cadre(g, 14, 4, 6, 6);
                cadre(g, 4, 14, 6, 6);
                cadre(g, 14, 14, 6, 6);
                break;
            case LISTE:
                ligne(g, 4, 6, 20, 6);
                ligne(g, 4, 12, 20, 12);
                ligne(g, 4, 18, 20, 18);
                break;
            case EXPORT:
                ligne(g, 12, 15, 12, 4);
                ligne(g, 7, 8, 12, 3, 17, 8);
                ligne(g, 4, 15, 4, 20, 20, 20, 20, 15);
                break;
            case IMPORT:
                ligne(g, 12, 4, 12, 15);
                ligne(g, 7, 10, 12, 15, 17, 10);
                ligne(g, 4, 15, 4, 20, 20, 20, 20, 15);
                break;
            case LUNE:
                java.awt.geom.Area lune = new java.awt.geom.Area(new Ellipse2D.Double(3, 3, 18, 18));
                lune.subtract(new java.awt.geom.Area(new Ellipse2D.Double(9, -1, 17, 17)));
                g.draw(lune);
                break;
            case SOLEIL:
                rond(g, 12, 12, 4);
                for (int i = 0; i < 8; i++)
                {
                    double a = Math.PI * i / 4;
                    ligne(g, 12 + 7.5 * Math.cos(a), 12 + 7.5 * Math.sin(a), 12 + 10 * Math.cos(a), 12 + 10 * Math.sin(a));
                }
                break;
            case OUTIL:
                ligne(g, 5, 19, 13, 11);
                g.draw(new java.awt.geom.Arc2D.Double(11, 3, 10, 10, 75, 300, java.awt.geom.Arc2D.OPEN));
                break;
            default: // FICHE
                cadre(g, 5, 3, 14, 18);
                ligne(g, 9, 9, 15, 9);
                ligne(g, 9, 14, 15, 14);
        }
    }

    private void ligne (Graphics2D g, double... points)
    {
        Path2D trace = new Path2D.Double();
        trace.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2)
        {
            trace.lineTo(points[i], points[i + 1]);
        }
        g.draw(trace);
    }

    private void rond (Graphics2D g, double x, double y, double rayon)
    {
        g.draw(new Ellipse2D.Double(x - rayon, y - rayon, 2 * rayon, 2 * rayon));
    }

    private void plein (Graphics2D g, double x, double y, double rayon)
    {
        g.fill(new Ellipse2D.Double(x - rayon, y - rayon, 2 * rayon, 2 * rayon));
    }

    private void cadre (Graphics2D g, double x, double y, double largeur, double hauteur)
    {
        g.draw(new RoundRectangle2D.Double(x, y, largeur, hauteur, 3, 3));
    }
}
