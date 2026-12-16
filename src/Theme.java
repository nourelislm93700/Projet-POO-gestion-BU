import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.util.UIScale;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.HashMap;
import javax.swing.UIManager;

/** Couleurs, polices et tailles de toute l'application, en clair et en sombre. */
public class Theme
{
    public static final Color ROUGE = new Color(0xD3143F);
    public static final Color MENU = new Color(0x1B1E2B);
    public static final Color MENU_ACTIF = new Color(0x2D3145);
    public static final Color MENU_TEXTE = new Color(0xB9BED0);

    public static boolean sombre;
    public static Color fond, carte, bord, texte, discret, vert, bleu, orange, gris;

    public static void appliquer (boolean modeSombre)
    {
        sombre = modeSombre;
        fond = couleur(0xF3F4F8, 0x14161F);
        carte = couleur(0xFFFFFF, 0x1E212D);
        bord = couleur(0xE0E3EB, 0x313546);
        texte = couleur(0x1B1E2B, 0xE9EBF3);
        discret = couleur(0x626A7F, 0x9AA1B6);
        vert = couleur(0x14774A, 0x5FD09A);
        bleu = couleur(0x2857B8, 0x8DB2FF);
        orange = couleur(0xB04A00, 0xFFAB61);
        gris = couleur(0x596074, 0xAAB0C2);

        HashMap<String, String> reglages = new HashMap<>();
        reglages.put("@accentColor", sombre ? "#E8476A" : "#D3143F");
        reglages.put("@background", hexa(carte));
        reglages.put("@foreground", hexa(texte));
        FlatLaf.setGlobalExtraDefaults(reglages);
        if (sombre)
        {
            FlatDarkLaf.setup();
        }
        else
        {
            FlatLightLaf.setup();
        }
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("CheckBox.arc", 6);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.track", carte);
        UIManager.put("Table.background", carte);
        UIManager.put("Table.selectionBackground", couleur(0xFBE4E9, 0x43283A));
        UIManager.put("Table.selectionForeground", texte);
        UIManager.put("Table.selectionInactiveBackground", couleur(0xFBE4E9, 0x43283A));
        UIManager.put("Table.selectionInactiveForeground", texte);
        UIManager.put("TableHeader.background", carte);
        UIManager.put("TableHeader.foreground", discret);
        UIManager.put("List.selectionBackground", couleur(0xFBE4E9, 0x43283A));
        UIManager.put("List.selectionForeground", texte);
        UIManager.put("List.selectionInactiveBackground", couleur(0xFBE4E9, 0x43283A));
        UIManager.put("List.selectionInactiveForeground", texte);
        UIManager.put("OptionPane.yesButtonText", "Oui");
        UIManager.put("OptionPane.noButtonText", "Non");
        UIManager.put("OptionPane.cancelButtonText", "Annuler");
        UIManager.put("OptionPane.okButtonText", "OK");
    }

    private static Color couleur (int clair, int fonce)
    {
        return new Color(sombre ? fonce : clair);
    }

    private static String hexa (Color c)
    {
        return String.format("#%06x", c.getRGB() & 0xFFFFFF);
    }

    public static Color transparent (Color c, int alpha)
    {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    /** Adapte une taille en pixels aux écrans haute résolution. */
    public static int px (int valeur)
    {
        return UIScale.scale(valeur);
    }

    /** Police de l'application, agrandie ou réduite de quelques points. */
    public static Font police (int style, int ecart)
    {
        Font base = UIManager.getFont("defaultFont");
        return base.deriveFont(style, base.getSize2D() + UIScale.scale((float) ecart));
    }

    public static Graphics2D lisser (Graphics g)
    {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        Object lissage = java.awt.Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
        if (lissage instanceof java.util.Map)
        {
            g2.addRenderingHints((java.util.Map<?, ?>) lissage);
        }
        else
        {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        }
        return g2;
    }
}
