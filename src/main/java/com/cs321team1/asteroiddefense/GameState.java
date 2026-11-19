package com.cs321team1.asteroiddefense;

/** States managed by {@link PlayGame} to control gameplay and screen
 * navigation. */
public enum GameState {
    /** State where the {@link MenuPanel main menu} is displayed and the player
     * can enter their name, reset the leaderboard, or start the game. */
    MENU,
    /** State where the game is currently being played. */
    PLAYING,
    /** State where the game is paused. */
    PAUSED,
    /** State where the game is over and the player can return to
     * {@link #MENU} or view {@link #LEADERBOARD}. */
    GAME_OVER,
    /** State where the leaderboard is displayed and the player can return to
     * {@link #GAME_OVER}. */
    LEADERBOARD;

    /**
     * Returns the state's name, except {@link #PAUSED} uses the name of
     * {@link #PLAYING} because both states share the same screen.
     * @return string with state name
     */
    public String card() {
        return (this == PAUSED ? PLAYING : this).name();
    }

    /**
     * Checks whether the state is {@link #PLAYING} or {@link #PAUSED}.
     * @return {@code true} if the state is a gameplay state, {@code false} otherwise
     */
    public boolean isGameplay() {
        return this == PLAYING || this == PAUSED;
    }
}
