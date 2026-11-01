package com.cs321team1.asteroiddefense;

/** States managed by {@link PlayGame} to control gameplay and screen navigation. */
public enum GameState {
    /** The main menu is displayed. */
    MENU,
    /** A gameplay round is active. */
    PLAYING,
    /** The gameplay screen is displayed with game updates paused. */
    PAUSED,
    /** The game-over screen displays the completed round's score. */
    GAME_OVER,
}
