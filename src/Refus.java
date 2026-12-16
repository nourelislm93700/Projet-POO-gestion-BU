/** Une opération impossible ; le message est écrit pour être montré tel quel à l'utilisateur. */
public class Refus extends Exception
{
    private static final long serialVersionUID = 1L;

    public Refus (String message)
    {
        super(message);
    }
}
