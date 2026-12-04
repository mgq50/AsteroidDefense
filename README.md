# CS321 Project: Team 1

This is our game Asteroid Defense for the project in CS 321. The game is a 
simple 2D shooter where the player controls a spaceship and must defend against 
incoming asteroids. The player can move the spaceship left and right and shoot 
projectiles to destroy the asteroids before they reach the bottom of the screen.

## Getting Started
To get started with the project, follow these steps:
1. Open the `target` folder and double-click AsteroidDefense-1.0-SNAPSHOT.jar

**Note** If your system does not launch the game with a double-click, you can 
also run the game from the command line using the following commands.

For Windows:
```
cd %USERPROFILE%\Downloads\CS321-Project\target
java -jar AsteroidDefense-1.0-SNAPSHOT.jar
```

For Unix:
```
cd ~/Downloads/CS321-Project/target
java -jar AsteroidDefense-1.0-SNAPSHOT.jar
```

2. The game will launch in a new window. Use the left and right arrow keys or A 
and D to move the spaceship and the spacebar to shoot projectiles.

3. The game will continue until the player loses all their lives. The score will
be displayed on the screen, and the player can try to beat their high score by 
clicking New Game or check the current leaderboard by clicking Leaderboard. To 
reset the leaderboard, restart the program and select "Reset Leaderboard" button
and confirm the reset in the dialog box.

## Opening javadocs
To open the javadocs, navigate to the `target/reports/apidocs` folder and 
double-click `index.html`.

## Advanced
To generate a JAR file:
```mvn package```

This assumes you have Maven and JDK 25 installed on your computer.

To generate javadocs:
```mvn javadoc:javadoc```
