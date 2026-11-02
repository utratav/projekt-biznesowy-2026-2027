using Microsoft.AspNetCore.Mvc;
using Tourism.Models;
using Tourism.Services;

namespace Tourism.Controllers;

[ApiController]
[Route("user/oferty")]
public class UserOfertyController : ControllerBase
{
    private readonly OfertaService _oferty;

    public UserOfertyController(OfertaService oferty)
    {
        _oferty = oferty;
    }

    [HttpGet]
    public ActionResult<List<PodsumowanieOferty>> Lista([FromQuery] string? tag) => _oferty.Podsumowania(tag);

    [HttpGet("{id:int}")]
    public ActionResult<WidokOferty> Drzewo(int id)
    {
        var widok = _oferty.Rozwin(id);
        return widok is null
            ? NotFound(Wynik.Brak("Nie znaleziono oferty."))
            : Ok(widok);
    }

    [HttpGet("{id:int}/lista")]
    public ActionResult<WidokPlaski> ListaPlaska(int id)
    {
        var widok = _oferty.Splaszcz(id);
        return widok is null
            ? NotFound(Wynik.Brak("Nie znaleziono oferty."))
            : Ok(widok);
    }
}
