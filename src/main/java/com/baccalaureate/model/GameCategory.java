package com.baccalaureate.model;

public enum GameCategory {
    // Common categories for the game
    NAME("Name", "Person's name"),
    COUNTRY("Country", "Name of a country"),
    CITY("City", "Name of a city"),
    ANIMAL("Animal", "Animal name"),
    PLANT("Plant", "Plant or tree name"),
    PROFESSION("Profession", "Job or profession"),
    FRUIT_VEGETABLE("Fruit/Vegetable", "Name of a fruit or vegetable"),
    OBJECT("Object", "Everyday object"),
    COLOR("Color", "Name of a color"),
    MOVIE("Movie", "Movie title"),
    BOOK("Book", "Book title"),
    SONG("Song", "Song title");

    private final String displayName;
    private final String description;

    GameCategory(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public static GameCategory[] getDefaultCategories() {
        return new GameCategory[]{
            NAME,
            COUNTRY,
            CITY,
            ANIMAL,
            PLANT,
            PROFESSION,
            FRUIT_VEGETABLE,
            OBJECT
        };
    }
}
