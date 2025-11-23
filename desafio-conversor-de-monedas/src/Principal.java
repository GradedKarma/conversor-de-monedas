import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

public class Principal {
    private static final String API_KEY = "596de4bfd4992a95f0e8e615";
    private static final String BASE_URL = "https://v6.exchangerate-api.com/v6/";
    private static final HttpClient client = HttpClient.newHttpClient();
    private static final Gson gson = new Gson();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean continuar = true;

        while (continuar) {
            mostrarMenu();
            int opcion = leerOpcion();

            if (opcion == 9) {
                System.out.println("\n¡Gracias por usar el Conversor de Moneda! ¡Hasta pronto!");
                continuar = false;
            } else if (opcion >= 1 && opcion <= 8) {
                realizarConversion(opcion);
            } else {
                System.out.println("Opción inválida. Por favor, intente nuevamente.");
            }
        }
        scanner.close();
    }

    private static void mostrarMenu() {
        System.out.println("""
                ═════════════════════════════════════════════════════════
                !Hola y bienvenido/a al Conversor de Moneda!
                
                1) Dólar estadounidense (USD) =>> Peso colombiano (COP)
                2) Peso colombiano (COP) =>> Dólar estadounidense (USD)
                3) Dólar estadounidense (USD) =>> Dólar jamaicano (JMD)
                4) Dólar jamaicano (JMD) =>> Dólar estadounidense (USD)
                5) Dólar estadounidense (USD) =>> Real brasileño (BRL)
                6) Real brasileño  (BRL) =>> Dólar estadounidense (USD)
                7) Dólar estadounidense (USD) =>> Peso argentino (ARS)
                8) Peso argentino (ARS) =>> Dólar estadounidense (USD)
                9) Salir
                Escoja una opción válida:
                ═════════════════════════════════════════════════════════
                """);
    }

    private static int leerOpcion() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void realizarConversion(int opcion) {
        String monedaOrigen = "";
        String monedaDestino = "";

        switch (opcion) {
            case 1: monedaOrigen = "USD"; monedaDestino = "COP"; break;
            case 2: monedaOrigen = "COP"; monedaDestino = "USD"; break;
            case 3: monedaOrigen = "USD"; monedaDestino = "JMD"; break;
            case 4: monedaOrigen = "JMD"; monedaDestino = "USD"; break;
            case 5: monedaOrigen = "USD"; monedaDestino = "BRL"; break;
            case 6: monedaOrigen = "BRL"; monedaDestino = "USD"; break;
            case 7: monedaOrigen = "USD"; monedaDestino = "ARS"; break;
            case 8: monedaOrigen = "ARS"; monedaDestino = "USD"; break;
        }

        System.out.print("\nIngrese la cantidad a convertir: ");
        double cantidad = leerCantidad();

        if (cantidad > 0) {
            convertirMoneda(monedaOrigen, monedaDestino, cantidad);
        } else {
            System.out.println("Cantidad inválida. Debe ser mayor a 0.");
        }
    }

    private static double leerCantidad() {
        try {
            return Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void convertirMoneda(String origen, String destino, double cantidad) {
        try {
            String url = BASE_URL + API_KEY + "/pair/" + origen + "/" + destino + "/" + cantidad;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                procesarRespuesta(response.body(), origen, destino, cantidad);
            } else {
                System.out.println("Error en la solicitud. Código: " + response.statusCode());
            }

        } catch (Exception e) {
            System.out.println("Error al realizar la conversión: " + e.getMessage());
        }
    }

    private static void procesarRespuesta(String jsonResponse, String origen,
                                          String destino, double cantidad) {
        JsonElement jsonElement = JsonParser.parseString(jsonResponse);
        JsonObject jsonObject = jsonElement.getAsJsonObject();

        String resultado = jsonObject.get("result").getAsString();

        if (resultado.equals("success")) {
            double tasaConversion = jsonObject.get("conversion_rate").getAsDouble();
            double resultadoConversion = jsonObject.get("conversion_result").getAsDouble();

            System.out.println("\n─────────────────────────────────────────");
            System.out.printf("Cantidad: %.2f %s%n", cantidad, origen);
            System.out.printf("Tasa de conversión: 1 %s = %.4f %s%n",
                    origen, tasaConversion, destino);
            System.out.printf("Resultado: %.2f %s = %.2f %s%n",
                    cantidad, origen, resultadoConversion, destino);
            System.out.println("─────────────────────────────────────────");
        } else {
            System.out.println("Error en la conversión.");
        }
    }
}