public abstract class Document 
{
    private int id;
    private String titre;
    private String auteur;
    private String genre = "";
    public Document (String titre , String auteur )
    {
        this.titre = titre;
        this.auteur = auteur;
    }
    public String getTitre ()
    {
        return this.titre;
    }

    public void setTitre(String titre)
    {
        this.titre = titre;
    }
    public String getAuteur ()
    {
        return this.auteur;
    }

    public void setAuteur( String auteur)
    {
        this.auteur = auteur;
    }
    public int getId ()
    {
        return this.id;
    }
    public void setId (int id)
    {
        this.id = id;
    }

    public String getGenre ()
    {
        return this.genre;
    }

    public void setGenre (String genre)
    {
        this.genre = genre;
    }

    @Override
    public String toString ()
    {
        return getTitre() + " (" + getAuteur() + ")";
    }
}
