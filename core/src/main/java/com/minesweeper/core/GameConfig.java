package com.minesweeper.core;

public record GameConfig(
    Difficulty difficulty,
    FieldType fieldType,
    int width,
    int height,
    int rows,
    int cols,
    int siteCount,
    int mineCount
) {

    public static GameConfig create(Difficulty difficulty, FieldType fieldType) {
        return switch (difficulty) {
            case BEGINNER -> switch (fieldType) {
                case VORONOI -> new GameConfig(difficulty, fieldType, 800, 600, 0, 0, 30, 5);
                case SQUARE  -> new GameConfig(difficulty, fieldType, 0, 0, 8, 8, 0, 10);
            };
            case INTERMEDIATE -> switch (fieldType) {
                case VORONOI -> new GameConfig(difficulty, fieldType, 800, 600, 0, 0, 60, 10);
                case SQUARE  -> new GameConfig(difficulty, fieldType, 0, 0, 16, 16, 0, 40);
            };
            case EXPERT -> switch (fieldType) {
                case VORONOI -> new GameConfig(difficulty, fieldType, 1000, 700, 0, 0, 120, 25);
                case SQUARE  -> new GameConfig(difficulty, fieldType, 0, 0, 30, 16, 0, 99);
            };
        };
    }
}