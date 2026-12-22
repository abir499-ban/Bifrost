# Bifrost

A lightweight, in-memory key-value store built from scratch in Java, with a TCP server, a custom text-based protocol, and a command-line client.


## Motivation

Bifrost started as an attempt to understand what happens beneath the abstractions provided by databases, caches and backend frameworks. Rather than using an existing database or networking framework, the idea was to build a small system from scratch and explore socket programming, request processing, thread pools, storage abstractions, concurrency and software design patterns.

The name comes from **Bifröst**, the bridge connecting the realms of humans and gods in Norse mythology. In this project, the name represents the bridge between a remote client and the underlying storage engine.


## Features

- TCP-based client-server communication using Java sockets.
- Custom text-based request/response protocol.
- `GET`, `PUT` and `DELETE` operations.
- In-memory storage backed by a `HashMap`.
- Thread-pool-based client handling using `ExecutorService`.
- Modular networking, protocol, task and storage layers.
- Proxy-based logging of storage operations.
- Graceful shutdown with a forced-shutdown fallback.
- Java-based CLI client .

---

## Architecture

```mermaid
flowchart TD
    MAIN[BiFrostServer]
    CLI[Bifrost CLI / TCPClient]

    subgraph NETWORK["Networking Layer"]
        SS[ServerSocket]
        SERVER[TCPServer]
        CON[TCPConnection]
    end

    subgraph EXECUTION["Execution Layer"]
        POOL[ExecutorService / Thread Pool]
        HANDLER[ClientHandler]
    end

    subgraph PROTOCOL["Protocol Layer"]
        PROTO[Protocol / IOPipe]
    end

    subgraph TASKS["Task Layer"]
        FACTORY[TaskFactory]
        TASK[GetTask / PutTask / DeleteTask]
    end

    subgraph STORAGE["Storage Layer"]
        STORE[KVStore Interface]
        PROXY[HashMapKVStoreProxy]
        IMPL[HashMapKVStore]
        MAP[(In-memory HashMap)]
    end

    MAIN -->|Initializes| SERVER
    CLI -->|Connect| SS
    SS -->|accept: connected Socket| SERVER
    SERVER -->|Creates| CON
    SERVER -->|Submits handler| POOL
    POOL -->|Executes| HANDLER

    CLI <-->|TCP| CON
    CON <--> HANDLER
    HANDLER <-->|Request / Response| PROTO

    HANDLER --> FACTORY
    FACTORY -->|Creates| TASK
    HANDLER -->|Executes| TASK

    TASK -->|Depends on| STORE
    STORE -->|Runtime implementation| PROXY
    PROXY -->|Delegates| IMPL
    IMPL --> MAP
```


`BiFrostServer` is the entry point and wires together the storage engine, executor and TCP server. The server accepts connections and delegates client handling to worker threads. Networking, request processing and storage are kept separate so that individual components can evolve independently.

### Components

| Component | Responsibility |
| --- | --- |
| `BiFrostServer` | Application startup, dependency wiring and shutdown hook |
| `TCPServer` | Listen for and accept incoming TCP connections |
| `TCPConnection` | Wrap a connected socket and expose input/output operations |
| `Executor`, `ExecutorCreator` | Configure and provide thread pools |
| `ClientHandler` | Handle client requests and coordinate request execution |
| `Protocol`, `IOPipe` | Protocol abstraction and request/response handling |
| `Request`, `Response` | Represent parsed requests and operation results |
| `TaskFactory` | Create the appropriate task for a command |
| `GetTask`, `PutTask`, `DeleteTask` | Execute key-value operations |
| `KVStore` | Define the storage contract |
| `HashMapKVStoreProxy` | Decorate storage operations with logging |
| `HashMapKVStore` | Store key-value pairs in memory |
| `TCPClient` | Connect to the server and exchange requests and responses |

## Connection lifecycle

The listening socket and the connected sockets have different responsibilities. `ServerSocket.accept()` returns a connected `Socket`; the listening socket remains available to accept further clients. Each accepted connection is wrapped and submitted to the executor.

```mermaid
flowchart TD
    A[Server starts on port 5600] --> B[ServerSocket.accept]
    B --> C[New connected Socket]
    C --> D[Wrap in TCPConnection]
    D --> E[Create ClientHandler]
    E --> F[Submit to executor]
    F --> G[Worker handles connection]
    G --> H[Read / process / respond]
    H --> I{Connection still active?}
    I -->|Yes| H
    I -->|No| J[Release connection resources]
    F --> B
```

Multiple connections can share the server's local port because each TCP connection is identified by its source IP, source port, destination IP and destination port.

## Request lifecycle

For a request such as `GET name`, the handler reads the request, parses and validates it, creates the appropriate task, and returns the result over the same TCP connection.

```mermaid
sequenceDiagram
    participant C as Client
    participant H as ClientHandler
    participant P as Protocol
    participant F as TaskFactory
    participant T as GetTask
    participant X as Store Proxy
    participant S as HashMapKVStore
    C->>H: GET name (via TCPConnection)
    H->>P: Parse request
    P-->>H: Request
    alt Valid request
        H->>F: Create task
        F-->>H: GetTask
        H->>T: Execute
        T->>X: get(name)
        X->>S: get(name)
        S-->>X: Optional<String>
        X-->>T: Optional<String>
        T-->>H: Response
        H->>P: Format response
        P-->>H: Serialized response
        H-->>C: Result (via TCPConnection)
    else Invalid request
        H-->>C: Error response
    end
```

## Storage layer

The storage engine is accessed through an interface rather than a concrete implementation.

```java
public interface KVStore {
    Optional<String> get(String key);
    void put(String key, String value);
    void delete(String key);
}
```

`Optional<String>` represents a potentially absent value without requiring callers to work directly with Java `null`.

```mermaid
classDiagram
    class KVStore {
        <<interface>>
        +get(String key) Optional~String~
        +put(String key, String value) void
        +delete(String key) void
    }
    class HashMapKVStore {
        -Map store
    }
    class KVStoreProxy {
        <<abstract>>
        #KVStore store
        +createStore() KVStore
    }
    class HashMapKVStoreProxy
    KVStore <|.. HashMapKVStore
    KVStore <|.. KVStoreProxy
    KVStoreProxy <|-- HashMapKVStoreProxy
    KVStoreProxy --> KVStore : delegates to
    HashMapKVStoreProxy ..> HashMapKVStore : creates
```

The proxy separates cross-cutting behavior such as logging from the actual storage implementation. It is not intended to provide synchronization yet.

## Concurrency model

The server uses a thread pool instead of creating an unmanaged thread for every connection. The executor configuration provides bounded queuing and a `CallerRunsPolicy` for saturation handling.


```mermaid
flowchart LR
    A[Accept loop] --> B[Executor submission]
    B --> C{Pool / queue capacity}
    C -->|Worker available| W[Worker thread]
    C -->|Queue available| Q[Bounded task queue]
    Q --> W
    C -->|Queue full and max workers busy| R[CallerRunsPolicy]
    W --> S[Shared KVStore]
    R --> S
```

A worker can remain occupied by a long-lived client connection. When the pool and queue are saturated, `CallerRunsPolicy` may cause the accepting thread to handle a client itself, slowing further acceptance. This provides backpressure but is a trade-off of the current architecture.

## Commands

| Command | Example | Description |
| --- | --- | --- |
| `PUT` | `PUT name Alice` | Insert or update a value |
| `GET` | `GET name` | Retrieve a value |
| `DELETE` | `DELETE name` | Remove a key |

The response model distinguishes successful operations (`OK`), missing values (`NULL`) and invalid or failed requests (`ERROR`). The exact wire representation depends on the protocol implementation.

## Project structure

Logical package layout of the server and client:

```text
com.bifrost
├── config/       # Server and executor configuration
├── dto/          # Commands, requests, responses and statuses
├── executor/     # Thread pool creation and registry
├── network/      # TCP server, connection and protocol handling
├── server/       # Application entry point
├── store/        # Storage interface and implementation
│   └── proxy/    # Storage proxy and logging
├── task/         # Command-specific tasks and factory
└── worker/       # Client request handling

com.bifrostclient
    ├── CLIConfig
    ├── RequestClient
    └── TCPClient
```

## Getting started

### Prerequisites

- Java JDK compatible with the project's `pom.xml` (developed using JDK 25).
- Apache Maven.
- A TCP client such as Telnet, or the Bifrost CLI when available.

### Start the server

From the server project's root directory:

```bash
mvn clean compile
mvn exec:java "-Dexec.mainClass=com.bifrost.server.BiFrostServer"
```

The server listens on port `5600` by default.

### Connect to the server

Open a second terminal:

```bash
telnet localhost 5600
```

Send the following commands one at a time:

```text
PUT name Alice
GET name
DELETE name
GET name
```

The first `GET` should retrieve `Alice`; the second should indicate that the key is missing. Telnet must be installed or enabled on your system.

### Stop the server

Press `Ctrl+C` in the server terminal to trigger the shutdown hook. The intended shutdown behavior is to stop accepting connections, shut down the executor, allow existing tasks time to finish and request interruption of remaining tasks if the timeout expires. Blocking socket reads may also require closing active sockets to ensure termination.

## Using the Bifrost CLI

Bifrost provides a dedicated command-line client for interacting with the
key-value store over TCP, without requiring external tools such as Telnet.

The CLI establishes a persistent TCP connection with the Bifrost server,
allowing users to execute multiple commands within a single session.

#### Start the CLI

Ensure that the Bifrost server is running before launching the CLI.

Run from the root:

```bash
mvn clean compile exec:java "-Dexec.mainClass=com.bifrostclient.BifrostClient"
```

By default, the client connects to:

- Host: `localhost`
- Port: `5600`

#### Supported Commands

| Command | Syntax | Description |
|---------|--------|-------------|
| PUT | `PUT <key> <value>` | Inserts or updates a key-value pair |
| GET | `GET <key>` | Retrieves the value associated with a key |
| DELETE | `DELETE <key>` | Removes a key-value pair |

#### Example Session

```bsh
bifrost> PUT foo bar
OK
bifrost> GET foo
OK:bar
bifrost> PUT month December 
OK
bifrost> GET month
OK:December
bifrost> DELETE foo
OK
bifrost> EXIT
Closing Bifrost CLI...
```



The CLI is independent of the server's internal implementation.
Its responsibility is to establish a connection, accept user input,
transmit commands and display server responses.

## Design patterns and concepts

| Concept | Application |
| --- | --- |
| Proxy pattern | Storage logging separated from storage implementation |
| Factory pattern | Creation of command-specific tasks and executors |
| Command-style tasks | Encapsulation of individual storage operations |
| Dependency injection | Passing storage, connection and executor dependencies through constructors |
| Interface-based design | Abstractions for server, connection and storage |
| Thread pools | Managed execution of client handlers |
| Socket programming | TCP communication between client and server |


## References and inspiration

- [CS5600 Lab 3 — Concurrent Key-Value Store](https://naizhengtan.github.io/21fall/labtutorials/lab3/)
- [ByteByteGo — Design a Key-Value Store](https://bytebytego.com/courses/system-design-interview/design-a-key-value-store)

---

Bifrost is an ongoing exploration of networking, concurrency and storage systems in Java.
