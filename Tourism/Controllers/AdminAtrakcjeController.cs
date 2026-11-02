using Microsoft.AspNetCore.Mvc;
using Tourism.Models;
using Tourism.Services;

namespace Tourism.Controllers;

[ApiController]
[Route("admin/atrakcje")]
public class AdminAtrakcjeController : ControllerBase
{
    private readonly AtrakcjaService _atrakcje;

    public AdminAtrakcjeController(AtrakcjaService atrakcje)
    {
        _atrakcje = atrakcje;
    }

    [HttpGet]
    public ActionResult<List<Atrakcja>> Lista() => _atrakcje.Lista();

    [HttpGet("{id:int}")]
    public ActionResult<Atrakcja> Szczegoly(int id)
    {
        var atrakcja = _atrakcje.Znajdz(id);
        return atrakcja is null
            ? NotFound(Wynik.Brak("Nie znaleziono atrakcji."))
            : Ok(atrakcja);
    }

    [HttpPost]
    public ActionResult<Wynik<Atrakcja>> Dodaj(AtrakcjaZapis zapis)
    {
        var wynik = _atrakcje.Dodaj(zapis);
        if (!wynik.Ok)
            return BadRequest(wynik);

        return CreatedAtAction(nameof(Szczegoly), new { id = wynik.Dane!.Id }, wynik);
    }

    [HttpPut("{id:int}")]
    public ActionResult<Wynik<Atrakcja>> Edytuj(int id, AtrakcjaZapis zapis)
    {
        var wynik = _atrakcje.Edytuj(id, zapis);
        if (wynik.NieZnaleziono)
            return NotFound(wynik);
        if (!wynik.Ok)
            return BadRequest(wynik);

        return Ok(wynik);
    }

    [HttpDelete("{id:int}")]
    public ActionResult<Wynik> Usun(int id)
    {
        var wynik = _atrakcje.Usun(id);
        if (wynik.NieZnaleziono)
            return NotFound(wynik);
        if (!wynik.Ok)
            return BadRequest(wynik);

        return Ok(wynik);
    }
}
