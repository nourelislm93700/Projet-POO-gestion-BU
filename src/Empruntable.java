public interface Empruntable 
{
    public boolean getDisponibilite();
    public void setDisponibilite(boolean disponible);

    // Le code est le même pour les livres et les ordinateurs, il est donc écrit une seule fois ici
    public default boolean estDisponible()
    {
        return getDisponibilite();
    }
    public default void emprunter()
    {
        setDisponibilite(false);
    }
    public default void rendre()
    {
        setDisponibilite(true);
    }
}
