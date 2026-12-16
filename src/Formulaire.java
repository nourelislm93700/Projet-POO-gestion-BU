import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;

/** Fenêtre de saisie : des champs, un message d'erreur et deux boutons. */
public class Formulaire extends JDialog
{
    private static final long serialVersionUID = 1L;

    private final JPanel champs = new JPanel(new GridBagLayout());
    private final JLabel erreur = Ui.texte(" ", Font.PLAIN, 0, Theme.orange);
    private final JButton valider;
    private int ligne = 0;

    public interface Validation
    {
        void faire () throws Refus;
    }

    public Formulaire (Component parent, String titre, String bouton, Validation validation)
    {
        super(javax.swing.SwingUtilities.getWindowAncestor(parent), titre, ModalityType.APPLICATION_MODAL);
        valider = Ui.boutonPrincipal(bouton, null, () -> {
            try
            {
                validation.faire();
                dispose();
            }
            catch (Refus ex)
            {
                erreur.setText(ex.getMessage());
                erreur.setToolTipText(ex.getMessage());
            }
        });
        JPanel contenu = new JPanel(new BorderLayout(0, Theme.px(14)));
        contenu.setBorder(Ui.marge(20, 24, 20, 24));
        contenu.add(Ui.texte(titre, Font.BOLD, 6, Theme.texte), BorderLayout.NORTH);
        contenu.add(champs, BorderLayout.CENTER);
        JPanel bas = new JPanel(new BorderLayout(0, Theme.px(8)));
        bas.add(erreur, BorderLayout.NORTH);
        bas.add(Ui.rangee(FlowLayout.TRAILING, 8, Ui.bouton("Annuler", null, this::dispose), valider),
            BorderLayout.SOUTH);
        contenu.add(bas, BorderLayout.SOUTH);
        setContentPane(contenu);
        getRootPane().setDefaultButton(valider);
        Ui.raccourci(getRootPane(), JComponent.WHEN_IN_FOCUSED_WINDOW, "ESCAPE", this::dispose);
    }

    public JButton boutonValider ()
    {
        return valider;
    }

    public JTextField ajouterTexte (String nom, String valeur, String indication)
    {
        JTextField champ = Ui.champ(indication);
        champ.setText(valeur);
        champ.setColumns(28);
        ajouter(nom, champ);
        return champ;
    }

    public void ajouter (String nom, JComponent champ)
    {
        GridBagConstraints place = new GridBagConstraints();
        place.gridx = 0;
        place.weightx = 1;
        place.fill = GridBagConstraints.HORIZONTAL;
        place.gridy = ligne++;
        JLabel etiquette = Ui.texte(nom, Font.BOLD, 0, Theme.discret);
        etiquette.setLabelFor(champ);
        place.insets = new Insets(Theme.px(6), 0, Theme.px(4), 0);
        champs.add(etiquette, place);
        place.gridy = ligne++;
        place.insets = new Insets(0, 0, Theme.px(6), 0);
        champs.add(champ, place);
    }

    public void ajouterPanneau (JComponent panneau)
    {
        GridBagConstraints place = new GridBagConstraints();
        place.gridx = 0;
        place.gridy = ligne++;
        place.weightx = 1;
        place.weighty = 1;
        place.fill = GridBagConstraints.BOTH;
        champs.add(panneau, place);
    }

    /** Boutons dont un seul peut être choisi ; renvoie un tableau à interroger avec choisi(). */
    public JToggleButton[] ajouterChoix (String nom, int choisi, String... options)
    {
        JToggleButton[] boutons = new JToggleButton[options.length];
        ButtonGroup groupe = new ButtonGroup();
        for (int i = 0; i < options.length; i++)
        {
            boutons[i] = Ui.option(options[i], i == choisi);
            groupe.add(boutons[i]);
        }
        JPanel rangee = Ui.rangee(FlowLayout.LEADING, 6, boutons);
        ajouter(nom, rangee);
        return boutons;
    }

    public static int choisi (JToggleButton[] boutons)
    {
        for (int i = 0; i < boutons.length; i++)
        {
            if (boutons[i].isSelected())
            {
                return i;
            }
        }
        return -1;
    }

    public static String obligatoire (JTextField champ, String nom) throws Refus
    {
        String texte = champ.getText().trim();
        if (texte.isEmpty())
        {
            champ.requestFocusInWindow();
            throw new Refus("Remplissez le champ « " + nom + " ».");
        }
        return texte;
    }

    public void ouvrir ()
    {
        pack();
        setMinimumSize(new Dimension(Theme.px(440), getHeight()));
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }
}
