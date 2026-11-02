using Tourism.Data;
using Tourism.Repositories;
using Tourism.Services;

namespace Tourism
{
    public class Program
    {
        public static void Main()
        {
            Console.InputEncoding = System.Text.Encoding.UTF8;
            Console.OutputEncoding = System.Text.Encoding.UTF8;

            var repozytoriumAtrakcji = new AtrakcjaRepository();
            var repozytoriumOfert = new OfertaRepository();
            var relacje = new RelacjaService(repozytoriumAtrakcji, repozytoriumOfert);
            var atrakcje = new AtrakcjaService(repozytoriumAtrakcji, relacje);
            var oferty = new OfertaService(repozytoriumOfert, relacje);

            new DanePoczatkowe(atrakcje, oferty).Zaladuj();
            new MenuAplikacji(atrakcje, oferty).Uruchom();
        }
    }
}
