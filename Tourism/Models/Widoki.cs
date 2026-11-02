namespace Tourism.Models;

public class WidokOferty
{
    public int Id { get; set; }
    public string Nazwa { get; set; } = "";
    public string Opis { get; set; } = "";
    public List<string> Tagi { get; set; } = [];
    public List<Atrakcja> Atrakcje { get; set; } = [];
    public List<WidokOferty> Podoferty { get; set; } = [];
}

public class WidokPlaski
{
    public int Id { get; set; }
    public string Nazwa { get; set; } = "";
    public string Opis { get; set; } = "";
    public List<string> Tagi { get; set; } = [];
    public List<Atrakcja> Atrakcje { get; set; } = [];
}

public class PodsumowanieOferty
{
    public int Id { get; set; }
    public string Nazwa { get; set; } = "";
    public string Opis { get; set; } = "";
    public List<string> Tagi { get; set; } = [];
    public int LiczbaAtrakcji { get; set; }
}
