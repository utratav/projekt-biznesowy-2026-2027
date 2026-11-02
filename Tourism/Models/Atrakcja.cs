namespace Tourism.Models;

public class Atrakcja
{
    public int Id { get; set; }
    public string Nazwa { get; set; } = "";
    public string Opis { get; set; } = "";
    public DateTime DataRozpoczecia { get; set; }
    public TimeSpan CzasTrwania { get; set; }
    public int WolneMiejsca { get; set; }
    public List<string> Tagi { get; set; } = [];

    public DateTime Koniec => DataRozpoczecia + CzasTrwania;
}
