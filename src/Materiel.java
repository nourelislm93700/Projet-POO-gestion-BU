public abstract class Materiel 
{
    private int id;
    private boolean enPanne ;
    public Materiel (boolean enPanne)
    {
        this.enPanne = enPanne;
    }
    public boolean getEtat ()
    {
        return this.enPanne;
    }
    public void setEtat ( boolean enPanne)
    {
        this.enPanne = enPanne;
    }
    public int getId ()
    {
        return this.id;
    }
    public void setId (int id)
    {
        this.id = id;
    }
}
