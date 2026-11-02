using Tourism.Models;

namespace Tourism.Repositories;

public class OfertaRepository
{
    private readonly Dictionary<int, Oferta> _oferty = new();
    private readonly object _blokada = new();
    private int _nastepneId = 1;

    public Oferta Dodaj(Oferta oferta)
    {
        lock (_blokada)
        {
            var zapis = Kopia(oferta);
            zapis.Id = _nastepneId++;
            _oferty[zapis.Id] = zapis;
            return Kopia(zapis);
        }
    }

    public Oferta? Zaktualizuj(Oferta oferta)
    {
        lock (_blokada)
        {
            if (!_oferty.ContainsKey(oferta.Id))
                return null;

            var zapis = Kopia(oferta);
            _oferty[zapis.Id] = zapis;
            return Kopia(zapis);
        }
    }

    public bool Usun(int id)
    {
        lock (_blokada)
        {
            return _oferty.Remove(id);
        }
    }

    public Oferta? Znajdz(int id)
    {
        lock (_blokada)
        {
            return _oferty.TryGetValue(id, out var oferta) ? Kopia(oferta) : null;
        }
    }

    public List<Oferta> Wszystkie()
    {
        lock (_blokada)
        {
            return _oferty.Values.Select(Kopia).OrderBy(o => o.Id).ToList();
        }
    }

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
