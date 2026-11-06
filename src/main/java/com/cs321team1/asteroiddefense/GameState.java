package com.cs321team1.asteroiddefense;

/** States managed by {@link PlayGame} to control gameplay and screen navigation. */
public enum GameState {
    MENU,
    PLAYING,
    PAUSED,
    GAME_OVER,
    LEADERBOARD;

    String card() {
        return (this == PAUSED ? PLAYING : this).name();
    }

    boolean isGameplay() {
        return this == PLAYING || this == PAUSED;
    }
}
