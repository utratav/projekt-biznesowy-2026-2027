using Tourism.Models;

namespace Tourism.Repositories;

public class AtrakcjaRepository
{
    private readonly Dictionary<int, Atrakcja> _atrakcje = new();
    private readonly object _blokada = new();
    private int _nastepneId = 1;

    public Atrakcja Dodaj(Atrakcja atrakcja)
    {
        lock (_blokada)
        {
            var zapis = Kopia(atrakcja);
            zapis.Id = _nastepneId++;
            _atrakcje[zapis.Id] = zapis;
            return Kopia(zapis);
        }
    }

    public Atrakcja? Zaktualizuj(Atrakcja atrakcja)
    {
        lock (_blokada)
        {
            if (!_atrakcje.ContainsKey(atrakcja.Id))
                return null;

            var zapis = Kopia(atrakcja);
            _atrakcje[zapis.Id] = zapis;
            return Kopia(zapis);
        }
    }

    public bool Usun(int id)
    {
        lock (_blokada)
        {
            return _atrakcje.Remove(id);
        }
    }

    public Atrakcja? Znajdz(int id)
    {
        lock (_blokada)
        {
            return _atrakcje.TryGetValue(id, out var atrakcja) ? Kopia(atrakcja) : null;
        }
    }

    public List<Atrakcja> Wszystkie()
    {
        lock (_blokada)
        {
            return _atrakcje.Values.Select(Kopia).OrderBy(a => a.Id).ToList();
        }
    }

    private static Atrakcja Kopia(Atrakcja atrakcja) => new()
    {
        Id = atrakcja.Id,
        Nazwa = atrakcja.Nazwa,
        Opis = atrakcja.Opis,
        DataRozpoczecia = atrakcja.DataRozpoczecia,
        CzasTrwania = atrakcja.CzasTrwania,
        WolneMiejsca = atrakcja.WolneMiejsca,
        Tagi = atrakcja.Tagi?.ToList() ?? []
    };
}
