namespace Tourism.Models;

public class Oferta
{
    public int Id { get; set; }
    public string Nazwa { get; set; } = "";
    public string Opis { get; set; } = "";
    public List<ElementRef> Elementy { get; set; } = [];
}
