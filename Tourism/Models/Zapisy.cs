namespace Tourism.Models;

public class AtrakcjaZapis
{
    public string Nazwa { get; set; } = "";
    public string Opis { get; set; } = "";
    public DateTime DataRozpoczecia { get; set; }
    public TimeSpan CzasTrwania { get; set; }
    public int WolneMiejsca { get; set; }
    public List<string> Tagi { get; set; } = [];
}

public class OfertaZapis
{
    public string Nazwa { get; set; } = "";
    public string Opis { get; set; } = "";
    public List<ElementRef> Elementy { get; set; } = [];
}
