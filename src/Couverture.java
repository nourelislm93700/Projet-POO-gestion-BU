import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;

/** Dessine une couverture pour chaque document. Le même titre donne toujours la même couverture. */
public class Couverture
{
    private static final int[][] PALETTE = { { 0x8E1B3A, 0xF0B9A4 }, { 0x1F3F73, 0x9CC3E8 }, { 0x1E5A4C, 0xB7DCA8 },
        { 0x5A3275, 0xE3B4E0 }, { 0x9A4A12, 0xFBD38B }, { 0x23515F, 0xF2C879 }, { 0x383B56, 0xF28C8C },
        { 0x6A1F2E, 0xE8D3A2 } };

    public static void dessiner (Graphics2D g, Document document, int x, int y, int largeur, int hauteur)
    {
        int hasard = Math.abs((document.getTitre() + document.getAuteur()).hashCode() % 9973);
        Color fond = new Color(PALETTE[hasard % PALETTE.length][0]);
        Color motif = new Color(PALETTE[hasard % PALETTE.length][1]);
        Shape avant = g.getClip();
        Shape contour = new RoundRectangle2D.Double(x, y, largeur, hauteur, Theme.px(8), Theme.px(8));
        g.setColor(fond);
        g.fill(contour);
        g.clip(contour);

        // Motif dans la moitié basse
        g.setColor(Theme.transparent(motif, 150));
        double u = largeur / 10.0;
        int bas = y + hauteur;
        switch (hasard / 8 % 4)
        {
            case 0: // soleil couchant
                g.fill(new Ellipse2D.Double(x + 2 * u, bas - 4 * u, 8 * u, 8 * u));
                g.setColor(Theme.transparent(motif, 70));
                g.fill(new Ellipse2D.Double(x, bas - 6 * u, 12 * u, 12 * u));
                break;
            case 1: // collines
                g.fill(new Ellipse2D.Double(x - 4 * u, bas - 3 * u, 12 * u, 8 * u));
                g.setColor(Theme.transparent(motif, 80));
                g.fill(new Ellipse2D.Double(x + 3 * u, bas - 4.5 * u, 12 * u, 10 * u));
                break;
            case 2: // immeubles
                for (int i = 0; i < 6; i++)
                {
                    double h = (1.5 + (hasard >> i & 3)) * u;
                    g.fill(new java.awt.geom.Rectangle2D.Double(x + (1 + i * 1.6) * u, bas - h, 1.2 * u, h));
                }
                break;
            default: // lignes
                for (int i = 0; i < 5; i++)
                {
                    g.fill(new java.awt.geom.Rectangle2D.Double(x + u, bas - (1 + i) * u, (9 - i * 1.5) * u, u / 3));
                }
        }
        // Dos du livre
        g.setColor(new Color(0, 0, 0, 45));
        g.fillRect(x, y, Math.max(2, largeur / 18), hauteur);

        g.setColor(Color.WHITE);
        int marge = largeur / 8;
        float points = Math.max(Theme.px(9), largeur / 9.5f);
        Font police = Theme.police(Font.BOLD, 0).deriveFont(points);
        g.setFont(police);
        int ligne = y + marge;
        for (String morceau : decouper(document.getTitre(), g.getFontMetrics(), largeur - 2 * marge, 4))
        {
            ligne += g.getFontMetrics().getAscent() + 1;
            g.drawString(morceau, x + marge, ligne);
            ligne += g.getFontMetrics().getDescent();
        }
        if (document instanceof BandeDessinee)
        {
            g.setFont(police.deriveFont(points * 0.8f));
            int l = g.getFontMetrics().stringWidth("BD") + marge;
            g.setColor(motif);
            g.fillRoundRect(x + largeur - l - marge / 2, bas - 2 * marge, l, (int) (1.5 * marge), marge, marge);
            g.setColor(fond);
            g.drawString("BD", x + largeur - l, bas - marge + g.getFontMetrics().getAscent() / 3);
        }
        g.setClip(avant);
    }

    /** Coupe un texte en lignes ; la dernière finit par "…" s'il reste du texte. */
    public static ArrayList<String> decouper (String texte, FontMetrics mesure, int largeur, int maximum)
    {
        ArrayList<String> lignes = new ArrayList<>();
        String ligne = "";
        for (String mot : texte.trim().split("\\s+"))
        {
            String essai = ligne.isEmpty() ? mot : ligne + " " + mot;
            if (mesure.stringWidth(essai) <= largeur || ligne.isEmpty())
            {
                ligne = essai;
                continue;
            }
            if (lignes.size() == maximum - 1)
            {
                ligne = essai + "…";
                break;
            }
            lignes.add(ligne);
            ligne = mot;
        }
        lignes.add(ligne);
        for (int i = 0; i < lignes.size(); i++)
        {
            lignes.set(i, raccourcir(lignes.get(i), mesure, largeur));
        }
        return lignes;
    }

    public static String raccourcir (String texte, FontMetrics mesure, int largeur)
    {
        if (mesure.stringWidth(texte) <= largeur)
        {
            return texte;
        }
        String court = texte.endsWith("…") ? texte.substring(0, texte.length() - 1) : texte;
        while (!court.isEmpty() && mesure.stringWidth(court + "…") > largeur)
        {
            court = court.substring(0, court.length() - 1);
        }
        return court.trim() + "…";
    }
}
