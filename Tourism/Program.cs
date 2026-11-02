using System.Text.Json.Serialization;
using Tourism.Data;
using Tourism.Repositories;
using Tourism.Services;

namespace Tourism
{
    public class Program
    {
        public static void Main(string[] args)
        {
            var builder = WebApplication.CreateBuilder(args);

            builder.Services.AddControllers()
                .AddJsonOptions(options =>
                {
                    options.JsonSerializerOptions.Converters.Add(new JsonStringEnumConverter());
                });
            builder.Services.AddOpenApi();

            builder.Services.AddSingleton<AtrakcjaRepository>();
            builder.Services.AddSingleton<OfertaRepository>();
            builder.Services.AddSingleton<RelacjaService>();
            builder.Services.AddSingleton<AtrakcjaService>();
            builder.Services.AddSingleton<OfertaService>();
            builder.Services.AddSingleton<DanePoczatkowe>();

            var app = builder.Build();

            if (app.Environment.IsDevelopment())
            {
                app.MapOpenApi();
            }

            app.UseHttpsRedirection();

            app.UseAuthorization();

            app.MapControllers();

            app.Services.GetRequiredService<DanePoczatkowe>().Zaladuj();

            app.Run();
        }
    }
}
