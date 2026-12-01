package org.example.Rete;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.example.Modello.Pokemon;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class PokeApiClient {

    private static String BASE_URL = "https://pokeapi.co/api/v2/pokemon/";

    private final HttpClient client = HttpClient.newHttpClient();

    // Restituisce il Pokémon, oppure null se non esiste o c'è un problema di rete
    public Pokemon scarica(String input) {
        String richiesta = input.trim().toLowerCase();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + richiesta))
                .GET()
                .build();

        try {
            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return parseJson(response.body());
            }
            if (response.statusCode() == 404) {
                return null; // Pokémon inesistente
            }
            System.out.println("Risposta inattesa dal server: " + response.statusCode());

        } catch (IOException e) {
            System.out.println("Errore di rete: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return null;
    }

    //funzione che trasforta da json a classe pokemon
    private Pokemon parseJson(String body) {
        JsonObject json = JsonParser.parseString(body).getAsJsonObject();

        //prendo id e none del pokeon
        int id = json.get("id").getAsInt();
        String nome = json.get("name").getAsString();

        JsonArray types = json.getAsJsonArray("types");
        String tipo1 = null;
        String tipo2 = null;

        for (int i = 0; i < types.size(); i++) {
            JsonObject elemento = types.get(i).getAsJsonObject();
            int slot = elemento.get("slot").getAsInt();
            String nomeTipo = elemento.getAsJsonObject("type").get("name").getAsString();

            if (slot == 1) {
                tipo1 = nomeTipo;
            } else if (slot == 2) {
                tipo2 = nomeTipo;
            }
        }

        return new Pokemon(id, nome, tipo1, tipo2);
    }
}