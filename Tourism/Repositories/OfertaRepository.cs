using Tourism.Models;

namespace Tourism.Repositories;

public class OfertaRepository
{
    private readonly Dictionary<int, Oferta> _oferty = new();
    private int _nastepneId = 1;

    public Oferta Dodaj(Oferta oferta)
    {
        var zapis = Kopia(oferta);
        zapis.Id = _nastepneId++;
        _oferty[zapis.Id] = zapis;
        return Kopia(zapis);
    }

    public Oferta? Znajdz(int id) =>
        _oferty.TryGetValue(id, out var oferta) ? Kopia(oferta) : null;

    public List<Oferta> Wszystkie() =>
        _oferty.Values.Select(Kopia).OrderBy(oferta => oferta.Id).ToList();

    private static Oferta Kopia(Oferta oferta) => new()
    {
        Id = oferta.Id,
        Nazwa = oferta.Nazwa,
        Opis = oferta.Opis,
        Elementy = (oferta.Elementy ?? [])
            .Select(element => new ElementRef { Typ = element.Typ, Id = element.Id })
            .ToList()
    };
}
