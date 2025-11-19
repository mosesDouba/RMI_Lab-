RMI-lab
========

description
-----------------
A small Java RMI-based quiz application demonstrating remote interfaces, a server implementation, and a client that uses callbacks for leaderboard updates.

**Architecture**
- **Overall:** The project follows a simple client-server architecture using Java RMI. The code is organized into three logical areas: `server`, `client`, and `shared`.
- **Packages:**
  - `org.ds.EX1.shared` : RMI interfaces and data classes.
    - `IQuiz.java` : Remote interface for quiz operations (quiz lifecycle, question fetch, answer submission, etc.).
    - `ILeaderboardCallback.java` : Callback interface implemented by clients to receive leaderboard updates.
    - `Question.java` : Serializable data class representing a quiz question.
  - `org.ds.EX1.server` : Server-side code.
    - `QuizServer.java` : starts RMI registry and binds remote objects.
    - `QuizServerImpl.java` : Implementation of `IQuiz` and core server logic (manages questions, scores, callbacks).
  - `org.ds.EX1.client` : Client-side code.
    - `QuizClient.java` : Client that looks up the remote `IQuiz`, registers a `ILeaderboardCallback`, interacts with the server.


**Build & Run**
- Build with Maven:

```
mvn clean compile
```

- Start the server

```
run QuizServer.java
```

- Start one or more clients :

```
run QuizClient.java
```

