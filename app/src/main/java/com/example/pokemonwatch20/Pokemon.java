package com.example.pokemonwatch20;


public class Pokemon {
    private String name;
    private int id;
    private int weight;
    private int height;
    private int baseExperience;
    private String move;
    private String ability;
    private String imageUrl;


    public Pokemon(String name, int id, int weight, int height, int baseExperience,
                   String move, String ability, String imageUrl)
    {
        this.name = name;
        this.id = id;
        this.weight = weight;
        this.height = height;
        this.baseExperience = baseExperience;
        this.move = move;
        this.ability = ability;
        this.imageUrl = imageUrl;
    }

    // Getters
    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public int getWeight() {
        return weight;
    }

    public int getHeight() {
        return height;
    }

    public int getBaseExperience() {
        return baseExperience;
    }

    public String getMove() {
        return move;
    }

    public String getAbility() {
        return ability;
    }

    public String getImageUrl() {
        return imageUrl;
    }


    @Override
    public String toString() {
        return "#" + id + " - " + name;
    }
}