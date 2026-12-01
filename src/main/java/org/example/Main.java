package org.example;

import org.example.Modello.Pokemon;
import org.example.Persistenza.DBManager;
import org.example.Rete.PokeApiClient;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        DBManager db = DBManager.GetDB();
        PokeApiClient api = new PokeApiClient();
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Pokédex === Inserisci nome o id del pokemon e ti ritornerò le sue informazioni principali (scrivi 'esci' per uscire)");

        while (true) {
            System.out.print("\nNome o id del Pokémon: ");
            String input = sc.nextLine().trim().toLowerCase();

            if (input.equals("esci")) {
                break;
            }
            if (input.isEmpty()) {
                System.out.println("Inserisci un nome o un id.");
                continue;
            }

            // 1. cerco nel DB locale
            Pokemon p = db.cerca(input);

            if (p == null)  {
                p = api.scarica(input); //se on l'ha trovato allora lo scarico

                if (p != null) {
                    // se esiste lo salvo per le prossime volte
                    db.salva(p);
                }
            }

            // stampo i dati o l'eventiale messaggio di errore
            if (p == null) {
                System.out.println("Pokémon non trovato.");
            } else {
                System.out.println(p);
            }
        }

        System.out.println("Arrivederci!!");
    }
}