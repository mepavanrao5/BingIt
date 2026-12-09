\# BingIt 🎯



\*\*A multiplayer Bingo game built using Java and TCP Socket Programming.\*\*



BingIt allows two players to compete in a console-based Bingo game through private rooms. Players can connect from different computers and networks using a remotely hosted game server.



\## Features



\- Randomized 5×5 Bingo boards containing numbers from 1 to 25.

\- Two-player multiplayer gameplay.

\- Private rooms with unique Room IDs.

\- Real-time communication using TCP sockets.

\- Alternating turns and number validation.

\- Automatic win and draw detection.

\- Player disconnection handling.

\- Unit testing with JUnit 5.



\## Tech Stack



\- Java 17

\- Maven

\- TCP Socket Programming

\- Multithreading (ExecutorService)

\- JUnit 5

\- Railway (server deployment)

\- Git and GitHub



\## Architecture



BingIt follows a client-server architecture.



\- \*\*GameClient:\*\* Handles player input and displays the game.

\- \*\*GameServer:\*\* Accepts client connections.

\- \*\*RoomManager:\*\* Creates and manages private game rooms.

\- \*\*GameRoom:\*\* Coordinates the two players and their game state.

\- \*\*GameManager:\*\* Handles the core Bingo rules and gameplay.



The server runs remotely, allowing clients on different networks to connect through its public TCP endpoint.



\## Requirements



\- Java 17 or later

\- Maven

\- Internet connection for remote multiplayer



\## Getting Started



Clone the repository:



```bash

git clone https://github.com/mepavanrao5/BingIt.git

cd BingIt

```



Build the project:



```bash

mvn clean package

```



\## Running the Client



Run the compiled client:



```bash

java -jar target/BingIt-1.0-SNAPSHOT-client.jar

```



Enter your player name when prompted.



1\. Select Create Room to generate a Room ID.

2\. Share the Room ID with another player.

3\. The other player selects Join Room and enters that ID.

4\. Start playing!



The client connects to the configured remote game server.



\## Running Your Own Server



The server can also be started independently:



```bash

java -jar target/BingIt-1.0-SNAPSHOT.jar

```



For self-hosting, configure the client with the server's reachable hostname and TCP port. The server uses the `PORT` environment variable when available and defaults to port `5000`.



\## Testing



Run the automated tests using:



```bash

mvn test

```



\## Future Improvements



\- Improve server scalability and connection handling.

\- Add a graphical user interface.

\- Improve deployment and client installation.

\- Add support for more players and game modes.



\## Author



\*\*D Pavan Kumar Rao\*\*



\[GitHub Profile](https://github.com/mepavanrao5)



\---



\*Built as a hands-on project to explore Java, networking, concurrency and backend development.\*

