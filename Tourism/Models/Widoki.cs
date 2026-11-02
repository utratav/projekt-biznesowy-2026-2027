namespace Tourism.Models;

public class WidokOferty
{
    public string Nazwa { get; set; } = "";
    public List<Atrakcja> Atrakcje { get; set; } = [];
    public List<WidokOferty> Podoferty { get; set; } = [];
}

public class WidokPlaski
{
    public List<string> Tagi { get; set; } = [];
    public List<Atrakcja> Atrakcje { get; set; } = [];
}
