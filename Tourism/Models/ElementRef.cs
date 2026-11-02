namespace Tourism.Models;

public enum TypElementu
{
    Atrakcja,
    Oferta
}

public class ElementRef
{
    public TypElementu Typ { get; set; }
    public int Id { get; set; }
}
