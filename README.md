# Chess Analyzer

## Build & Run
1. Clone the repo
2. cd Chess-Analyzer
3. git checkout main
4. javac -d out src/*.java
5. java -cp out Main (starting pos) OR java -cp out Main <FEN> (FEN pos)

## Project Goal
The goal of this project is to develop a Java-based chess analyzer that evaluates chess positions and recommends the best possible move(s) using search algorithms.

## MVP - DONE
- Set up the Java project and create a basic chessboard using a 2D array.
- Implement all chess pieces and their legal movement rules.
- Add turn tracking, capturing, and check/checkmate detection.
- Create a way to input or load a chess position using FEN notation.
- Implement a board evaluation function that assigns values to pieces and estimates positional advantages.
- Implement the Minimax algorithm to search possible move.
- Display the best recommended move and its evaluation score.
  
## Future Plans
- Increase the search depth to 2-6 turns or more.
- Add a graphical chessboard using JavaFX. - ADDED

## Technologies
- Java
- Minimax Algorithm
- Alpha-Beta Pruning
- JavaFX (maybe)
- Git and GitHub

## Project Structure
- `src/` - Java source code
- `tests/` - Program tests
- `docs/` - Project documentation and diagrams

## Documentation
- System Architecture Diagram: `docs/.chessanalyzer.drawio`
- Eisenhower Matrix: `docs/aizenhower.pdf`
