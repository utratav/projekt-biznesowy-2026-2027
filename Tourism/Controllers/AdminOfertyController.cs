using Microsoft.AspNetCore.Mvc;
using Tourism.Models;
using Tourism.Services;

namespace Tourism.Controllers;

[ApiController]
[Route("admin/oferty")]
public class AdminOfertyController : ControllerBase
{
    private readonly OfertaService _oferty;

    public AdminOfertyController(OfertaService oferty)
    {
        _oferty = oferty;
    }

    [HttpGet]
    public ActionResult<List<Oferta>> Lista() => _oferty.Lista();

    [HttpGet("{id:int}")]
    public ActionResult<Oferta> Szczegoly(int id)
    {
        var oferta = _oferty.Znajdz(id);
        return oferta is null
            ? NotFound(Wynik.Brak("Nie znaleziono oferty."))
            : Ok(oferta);
    }

    [HttpPost]
    public ActionResult<Wynik<Oferta>> Dodaj(OfertaZapis zapis)
    {
        var wynik = _oferty.Dodaj(zapis);
        if (!wynik.Ok)
            return BadRequest(wynik);

        return CreatedAtAction(nameof(Szczegoly), new { id = wynik.Dane!.Id }, wynik);
    }

    [HttpPut("{id:int}")]
    public ActionResult<Wynik<Oferta>> Edytuj(int id, OfertaZapis zapis)
    {
        var wynik = _oferty.Edytuj(id, zapis);
        if (wynik.NieZnaleziono)
            return NotFound(wynik);
        if (!wynik.Ok)
            return BadRequest(wynik);

        return Ok(wynik);
    }

    [HttpDelete("{id:int}")]
    public ActionResult<Wynik> Usun(int id)
    {
        var wynik = _oferty.Usun(id);
        if (wynik.NieZnaleziono)
            return NotFound(wynik);
        if (!wynik.Ok)
            return BadRequest(wynik);

        return Ok(wynik);
    }
}
