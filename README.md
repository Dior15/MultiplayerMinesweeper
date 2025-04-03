# Multiplayer Minesweeper
Multiplayer Minesweeper is a competitive minesweeper experience. You can face off against a friend or an opponent online to test
your logic skills and reflexes. 

## Information
This project makes use of servers to connect two players to the game. Once two players are connected, duplicate versions of the
game appear; the mine configuration is exactly the same between the two. Players can then race to complete the board, while not
clicking on more than 3 bombs. If a player loses all their lives by clicking 3 bombs, the other player wins. On the other hand,
if a player manages to complete the board before the other, that player will win. 

## How to run
The instructions for this program are as follows:

Firstly, ensure that you have Java, as well as either an IDE of your choice or a terminal.

Next, you need to clone Multiplayer Minesweeper repository onto your local machine through the following command:
```
git clone https://github.com/OntarioTech-CS-program/w25-csci2020u-finalproject-w25-team30.git 
```

After opening up the repository on your IDE or terminal, there are 2 ways to go about running this:

### Manual Run
Navigate to the "Server" directory using the following relative path:

```
src/main/java/org.example/Server/Server.java
```

Run the `Server.java` file, either directly through the IDE or through terminal commands.

Afterwards, navigate to the "Client" directory using the following relative path:

```
../Client
```

Run the `Main.java` file, either directly through the IDE or through terminal commands.

### README.md Run
Assuming that you have this README.md open using an IDE such as IntelliJ or VSCode, you can click the following play buttons in sequence:

`Server`

`Player 1`

`Player 2`

You can then follow the instructions below to set up your game.

## How to set up a game

Upon successful build completion, you will see the following screen:

```put image here```

From this screen, you can:

### Create A Game
To create a game, input the game name in the first field, the dimensions of the boards in the second (e.g. 15 generates 15x15 boards),
and the game difficulty from the dropdown, which directly controls the amount of mines spread onto the boards.

Upon entering your parameters, you will be given a detail screen, from which you can see the Game ID, Game Name, and Game Difficulty.
To match with a known opponent, simply send them the Game ID, with which they can directly join your game.

If you wish to cancel the game, however, simply click the Cancel Game button to destroy the game.

### Join A Random Game
To join a random game, simply click the button and wait; the server will automatically match you with an available waiting player, or
place you in a queue if none are available.

### Join A Game By ID
To join a game by ID, enter a game ID that your opponent sends you; the server will connect you directly.

## How to play
The basic logic does not differ from other minesweeper games; thus the pertinent strategies can be found in any minesweeper tutorial,
such as [this one](https://minesweepergame.com/strategy/how-to-play-minesweeper.php).

The gameplay flow, however, is more competitive than usual; rather than racing the clock, you are racing your opponent. There are two
ways to win:

**Win the game fast:** Simply clear the board faster than your opponent while avoiding the mines, and you will win!

**Other player loses lives:** To improve the longevity of the experience, instead of ending the game whenever a player clicks a bomb, 
there is instead a life system; 3 bombs and the game ends. If the opponent clicks 3 bombs, the player wins by default.

## Video Demo
