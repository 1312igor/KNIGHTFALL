package game;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class Game extends Application {

    private Pane root;
    private Player localPlayer, remotePlayer;
    private Princess princess;
    private List<Wall> walls;
    private Wall brightKnightWall;
    private Wall darkKnightWall;
    private List<Bullet> localPlayerBullets;
    private List<Bullet> remotePlayerBullets;
    private Stage primaryStage;
    private AnimationTimer gameTimer;
    private List<Rectangle> localPlayerHearts;
    private List<Rectangle> remotePlayerHearts;

    private Socket socket;
    private DataOutputStream dataOutputStream;
    private DataInputStream dataInputStream;
    private static final String SERVER_ADDRESS = "localhost"; // Host should use "localhost", friend uses host's IP
    private static final int SERVER_PORT = 12345;
    private int playerNumber;
    private Player brightKnight, darkKnight;
    private boolean isOnline = false;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        showMenu();
    }

    private void connectToServer() {
        try {
            isOnline = true;
            socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            dataOutputStream = new DataOutputStream(socket.getOutputStream());
            dataInputStream = new DataInputStream(socket.getInputStream());

            playerNumber = dataInputStream.readInt();
            System.out.println("Connected to the game server as Player " + playerNumber);

            Platform.runLater(this::startOnlineGame);
        } catch (EOFException e) {
            System.out.println("Connection failed: The server is full.");
            Platform.runLater(this::showMenu);
        } catch (IOException e) {
            System.out.println("Unable to connect to the server. Please check the IP address and that the server is running.");
            e.printStackTrace();
            Platform.runLater(this::showMenu);
        }
    }

    private void showMenu() {
        if (gameTimer != null) {
            gameTimer.stop();
        }
        isOnline = false;

        Pane menuRoot = new Pane();
        Rectangle background = new Rectangle(800, 450);
        Image bgImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/tlo.png")));
        background.setFill(new ImagePattern(bgImage));

        Text title = new Text("KNIGHTFALL");
        title.setFont(Font.font("Verdana", FontWeight.BOLD, 70));
        title.setFill(Color.WHITE);
        title.setStroke(Color.BLACK);
        title.setStrokeWidth(2);

        VBox titleBox = new VBox(title);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPrefWidth(800);
        titleBox.setPadding(new Insets(50, 0, 0, 0));

        VBox buttonBox = new VBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPrefWidth(800);

        Button playLocalButton = new Button("Play Local");
        Button playOnlineButton = new Button("Play Online");
        Button exitButton = new Button("Exit");
        styleButton(playLocalButton);
        styleButton(playOnlineButton);
        styleButton(exitButton);
        buttonBox.getChildren().addAll(playLocalButton, playOnlineButton, exitButton);

        VBox mainLayout = new VBox(50, titleBox, buttonBox);
        mainLayout.setPrefSize(800, 450);
        mainLayout.setAlignment(Pos.TOP_CENTER);

        menuRoot.getChildren().addAll(background, mainLayout);
        Scene menuScene = new Scene(menuRoot, 800, 450);

        playLocalButton.setOnAction(e -> startLocalGame());
        playOnlineButton.setOnAction(e -> new Thread(this::connectToServer).start());
        exitButton.setOnAction(e -> {
            primaryStage.close();
            if (socket != null && !socket.isClosed()) {
                try {
                    socket.close();
                } catch (IOException ioException) {
                    ioException.printStackTrace();
                }
            }
        });

        primaryStage.setTitle("KNIGHTFALL");
        primaryStage.setScene(menuScene);
        primaryStage.show();
    }

    private void initializeGame() {
        root = new Pane();
        walls = new ArrayList<>();
        localPlayerBullets = new ArrayList<>();
        remotePlayerBullets = new ArrayList<>();
        localPlayerHearts = new ArrayList<>();
        remotePlayerHearts = new ArrayList<>();

        Rectangle background = new Rectangle(800, 450);
        Image bgImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/tlo.png")));
        background.setFill(new ImagePattern(bgImage));
        root.getChildren().add(background);

        brightKnight = new Player(46, 66, 10, 10, "/rycerzdobryprawy.png", Color.BLUE, "WASD");
        darkKnight = new Player(60, 66, 730, 10, "/zlyrycerzprawy.png", Color.RED, "ARROWS");

        root.getChildren().addAll(brightKnight.getRect(), darkKnight.getRect());

        princess = new Princess(60, 66, 371, 68, "/princess.png");
        root.getChildren().add(princess.getRect());

        brightKnightWall = new Wall(18, 238, 61, 1);
        darkKnightWall = new Wall(18, 238, 707, 1);
        walls.add(brightKnightWall);
        walls.add(darkKnightWall);

        walls.add(new Wall(120,35,341,204));
        walls.add(new Wall(36,35,382,134));
        walls.add(new Wall(800,0.1,1,1));
        walls.add(new Wall(800,0.1,1,427));
        walls.add(new Wall(0.1,420,799,7));
        walls.add(new Wall(0.1,420,2,5));
        walls.add(new Wall(18,195,392,239));
        walls.add(new Wall(86,35,79,204));
        walls.add(new Wall(82,35,625,204));
        walls.add(new Wall(88,36,165,204));
        walls.add(new Wall(82,35,543,204));
        walls.add(new Wall(82,35,461,204));
        walls.add(new Wall(120,35,340,169));
        walls.add(new Wall(88,35,253,204));
        walls.forEach(w -> root.getChildren().add(w.getRect()));

        Scene gameScene = new Scene(root, 800, 450);
        primaryStage.setScene(gameScene);
    }

    private void startLocalGame() {
        initializeGame();
        localPlayer = brightKnight;
        remotePlayer = darkKnight;

        Image heartImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/heart.png")));
        for (int i = 0; i < brightKnight.getLives(); i++) {
            Rectangle heart = new Rectangle(30, 30, new ImagePattern(heartImage));
            heart.setX(10 + i * 35);
            heart.setY(400);
            localPlayerHearts.add(heart);
            root.getChildren().add(heart);
        }
        for (int i = 0; i < darkKnight.getLives(); i++) {
            Rectangle heart = new Rectangle(30, 30, new ImagePattern(heartImage));
            heart.setX(760 - i * 35);
            heart.setY(400);
            remotePlayerHearts.add(heart);
            root.getChildren().add(heart);
        }

        Scene gameScene = primaryStage.getScene();
        gameScene.setOnKeyPressed(e -> {
            localPlayer.keyPressed(e.getCode());
            remotePlayer.keyPressed(e.getCode());
            if (e.getCode().toString().equals("R")) {
                Bullet b = localPlayer.createBullet(root);
                localPlayerBullets.add(b);
            }
            if (e.getCode().toString().equals("P")) {
                Bullet b = remotePlayer.createBullet(root);
                remotePlayerBullets.add(b);
            }
        });

        gameScene.setOnKeyReleased(e -> {
            localPlayer.keyReleased(e.getCode());
            remotePlayer.keyReleased(e.getCode());
        });

        gameTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                update();
            }
        };
        gameTimer.start();
    }

    private void startOnlineGame() {
        initializeGame();
        if (playerNumber == 1) {
            localPlayer = brightKnight;
            remotePlayer = darkKnight;
        } else {
            localPlayer = darkKnight;
            remotePlayer = brightKnight;
        }

        Image heartImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/heart.png")));
        for (int i = 0; i < brightKnight.getLives(); i++) {
            Rectangle heart = new Rectangle(30, 30, new ImagePattern(heartImage));
            heart.setX(10 + i * 35);
            heart.setY(400);
            (playerNumber == 1 ? localPlayerHearts : remotePlayerHearts).add(heart);
            root.getChildren().add(heart);
        }
        for (int i = 0; i < darkKnight.getLives(); i++) {
            Rectangle heart = new Rectangle(30, 30, new ImagePattern(heartImage));
            heart.setX(760 - i * 35);
            heart.setY(400);
            (playerNumber == 2 ? localPlayerHearts : remotePlayerHearts).add(heart);
            root.getChildren().add(heart);
        }

        Scene gameScene = primaryStage.getScene();
        gameScene.setOnKeyPressed(e -> {
            localPlayer.keyPressed(e.getCode());
            String shootKey = (playerNumber == 1) ? "R" : "P";
            if (e.getCode().toString().equals(shootKey)) {
                Bullet b = localPlayer.createBullet(root);
                localPlayerBullets.add(b);
                sendBullet(b);
            }
        });

        gameScene.setOnKeyReleased(e -> {
            localPlayer.keyReleased(e.getCode());
        });

        startListening();

        gameTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                update();
            }
        };
        gameTimer.start();
    }

    private void startListening() {
        new Thread(() -> {
            try {
                while (socket != null && !socket.isClosed()) {
                    int messageType = dataInputStream.readInt();

                    if (messageType == 1) { // Position update
                        double x = dataInputStream.readDouble();
                        double y = dataInputStream.readDouble();
                        Platform.runLater(() -> {
                            remotePlayer.getRect().setX(x);
                            remotePlayer.getRect().setY(y);
                        });
                    } else if (messageType == 2) { // Bullet fired
                        double x = dataInputStream.readDouble();
                        double y = dataInputStream.readDouble();
                        double vx = dataInputStream.readDouble();
                        double vy = dataInputStream.readDouble();
                        double red = dataInputStream.readDouble();
                        double green = dataInputStream.readDouble();
                        double blue = dataInputStream.readDouble();
                        Color color = new Color(red, green, blue, 1.0);
                        Platform.runLater(() -> {
                            Bullet b = new Bullet(x, y, vx, vy, color, root);
                            remotePlayerBullets.add(b);
                        });
                    }
                }
            } catch (IOException e) {
                System.out.println("[" + playerNumber + "] Disconnected from server.");
            }
        }).start();
    }

    private void sendPosition() {
        if (dataOutputStream != null) {
            try {
                dataOutputStream.writeInt(1); // Message type 1 for position
                dataOutputStream.writeDouble(localPlayer.getRect().getX());
                dataOutputStream.writeDouble(localPlayer.getRect().getY());
                dataOutputStream.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void sendBullet(Bullet b) {
        if (dataOutputStream != null) {
            try {
                Color color = b.getColor();
                dataOutputStream.writeInt(2); // Message type 2 for bullet
                dataOutputStream.writeDouble(b.getRect().getX());
                dataOutputStream.writeDouble(b.getRect().getY());
                dataOutputStream.writeDouble(b.getVelocityX());
                dataOutputStream.writeDouble(b.getVelocityY());
                dataOutputStream.writeDouble(color.getRed());
                dataOutputStream.writeDouble(color.getGreen());
                dataOutputStream.writeDouble(color.getBlue());
                dataOutputStream.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void update() {
        if(localPlayer.isAlive()) localPlayer.update();
        if(isOnline) {
            sendPosition();
        } else {
            if(remotePlayer.isAlive()) remotePlayer.update();
        }

        moveBullets(localPlayerBullets, remotePlayer);
        moveBullets(remotePlayerBullets, localPlayer);

        if (localPlayer.isAlive() && localPlayer.getRect().getBoundsInParent().intersects(princess.getRect().getBoundsInParent())) {
            gameTimer.stop();
            showWinScreen(localPlayer);
        }
        if (remotePlayer.isAlive() && remotePlayer.getRect().getBoundsInParent().intersects(princess.getRect().getBoundsInParent())) {
            gameTimer.stop();
            showWinScreen(remotePlayer);
        }

        walls.forEach(wall -> {
            if(localPlayer.isAlive()) localPlayer.collideWith(wall);
            if(!isOnline && remotePlayer.isAlive()) remotePlayer.collideWith(wall);
        });
    }

    private void moveBullets(List<Bullet> bullets, Player target) {
        Iterator<Bullet> it = bullets.iterator();
        while (it.hasNext()) {
            Bullet b = it.next();
            b.update();
            if (target.isAlive() && b.getRect().getBoundsInParent().intersects(target.getRect().getBoundsInParent())) {
                target.loseLife();
                if (target == localPlayer && !localPlayerHearts.isEmpty()) {
                    root.getChildren().remove(localPlayerHearts.remove(localPlayerHearts.size() - 1));
                } else if (target == remotePlayer && !remotePlayerHearts.isEmpty()) {
                    root.getChildren().remove(remotePlayerHearts.remove(remotePlayerHearts.size() - 1));
                }

                root.getChildren().remove(b.getRect());
                it.remove();

                if (!target.isAlive()) {
                    root.getChildren().remove(target.getRect());
                    if (target == darkKnight) {
                        walls.remove(brightKnightWall);
                        root.getChildren().remove(brightKnightWall.getRect());
                    } else if (target == brightKnight) {
                        walls.remove(darkKnightWall);
                        root.getChildren().remove(darkKnightWall.getRect());
                    }
                }
            } else if (b.offScreen()) {
                root.getChildren().remove(b.getRect());
                it.remove();
            }
        }
    }

    private void showWinScreen(Player winner) {
        Pane winRoot = new Pane();
        Rectangle background = new Rectangle(800, 450);
        Image bgImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/tlo.png")));
        background.setFill(new ImagePattern(bgImage));
        winRoot.getChildren().add(background);

        VBox winLayout = new VBox(20);
        winLayout.setAlignment(Pos.CENTER);
        winLayout.setPrefSize(800, 450);

        Text winText = new Text();
        if (winner == brightKnight) {
            winText.setText("Blue Knight Wins!");
            winText.setFill(Color.DEEPSKYBLUE);
        } else {
            winText.setText("Red Knight Wins!");
            winText.setFill(Color.CRIMSON);
        }
        winText.setFont(Font.font("Verdana", FontWeight.BOLD, 70));
        winText.setStroke(Color.BLACK);
        winText.setStrokeWidth(2);

        Button backButton = new Button("Back to Main Menu");
        styleButton(backButton);
        backButton.setOnAction(e -> {
            showMenu();
        });

        winLayout.getChildren().addAll(winText, backButton);
        winRoot.getChildren().add(winLayout);

        Scene winScene = new Scene(winRoot, 800, 450);
        primaryStage.setScene(winScene);
    }

    private void styleButton(Button btn) {
        String baseStyle = "-fx-background-color: rgba(0, 0, 0, 0.5);" +
                           "-fx-text-fill: white;" +
                           "-fx-border-color: white;" +
                           "-fx-border-width: 2;" +
                           "-fx-font-family: 'Verdana';" +
                           "-fx-font-size: 20px;";

        String hoverStyle = "-fx-background-color: rgba(255, 255, 255, 0.3);" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: white;" +
                            "-fx-border-width: 2;" +
                            "-fx-font-family: 'Verdana';" +
                            "-fx-font-size: 20px;";

        btn.setPrefSize(250, 50);
        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));
    }
}
