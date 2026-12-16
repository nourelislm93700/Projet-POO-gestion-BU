import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Message qui descend en haut de la fenêtre puis disparaît, avec un bouton d'annulation si besoin. */
public class Toast extends JPanel
{
    private static final long serialVersionUID = 1L;
    private static Toast actuel;

    private final boolean alerte;
    private final Timer animation;
    private final Timer fin;
    private double avance = 0;

    private Toast (JLayeredPane fenetre, String message, boolean alerte, Runnable annuler)
    {
        super(new BorderLayout(Theme.px(16), 0));
        this.alerte = alerte;
        setOpaque(false);
        setBorder(Ui.marge(12, 20, 12, 18));
        JLabel texte = Ui.texte(message, Font.BOLD, 0, Color.WHITE);
        texte.setToolTipText(message);
        add(texte, BorderLayout.CENTER);
        if (annuler != null)
        {
            JButton bouton = Ui.bouton("Annuler", null, () -> {
                fermer();
                annuler.run();
            });
            bouton.putClientProperty("FlatLaf.style", "margin: 3,10,3,10; background: #3A3F57; foreground: #FFFFFF; "
                + "hoverBackground: #4A506C; pressedBackground: #2D3145; borderWidth: 0");
            add(bouton, BorderLayout.EAST);
        }
        animation = new Timer(15, e -> {
            avance = Math.min(1, avance + 0.12);
            placer(fenetre);
            if (avance >= 1)
            {
                ((Timer) e.getSource()).stop();
            }
        });
        fin = new Timer(annuler != null ? 8000 : alerte ? 6000 : 3500, e -> fermer());
        fin.setRepeats(false);
    }

    public static void montrer (JLayeredPane fenetre, String message, boolean alerte, Runnable annuler)
    {
        if (actuel != null)
        {
            actuel.fermer();
        }
        actuel = new Toast(fenetre, message, alerte, annuler);
        fenetre.add(actuel, JLayeredPane.POPUP_LAYER);
        actuel.placer(fenetre);
        actuel.animation.start();
        actuel.fin.start();
    }

    private void placer (JLayeredPane fenetre)
    {
        Dimension taille = getPreferredSize();
        int largeur = Math.min(taille.width, fenetre.getWidth() - Theme.px(40));
        double douceur = 1 - Math.pow(1 - avance, 3);
        int y = (int) ((taille.height + Theme.px(22)) * douceur) - taille.height;
        setBounds((fenetre.getWidth() - largeur) / 2, y, largeur, taille.height);
        validate();
    }

    private void fermer ()
    {
        animation.stop();
        fin.stop();
        java.awt.Container parent = getParent();
        if (parent != null)
        {
            parent.remove(this);
            parent.repaint(getX(), getY(), getWidth(), getHeight());
        }
    }

    @Override
    protected void paintComponent (Graphics g)
    {
        Graphics2D g2 = Theme.lisser(g);
        g2.setColor(alerte ? new Color(0x8A3A00) : new Color(0x262A3B));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.px(14), Theme.px(14));
        g2.setColor(new Color(255, 255, 255, 70)); // le détache du fond en mode sombre
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.px(14), Theme.px(14));
        g2.dispose();
    }
}
