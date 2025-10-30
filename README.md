# 💬 RoomChat

A lightweight, terminal-based real-time chat application built with pure Java. Multiple users can connect simultaneously and exchange messages in a shared chat room.

![Java Version](https://img.shields.io/badge/Java-21+-orange)
![Status](https://img.shields.io/badge/status-active-success)

## ✨ Features

- **Multi-user Support** - Handle multiple concurrent connections
- **Real-time Messaging** - Instant message broadcasting to all connected users
- **Message Logging** - All messages automatically saved to `messages.txt`
- **Virtual Threads** - Efficient concurrency using Java 21's Project Loom
- **Thread-safe** - Uses `ConcurrentHashMap` for safe client management
- **Clean UI** - Terminal-based interface with screen clearing
- **Join/Leave Notifications** - See when users connect or disconnect
- **Zero Dependencies** - Built with pure Java standard library

## 📋 Requirements

- **Java 21 or later** (Required for virtual threads)
- Network access to localhost (port 8000)
- Terminal/Command Prompt

## 🗂️ Project Structure

```
RoomChat/
├── Server.java          # Chat server (handles multiple clients)
├── Client.java          # Chat client (connects to server)
├── Main.java            # Client launcher
├── Logger.java          # Message logging utility
├── messages.txt         # Chat history (auto-generated)
└── README.md            # This file
```

## Quick Start

### 1. Compile the Project

```bash
javac *.java
```

### 2. Start the Server

Open a terminal and run:

```bash
java Server
```

You should see:

```
Chat server started on port 8000
```

### 3. Connect Clients

Open **new terminals** (one for each user) and run:

```bash
java Main
```

Or directly:

```bash
java Client
```

### 4. Start Chatting!

1. When prompted, enter your name
2. Type messages and press Enter to send
3. Type `exit` to disconnect

## 📖 Usage Example

**Terminal 1 (Server):**

```
$ java Server
Chat server started on port 8000
New client connected: /127.0.0.1
🟢 mostafa has joined the chat!
New client connected: /127.0.0.1
🟢 ali has joined the chat!
💬 mostafa: hi
💬 ali: hello mostafa
```

**Terminal 2 (Client - Mostafa):**

```
$ java Main
Connected to chat server!
Enter your Name : mostafa

========= Chat Room =========
🟢 ali has joined the chat!
================================
> hi
> 💬 ali: hello mostafa
> how are you
```

**Terminal 3 (Client - Ali):**

```
$ java Main
Connected to chat server!
Enter your Name : ali

========= Chat Room =========
💬 mostafa: hi
================================
> hello mostafa
> 💬 mostafa: how are you
```

## 🎯 How It Works

### Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    CHAT SYSTEM                          │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  Client 1          Server           Client 2           │
│     │                │                  │               │
│     ├──Connect──────>│<────Connect──────┤              │
│     │                │                  │               │
│     ├──"mostafa"────>│                  │               │
│     │                ├──────────────────┤              │
│     │                │   Stores client  │              │
│     │                │                  │               │
│     │                │<────"ali"────────┤              │
│     │                │                  │               │
│     │<──"ali joined"─┤                  │              │
│     │                ├──"ali joined"──>│               │
│     │                │                  │               │
│     ├──"hi"─────────>│                  │               │
│     │                ├──"mostafa: hi"──>│              │
│     │                │  (broadcast)     │               │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

### Server Flow

1. **Server starts** and listens on port 8000
2. **Client connects** - Server accepts connection
3. **Virtual thread spawned** for each client (via `ClientHandler`)
4. **Name prompt** - Server asks for username
5. **Client registered** - Added to `ConcurrentHashMap`
6. **Message loop** - Server reads messages and broadcasts to all
7. **Disconnect** - Client removed from map, others notified

### Client Flow

1. **Connect** to localhost:8000
2. **Background thread** listens for server messages
3. **Main thread** handles user input
4. **Screen refresh** after each message (ANSI escape codes)
5. **Exit command** closes connection gracefully

### Concurrency Model

- **Virtual Threads** - One per client (lightweight, scalable)
- **ConcurrentHashMap** - Thread-safe client storage
- **Synchronized Logging** - Prevents file corruption
- **BlockingQueue** - Thread-safe message queue in client

## 📝 Message Logging

All messages are automatically saved to `messages.txt`:

```
[2025-10-27 22:05:39] mostafa: 🟢 mostafa has joined the chat!
[2025-10-27 22:05:48] ali: 🟢 ali has joined the chat!
[2025-10-27 22:05:52] mostafa: 💬 mostafa: hi
[2025-10-27 22:06:14] ali: 💬 ali: hello mostafa
[2025-10-27 22:08:16] mostafa: 🔴 mostafa has left the chat.
```

Format: `[timestamp] username: message`

## 🔧 Technical Details

### Technologies Used

- **Java 21+** - Virtual threads (Project Loom)
- **Socket Programming** - TCP/IP communication
- **Concurrent Collections** - Thread-safe data structures
- **I/O Streams** - BufferedReader, PrintWriter
- **ANSI Escape Codes** - Terminal screen clearing

## Future Enhancements

### Planned Features

- [ ] Private messaging (`@username message`)
- [ ] Multiple chat rooms (`/join #room`)
- [ ] User authentication (password)
- [ ] Message encryption (SSL/TLS)
- [ ] Web-based UI (WebSocket)
- [ ] Database integration (SQLite)
- [ ] File sharing
- [ ] Message history on join
- [ ] User commands (`/help`, `/users`, `/quit`)
- [ ] Rate limiting (spam protection)

## 📚 Learning Resources

This project demonstrates:

- ✅ Socket programming (client-server architecture)
- ✅ Multithreading (virtual threads)
- ✅ Concurrent programming (thread-safe collections)
- ✅ I/O operations (streams, file handling)
- ✅ Network protocols (TCP/IP)
- ✅ Clean code practices
