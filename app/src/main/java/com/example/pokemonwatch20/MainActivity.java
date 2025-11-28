package com.example.pokemonwatch20;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class MainActivity extends AppCompatActivity {

    private EditText searchInput;
    private Button addButton, clearButton, clearAllButton;
    private ListView watchlistView;
    private ImageView pokemonImage;
    private TextView pokemonName, pokemonId, pokemonWeight, pokemonHeight;
    private TextView pokemonBaseXP, pokemonMove, pokemonAbility;
    private ArrayList<Pokemon> watchlist;
    private ArrayAdapter<Pokemon> adapter;
    private ExecutorService executorService;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
        initializeViews();
        watchlist = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, watchlist);
        watchlistView.setAdapter(adapter);
        setupListeners();
    }


    private void initializeViews() {
        searchInput = findViewById(R.id.searchInput);
        addButton = findViewById(R.id.addButton);
        clearButton = findViewById(R.id.clearButton);
        clearAllButton = findViewById(R.id.clearAllButton);
        watchlistView = findViewById(R.id.watchlistView);
        pokemonImage = findViewById(R.id.pokemonImage);
        pokemonName = findViewById(R.id.pokemonName);
        pokemonId = findViewById(R.id.pokemonId);
        pokemonWeight = findViewById(R.id.pokemonWeight);
        pokemonHeight = findViewById(R.id.pokemonHeight);
        pokemonBaseXP = findViewById(R.id.pokemonBaseXP);
        pokemonMove = findViewById(R.id.pokemonMove);
        pokemonAbility = findViewById(R.id.pokemonAbility);
    }


    private void setupListeners() {

        addButton.setOnClickListener(v -> {
            String input = searchInput.getText().toString().trim();
            if (validateInput(input)) {
                fetchPokemon(input.toLowerCase());
            }
        });


        clearButton.setOnClickListener(v -> {
            clearProfile();
            searchInput.setText("");
        });


        clearAllButton.setOnClickListener(v -> {
            watchlist.clear();
            adapter.notifyDataSetChanged();
            clearProfile();
        });

        watchlistView.setOnItemClickListener((parent, view, position, id) -> {
            Pokemon selectedPokemon = watchlist.get(position);
            displayPokemonProfile(selectedPokemon);
        });
    }


    private boolean validateInput(String input) {
        if (input.isEmpty()) {
            Toast.makeText(this, "Please enter a Pokemon name or ID", Toast.LENGTH_SHORT).show();
            return false;
        }


        String invalidChars = "%&*(@)!;:<>";
        for (char c : invalidChars.toCharArray()) {
            if (input.indexOf(c) != -1) {
                Toast.makeText(this, "Invalid Pokemon name or ID", Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        try {
            int numericId = Integer.parseInt(input);
            if (numericId < 0 || numericId > 1010) {
                Toast.makeText(this, "Invalid Pokemon ID (must be between 0-1010)", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
        }

        return true;
    }

    private void fetchPokemon(String nameOrId) {
        executorService.execute(() -> {
            try {
                String apiUrl = "https://pokeapi.co/api/v2/pokemon/" + nameOrId;
                URL url = new URL(apiUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);

                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    JSONObject jsonResponse = new JSONObject(response.toString());
                    Pokemon pokemon = parsePokemonJson(jsonResponse);

                    mainHandler.post(() -> {
                        addToWatchlist(pokemon);
                        displayPokemonProfile(pokemon);
                    });
                } else {
                    mainHandler.post(() ->
                            Toast.makeText(this, "Invalid Pokemon name or ID", Toast.LENGTH_SHORT).show()
                    );
                }

                connection.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() ->
                        Toast.makeText(this, "Error fetching Pokemon data", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    private Pokemon parsePokemonJson(JSONObject json) throws Exception {
        String name = json.getString("name");
        name = name.substring(0, 1).toUpperCase() + name.substring(1); // Capitalize
        int id = json.getInt("id");
        int weight = json.getInt("weight");
        int height = json.getInt("height");
        int baseExperience = json.optInt("base_experience", 0);

        String move = "None";
        JSONArray moves = json.getJSONArray("moves");
        if (moves.length() > 0) {
            move = moves.getJSONObject(0).getJSONObject("move").getString("name");
            move = move.replace("-", " ");
            move = capitalizeWords(move);
        }

        String ability = "None";
        JSONArray abilities = json.getJSONArray("abilities");
        if (abilities.length() > 0) {
            ability = abilities.getJSONObject(0).getJSONObject("ability").getString("name");
            ability = ability.replace("-", " ");
            ability = capitalizeWords(ability);
        }

        String imageUrl = json.getJSONObject("sprites").optString("front_default", "");
        return new Pokemon(name, id, weight, height, baseExperience, move, ability, imageUrl);
    }


    private String capitalizeWords(String str)
    {
        String[] words = str.split(" ");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (word.length() > 0) {
                result.append(word.substring(0, 1).toUpperCase())
                        .append(word.substring(1))
                        .append(" ");
            }
        }

        return result.toString().trim();
    }

    private void addToWatchlist(Pokemon pokemon) {
        boolean alreadyExists = false;
        for (Pokemon p : watchlist) {
            if (p.getId() == pokemon.getId()) {
                alreadyExists = true;
                break;
            }
        }

        if (!alreadyExists) {
            watchlist.add(pokemon);
            adapter.notifyDataSetChanged();
        }
    }

    private void displayPokemonProfile(Pokemon pokemon) {
        pokemonName.setText(pokemon.getName());
        pokemonId.setText("Pokedex ID: #" + pokemon.getId());
        pokemonWeight.setText("Weight: " + pokemon.getWeight() + " hectograms");
        pokemonHeight.setText("Height: " + pokemon.getHeight() + " decimeters");
        pokemonBaseXP.setText("Base XP: " + pokemon.getBaseExperience());
        pokemonMove.setText("Move: " + pokemon.getMove());
        pokemonAbility.setText("Ability: " + pokemon.getAbility());
        loadImage(pokemon.getImageUrl());
    }


    private void loadImage(String imageUrl)
    {
        if (imageUrl == null || imageUrl.isEmpty())
        {
            pokemonImage.setImageResource(android.R.color.transparent);
            return;
        }

        executorService.execute(() ->
        {
            try
            {
                URL url = new URL(imageUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setDoInput(true);
                connection.connect();

                InputStream input = connection.getInputStream();
                Bitmap bitmap = BitmapFactory.decodeStream(input);

                mainHandler.post(() -> pokemonImage.setImageBitmap(bitmap));

                connection.disconnect();
            } catch (Exception e)
            {
                e.printStackTrace();
                mainHandler.post(() ->
                        pokemonImage.setImageResource(android.R.color.transparent)
                );
            }
        });
    }

    private void clearProfile()
    {
        pokemonName.setText("");
        pokemonId.setText("");
        pokemonWeight.setText("");
        pokemonHeight.setText("");
        pokemonBaseXP.setText("");
        pokemonMove.setText("");
        pokemonAbility.setText("");
        pokemonImage.setImageResource(android.R.color.transparent);
    }

    @Override
    protected void onDestroy()
    {
        super.onDestroy();
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}