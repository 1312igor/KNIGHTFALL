# KNIGHTFALL

KNIGHTFALL is a fast-paced, 2D multiplayer platform shooter built in Java using JavaFX. Two knights, one bright and one dark, battle to be the first to reach the princess waiting in the center of the map.

## Features

*   **Local & Online Multiplayer:** Play with a friend on the same computer or across the internet.
*   **Classic Platformer Action:** Engage in fast-paced combat with responsive controls.
*   **Dynamic Gameplay:** Defeat your opponent to remove the final barrier protecting the princess.
*   **Built with JavaFX:** A modern, cross-platform GUI toolkit for Java.

## Getting Started

### Prerequisites

*   **Java Development Kit (JDK):** Version 11 or higher.
*   **Apache Maven:** To build and manage the project dependencies.

### Building the Game

1.  **Clone the repository:**
    ```bash
    git clone <repository-url>
    cd <repository-folder>
    ```

2.  **Build the project using Maven:**
    This command compiles the code and packages it into a runnable JAR file.
    ```bash
    mvn clean package
    ```

## How to Play

There are three ways to play KNIGHTFALL:

---

### 1. Local Co-op (Same Computer)

This mode is for two players sharing a single computer.

1.  **Run the game:**
    ```bash
    mvn javafx:run
    ```
2.  From the main menu, select **"Play Local"**.

**Controls:**

*   **Blue Knight (Player 1):**
    *   Move: `W`, `A`, `S`, `D`
    *   Shoot: `R`
*   **Red Knight (Player 2):**
    *   Move: Arrow Keys (`↑`, `←`, `↓`, `→`)
    *   Shoot: `P`

---

### 2. Online via LAN (Same Wi-Fi Network)

This mode is for two players on different computers connected to the same local network (e.g., the same Wi-Fi).

**Player 1 (The Host):**

1.  **Find your Local IP Address.**
    *   **Windows:** Open Command Prompt and type `ipconfig`. Find the "IPv4 Address".
    *   **macOS/Linux:** Open a Terminal and type `ifconfig` or `ip addr`.
2.  **Start the Server:** The server manages the game connection.
    ```bash
    mvn exec:java
    ```
3.  **Start your Game Client:** In a **new** terminal window, run:
    ```bash
    mvn javafx:run
    ```
4.  From the main menu, select **"Play Online"**.

**Player 2 (The Friend):**

1.  **Open the source code:** Navigate to `src/main/java/game/Game.java`.
2.  **Change the `SERVER_ADDRESS`:** Find the line `private static final String SERVER_ADDRESS = "localhost";` and change `"localhost"` to the Host's Local IP Address (e.g., `"192.168.1.15"`).
3.  **Rebuild the game:**
    ```bash
    mvn clean package
    ```
4.  **Start the Game:**
    ```bash
    mvn javafx:run
    ```
5.  From the main menu, select **"Play Online"**.

---

### 3. Online via Internet (Different Networks)

This mode allows you to play with anyone in the world, but it requires the host to configure their network.

**Player 1 (The Host):**

1.  **Set up Port Forwarding:** You must configure your router to forward TCP traffic on port `12345` to your computer's Local IP address. This process varies by router manufacturer, but the general steps are:
    *   Log in to your router's admin page.
    *   Find the "Port Forwarding" or "Application & Gaming" section.
    *   Create a new rule to forward port `12345` to your computer's Local IP for the `TCP` protocol.
2.  **Find your Public IP Address:** Search "What is my IP address" in Google.
3.  **Start the Server:**
    ```bash
    mvn exec:java
    ```
4.  **Start your Game Client:** In a **new** terminal window, run:
    ```bash
    mvn javafx:run
    ```
5.  From the main menu, select **"Play Online"**.

**Player 2 (The Friend):**

1.  **Get the Public IP Address** from the host.
2.  **Open the source code:** Navigate to `src/main/java/game/Game.java`.
3.  **Change the `SERVER_ADDRESS`:** Change `"localhost"` to the Host's **Public IP Address**.
4.  **Rebuild and run the game** as described in the LAN instructions.
5.  From the main menu, select **"Play Online"**.

