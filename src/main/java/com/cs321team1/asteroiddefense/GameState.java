package com.cs321team1.asteroiddefense;

/** States managed by {@link PlayGame} to control gameplay and screen navigation. */
public enum GameState {
    MENU,
    PLAYING,
    PAUSED,
    GAME_OVER,
    LEADERBOARD;

    /**
     * Returns the name of the card associated with the state.
     * @return
     */
    String card() {
        return (this == PAUSED ? PLAYING : this).name();
    }

    /**
     * Returns true if the state is a gameplay state.
     * @return true if the state is a gameplay state, false otherwise
     */
    boolean isGameplay() {
        return this == PLAYING || this == PAUSED;
    }
}
