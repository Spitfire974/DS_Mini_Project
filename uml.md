[Inference] PlantUML class diagrams and structural ASCII representations for the three multithreaded architectures show how threads interact with shared resources.

**Architecture (A): Thread-per-Request (E-Commerce Checkout)**

```plantuml
@startuml
skinparam classAttributeIconSize 0

class ECommerceCheckout {
    +main(args : String[]) : void
}

class InventoryStore <<Shared Resource>> {
    -items : int
    +purchaseItem() : boolean <<synchronized>>
}

class MockPaymentService {
    {static} +processPayment() : void
}

interface Runnable {
    +run() : void
}

class CheckoutTask {
    -requestNumber : int
    -store : InventoryStore
    +run() : void
}

interface ExecutorService {
    +submit(task : Runnable) : Future
    +shutdown() : void
}

class FixedThreadPool {
    -workerThreads : List<Thread>
    -workQueue : BlockingQueue<Runnable>
}

ECommerceCheckout ..> FixedThreadPool : creates & manages
ECommerceCheckout ..> CheckoutTask : instantiates
FixedThreadPool ..|> ExecutorService
FixedThreadPool "1" *-- "*" Thread : manages pool of
CheckoutTask ..|> Runnable
CheckoutTask --> "1" InventoryStore : invokes purchaseItem()
CheckoutTask ..> MockPaymentService : calls processPayment()
@enduml

```

```
+-------------------------------------------------------+
|                 ECommerceCheckout                     |
+-------------------------------------------------------+
       | creates
       v
+-----------------------+           +--------------------+
|    FixedThreadPool    |           |   InventoryStore   |
|   (ExecutorService)   |           | (Shared Resource)  |
+-----------------------+           +--------------------+
| - workerThreads: List |           | - items: int       |
| - workQueue           |           +--------------------+
+-----------------------+           | + purchaseItem()   |
       | executes                          ^
       v                                   | invokes (synchronized)
+-----------------------+                  |
|     CheckoutTask      | -----------------+
|      (Runnable)       |
+-----------------------+ -----------------> +----------------------+
| - requestNumber: int  |  calls blocking    |  MockPaymentService  |
| - store: Inventory    |                    +----------------------+
+-----------------------+                    | + processPayment()   |
                                             +----------------------+

```

---

**Architecture (B): Thread-per-Connection (Chat Server)**

```plantuml
@startuml
skinparam classAttributeIconSize 0

class ChatServer {
    +main(args : String[]) : void
}

class Thread {
    +start() : void
    +run() : void
}

class UserRegistry <<Shared Resource>> {
    -activeUsers : CopyOnWriteArrayList<ClientHandler>
    +register(client : ClientHandler) : void
    +deregister(client : ClientHandler) : void
    +broadcast(message : String, sender : ClientHandler) : void
}

class ClientHandler {
    -userName : String
    -registry : UserRegistry
    +receiveMessage(message : String) : void
    +run() : void
}

ChatServer ..> UserRegistry : instantiates
ChatServer ..> ClientHandler : spawns dedicated threads
ClientHandler --|> Thread
ClientHandler --> "1" UserRegistry : registers / deregisters / broadcasts
UserRegistry "1" o-- "*" ClientHandler : maintains active references
@enduml

```

```
+-------------------------------------------------------+
|                      ChatServer                       |
+-------------------------------------------------------+
       | creates
       v
+-------------------------------------------------------+
|                     UserRegistry                      |
|                  (Shared Resource)                    |
+-------------------------------------------------------+
| - activeUsers: CopyOnWriteArrayList<ClientHandler>    |
+-------------------------------------------------------+
| + register(client: ClientHandler)                     |
| + deregister(client: ClientHandler)                   |
| + broadcast(message: String, sender: ClientHandler)   |
+-------------------------------------------------------+
       ^                                    |
       | calls register/broadcast           | notifies active clients
       |                                    v
+-------------------------------------------------------+
|              ClientHandler (extends Thread)           |
+-------------------------------------------------------+
| - userName: String                                    |
| - registry: UserRegistry                              |
+-------------------------------------------------------+
| + receiveMessage(message: String)                     |
| + run()                                               |
+-------------------------------------------------------+

```

---

**Architecture (C): Thread-per-Object (Tic-Tac-Toe Game)**

```plantuml
@startuml
skinparam classAttributeIconSize 0

class TicTacToeGame {
    +main(args : String[]) : void
}

class Thread {
    +start() : void
    +run() : void
}

class GameBoard <<Shared Resource>> {
    -grid : char[2][3]
    -xTurn : boolean
    +makeMove(player : char, row : int, col : int) : void <<synchronized>>
}

class PlayerThread {
    -playerSymbol : char
    -board : GameBoard
    -plannedMoves : int[][]
    +run() : void
}

TicTacToeGame ..> GameBoard : instantiates shared board
TicTacToeGame ..> PlayerThread : instantiates Player X & Player O
PlayerThread --|> Thread
PlayerThread --> "1" GameBoard : accesses makeMove() via wait()/notify()
@enduml@startuml
Bob -> Alice : hello
@enduml

```

```
+-------------------------------------------------------+
|                    TicTacToeGame                      |
+-------------------------------------------------------+
       | creates shared instance
       v
+-------------------------------------------------------+
|                       GameBoard                       |
|                   (Shared Resource)                   |
+-------------------------------------------------------+
| - grid: char[2][3]                                    |
| - xTurn: boolean                                      |
+-------------------------------------------------------+
| + makeMove(player: char, row: int, col: int)          |
|   [Coordinates turns using wait() and notify()]       |
+-------------------------------------------------------+
       ^                                    ^
       | synchronized access                | synchronized access
       |                                    |
+----------------------+             +----------------------+
|     PlayerThread     |             |     PlayerThread     |
|      (Player X)      |             |      (Player O)      |
+----------------------+             +----------------------+
| - playerSymbol: 'X'  |             | - playerSymbol: 'O'  |
| - plannedMoves: int[]|             | - plannedMoves: int[]|
+----------------------+             +----------------------+
| + run()              |             | + run()              |
+----------------------+             +----------------------+

```
