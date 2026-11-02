using Tourism.Models;
using Tourism.Repositories;

namespace Tourism.Services;

public class OfertaService
{
    private readonly OfertaRepository _repozytorium;
    private readonly RelacjaService _relacje;

    public OfertaService(OfertaRepository repozytorium, RelacjaService relacje)
    {
        _repozytorium = repozytorium;
        _relacje = relacje;
    }

    public List<Oferta> Wszystkie() => _repozytorium.Wszystkie();

    public WidokOferty? Rozwin(int id) => _relacje.Rozwin(id);

    public WidokPlaski? Splaszcz(int id) => _relacje.Splaszcz(id);

    public Wynik<Oferta> Dodaj(Oferta dane)
    {
        if (string.IsNullOrWhiteSpace(dane.Nazwa))
            return Wynik<Oferta>.Blad("Nazwa jest wymagana.");

        var elementy = dane.Elementy ?? [];
        var blad = _relacje.SprawdzSpojnosc(elementy);
        if (blad is not null)
            return Wynik<Oferta>.Blad(blad);

        var oferta = _repozytorium.Dodaj(new Oferta
        {
            Nazwa = dane.Nazwa.Trim(),
            Opis = (dane.Opis ?? "").Trim(),
            Elementy = elementy.Select(element => new ElementRef { Typ = element.Typ, Id = element.Id }).ToList()
        });

        return Wynik<Oferta>.Sukces(oferta, "Oferta została dodana.");
    }
}
