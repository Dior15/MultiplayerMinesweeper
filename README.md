
# Minesweeper Multiplayer
## Introduction
Multiplayer Minesweeper is a competitive multiplayer game where two players to race against each other to solve the same Minesweeper board. When playing, players see the same mine configuration, and they need to use logic to avoid mines and expose safe locations.  Players are able to left click to expose tiles, and right click to mark suspected mines. The goal is to reveal all the mines on the board in as little time as possible, revealing no more than three mines at a time. The first player to reveal all their mines wins, except if a player loses all their lives by blowing up three bombs or running out of their timed limit, the other player then wins. This fast-paced, one-on-one challenge mixes strategy, quick thinking, and reaction for a thrilling competitive experience.

## How to Run
To run this application on your computer, you will need to download the files onto your computer and run from there. Please follow these steps to run Minesweeper Multiplayer:

### Step 1
Make sure you have Java installed on your machine. We recommend a Java version greater than 23.0.0. Installation instructions for Java can be found [here](https://www.java.com/en/download/manual.jsp).

### Step 2
Clone the repository onto your local machine, you can do this by running: 
```
git clone https://github.com/OntarioTech-CS-program/w25-csci2020u-finalproject-w25-team30.git 
```

Navigate to this directory in your IDE of choice, we recommend IntelliJ, but anything works. Then, you need to first begin the server to communicate between multiple clients. You can do this by navigating to: 
```
src/main/java/org.example/Server/Server.java
```
then running Server.java in your IDE. You will know this is working when you see in the command line terminal:
```
Server started on port 5000
```

### Step 4
Once the server is online, you may now connect clients to the service. First, navigate to the directory 
```
src/main/java/org.example/Client/Main.java
```
Then, either run by pressing start in your IDE where it will run on localhost, or by running the command: 
```
java Main.java <SERVER_ADDRESS> <SERVER_PORT>
```
where `SERVER_ADDRESS` is the address of the server, and `SERVER_PORT` is the port where the server is running. 

Please note when `Main.java` is ran, you aren't immediately connected to the server, you only connect when you attempt to make a request like when creating a game or joining a game. Do not worry though, this is done automatically and requires no set up.

## Main Functionallities

![Main Menu](/images/menu.png)

When the client first accesses the site, you will see 3 main features.
- Create New Game
- Join Random Game
- Join Game by ID

### Create New Game
To create a new game that people can join to, you first need to create a new game. Simply fill in all the inputs for the create game section, and press `Create Game`
You need to fill out 
- Game Name
- Game Dimension (between 10 and 20)
- Move Time (greater than or equal to 0 seconds)
- Game Difficulty (Easy, Medium, Hard)
- Game Visibility (Public, Private)

We added error handling to ensure all parameters are filled in properly, shown below:

![Error Handling](/images/error.png)

### Join Random Game
To join any game on the network, by random, simply click `Join Random Game`. You will be automatically connected to any public game on the network for ease when joining games. We also added error handling here, just to show incase there are no active queued games:

![Error Handling, No Games](/images/errorgames.png)

### Join Game by ID
To join a game by ID, first you must get a ID from a created game.
You can find this ID from the client who created the game:

![Game ID](/images/gameid.png)

Simply copy this ID, give it to the other person you wish to play with, and fill in the field for joining by ID:

![Game Join by ID](/images/gamejoinid.png)

### The board
Once a game has 2 players, the game will automatically start. A gameboard will be generated and given to both clients.

![Game Board](/images/gameboard.png)

One client will be given the first move. this ensures the same board is generated for both clients, for a fair game between users. Then, a count down for 3 seconds will begin for both players to get ready to solve.

![Game First Click](/images/firstclick.png)

Now, both players must solve the board as fast as they can to defeat the other player. Players are given 3 lives, and a time (depending on what the game creater chose) to make a move within. For example, if the Move Time was 10 seconds, each client must make a move every 10 seconds to not lose a life. If a player loses all 3 lives, the other client wins. If a player solves the board before the other client, the player wins.
Players are able to left-click to reveal tiles, and right-click to place flags on the board to mark potential mines. To learn how to play minesweeper, you can find a tutorial [here](https://minesweepergame.com/strategy/how-to-play-minesweeper.php).

At the end of the game, a menu will pop up with game information to tell each user who won and loss:

![Game Result](/images/loser.png)

### Server Side Logic
The server logic in our Java program is designed to efficiently support concurrent execution of many games across a local area network (LAN). It offers seamless user connections, allowing players to join or disconnect from games without disrupting the process. The server handles player pairing,  game state synchronization, and real-time interaction between the players. With robust event handling of events like player disconnection or random errors, it makes sure that the game runs smoothly even during active sessions running concurrently. It is optimized to provide a responsive and stable gaming experience for all users.

![Server Logic](/images/server.png)

## Video Demonstration
We created a game demonstration video [here](https://drive.google.com/file/d/1pgq5D_vz82Il4CyYzJfekrAwiMcD2aSn/view).

https://github.com/user-attachments/assets/19bc8331-88b7-4025-82ec-636d99bc2062

## Resources Used
- [JSWING](https://docs.oracle.com/javase/7/docs/api/javax/swing/package-summary.html)

## Collaborators
- Dylan MacLeod
- Nathaniel Dizon
- Naufil Ansari
- Khristian Diorico
