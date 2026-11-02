using Microsoft.AspNetCore.Mvc;
using Tourism.Models;
using Tourism.Services;

namespace Tourism.Controllers;

[ApiController]
[Route("user/atrakcje")]
public class UserAtrakcjeController : ControllerBase
{
    private readonly AtrakcjaService _atrakcje;

    public UserAtrakcjeController(AtrakcjaService atrakcje)
    {
        _atrakcje = atrakcje;
    }

    [HttpGet]
    public ActionResult<List<Atrakcja>> Lista([FromQuery] string? tag) => _atrakcje.Lista(tag);

    [HttpGet("{id:int}")]
    public ActionResult<Atrakcja> Szczegoly(int id)
    {
        var atrakcja = _atrakcje.Znajdz(id);
        return atrakcja is null
            ? NotFound(Wynik.Brak("Nie znaleziono atrakcji."))
            : Ok(atrakcja);
    }
}
