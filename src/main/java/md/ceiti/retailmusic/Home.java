package md.ceiti.retailmusic;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.util.Duration;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class Home {

    @FXML private ImageView logoImage;
    @FXML private ImageView userImage;
    @FXML private ImageView cartIcon;
    @FXML private ImageView favIcon;
    @FXML private VBox leftMenu;
    @FXML private Button favButton;
    @FXML private Button cartButton;
    @FXML private Button stringsButton;
    @FXML private Button woodwindsButton;
    @FXML private Button brassButton;
    @FXML private Button percussionButton;
    @FXML private Button keyboardButton;
    @FXML private Button electronicInstrumentButton;
    @FXML private StackPane mainPane;
    @FXML private Button userButton;

    private List<Node> originalLeftMenuChildren;

    @FXML
    private void initialize() {
        try {
            var logoRes = getClass().getResource("/images/Logo.png");
            if (logoRes != null) logoImage.setImage(new Image(logoRes.toExternalForm()));

            var favRes = getClass().getResource("/images/heart_red.png");
            if (favRes != null) favIcon.setImage(new Image(favRes.toExternalForm()));

            var cartRes = getClass().getResource("/images/cart_check.png");
            if (cartRes != null) cartIcon.setImage(new Image(cartRes.toExternalForm()));

            var userRes = getClass().getResource("/images/user.png");
            if (userRes != null) userImage.setImage(new Image(userRes.toExternalForm()));
        } catch (Exception ex) {
            ex.printStackTrace();
        }


        favButton.setOnAction(e -> showFavorites());

        cartButton.setOnAction(e -> showCart());


        try {
            if (CurrentUser.user != null && userButton != null) {
                userButton.setText(CurrentUser.user.getUsername());
            }
        } catch (Exception ignore) {}

        Platform.runLater(() -> {
            originalLeftMenuChildren = List.copyOf(leftMenu.getChildren());
            bindCategoryButtons();
        });
    }

    private void showFavorites() {
        mainPane.getChildren().clear();

        StackPane animatedBg = createSnowyBackground(mainPane);
        mainPane.getChildren().add(0, animatedBg);
        VBox container = new VBox(20);
        container.setPadding(new Insets(20));
        container.setAlignment(Pos.TOP_CENTER);
        container.setFillWidth(true);

        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        mainPane.getChildren().add(scrollPane);

        String sql = """
        SELECT p.product_id, p.title, p.price, pi.image_path
        FROM favorites f
        JOIN products p ON f.product_id = p.product_id
        LEFT JOIN product_images pi ON p.product_id = pi.product_id AND pi.position = 1
        WHERE f.user_id = ?
        ORDER BY p.product_id
    """;

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, CurrentUser.getId());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String title = rs.getString("title");
                String price = rs.getString("price");
                String imgPath = rs.getString("image_path");

                HBox productBox = new HBox(15);
                productBox.setPadding(new Insets(10));
                productBox.setAlignment(Pos.CENTER_LEFT);
                productBox.setStyle("-fx-background-color: #080B1A; -fx-background-radius: 10;");

                if (imgPath != null) {
                    try {
                        ImageView imgView = new ImageView(new Image(getClass().getResourceAsStream(imgPath)));
                        imgView.setFitWidth(120);
                        imgView.setFitHeight(80);
                        imgView.setPreserveRatio(true);
                        productBox.getChildren().add(imgView);
                    } catch (Exception ignored) {}
                }

                VBox info = new VBox(5);
                info.setMaxWidth(400);
                info.setAlignment(Pos.CENTER_LEFT);

                Label titleLabel = new Label(title);
                titleLabel.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 18px;");
                titleLabel.setWrapText(true);

                Label priceLabel = new Label("$ " + price);
                priceLabel.setStyle("-fx-text-fill: #FFD700; -fx-font-size: 16px;");

                info.getChildren().addAll(titleLabel, priceLabel);

                productBox.getChildren().add(info);
                container.getChildren().add(productBox);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void showCart() {
        mainPane.getChildren().clear();



        StackPane animatedBg = createRainLightningBackground(mainPane);
        mainPane.getChildren().add(0, animatedBg);

        VBox container = new VBox(15);
        container.setPadding(new Insets(20));


        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        mainPane.getChildren().add(scrollPane);

        String sql = """
        SELECT p.product_id, p.title, p.price, ci.quantity, pi.image_path
        FROM cart_items ci
        JOIN products p ON ci.product_id = p.product_id
        LEFT JOIN product_images pi ON p.product_id = pi.product_id AND pi.position = 1
        WHERE ci.user_id = ?
        ORDER BY ci.cart_item_id
        """;

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, CurrentUser.getId());
            ResultSet rs = ps.executeQuery();

            double totalCost = 0;
            int productCount = 0;

            while (rs.next()) {
                String title = rs.getString("title");
                double price = rs.getDouble("price");
                int quantity = rs.getInt("quantity");
                String imgPath = rs.getString("image_path");

                double itemTotal = price * quantity;
                totalCost += itemTotal;
                productCount++;

                HBox productBox = new HBox(15);
                productBox.setPadding(new Insets(10));
                productBox.setAlignment(Pos.CENTER_LEFT);
                productBox.setStyle("-fx-background-color: #080B1A; -fx-background-radius: 10;");

                ImageView imgView = null;
                try {
                    imgView = new ImageView(new Image(getClass().getResourceAsStream(imgPath)));
                    imgView.setFitWidth(100);
                    imgView.setFitHeight(60);
                    imgView.setPreserveRatio(true);
                } catch (Exception ignored) {}

                VBox info = new VBox(5);
                Label titleLabel = new Label(title);
                titleLabel.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 18px;");

                Label priceLabel = new Label("$ " + String.format("%.2f", price));
                priceLabel.setStyle("-fx-text-fill: #FFD700; -fx-font-size: 16px;");

                Label quantityLabel = new Label("Quantity: " + quantity);
                quantityLabel.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 14px;");

                info.getChildren().addAll(titleLabel, priceLabel, quantityLabel);

                productBox.getChildren().addAll(imgView != null ? imgView : new Label("No Image"), info);

                container.getChildren().add(productBox);
            }

            HBox summary = new HBox();
            summary.setPadding(new Insets(10));
            summary.setAlignment(Pos.CENTER_RIGHT);
            summary.setStyle("-fx-background-color: #080B1A; -fx-background-radius: 10;");

            Label totalLabel = new Label("Total Cost: $ " + String.format("%.2f", totalCost));
            totalLabel.setStyle("-fx-text-fill: #FFD700; -fx-font-size: 18px;");

            summary.getChildren().add(totalLabel);
            container.getChildren().add(summary);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void setUsername(String username) {
        if (userButton != null && username != null) {
            userButton.setText(username);
        }
    }

    private void bindCategoryButtons() {
        if (stringsButton != null) stringsButton.setOnAction(e -> showSubcategories("Strings"));
        if (woodwindsButton != null) woodwindsButton.setOnAction(e -> showSubcategories("Woodwinds"));
        if (brassButton != null) brassButton.setOnAction(e -> showSubcategories("Brass"));
        if (percussionButton != null) percussionButton.setOnAction(e -> showSubcategories("Percussion"));
        if (keyboardButton != null) keyboardButton.setOnAction(e -> showSubcategories("Keyboard"));
        if (electronicInstrumentButton != null) electronicInstrumentButton.setOnAction(e -> showSubcategories("Electronic Instruments"));
    }

    private void animateNodesIn(List<Node> nodes) {
        if (nodes == null || nodes.isEmpty()) return;
        int delayStep = 40;
        int i = 0;
        for (Node node : nodes) {
            node.setTranslateX(-40);
            node.setOpacity(0);

            TranslateTransition slide = new TranslateTransition(Duration.millis(360), node);
            slide.setToX(0);
            slide.setInterpolator(Interpolator.EASE_OUT);

            FadeTransition fade = new FadeTransition(Duration.millis(360), node);
            fade.setToValue(1.0);

            ParallelTransition pt = new ParallelTransition(slide, fade);
            pt.setDelay(Duration.millis(i * delayStep));
            pt.play();
            i++;
        }
    }

    private void animateNodesOut(Runnable after) {
        var currentChildren = List.copyOf(leftMenu.getChildren());
        if (currentChildren.isEmpty()) {
            Platform.runLater(after);
            return;
        }

        ParallelTransition group = new ParallelTransition();
        for (Node node : currentChildren) {
            TranslateTransition slide = new TranslateTransition(Duration.millis(220), node);
            slide.setToX(-40);
            FadeTransition fade = new FadeTransition(Duration.millis(220), node);
            fade.setToValue(0.0);
            group.getChildren().add(new ParallelTransition(slide, fade));
        }

        group.setOnFinished(ev -> after.run());
        group.play();
    }

    private void showSubcategories(String category) {
        if (leftMenu == null) return;

        animateNodesOut(() -> {
            leftMenu.getChildren().clear();

            Button back = new Button("← Back");
            back.setId("BackButton");
            back.setStyle("-fx-background-color: transparent; -fx-text-fill: #FBA083; -fx-font-size: 14; -fx-min-width: 230; -fx-min-height: 40;");
            back.setOnAction(e -> restoreLeftMenu());

            back.setOnMouseEntered(ev -> back.setStyle("-fx-background-color: transparent; -fx-text-fill: #FF8F6B; -fx-font-size: 15; -fx-cursor: hand; -fx-min-width: 230; -fx-min-height: 40;"));
            back.setOnMouseExited(ev -> back.setStyle("-fx-background-color: transparent; -fx-text-fill: #FBA083; -fx-font-size: 14; -fx-min-width: 230; -fx-min-height: 40;"));
            leftMenu.getChildren().add(back);

            List<String> subs = switch (category) {
                case "Strings" -> List.of("Guitars", "Violins", "Cellos");
                case "Woodwinds" -> List.of("Flutes", "Clarinets", "Saxophones");
                case "Brass" -> List.of("Trumpets", "Trombones", "Tubas");
                case "Percussion" -> List.of("Drums", "Cajon", "Cymbals", "Xylophone");
                case "Keyboard" -> List.of("Pianos", "Organs", "Synthesizers");
                case "Electronic Instruments" -> List.of("Samplers", "Drum Machines", "MIDI Controllers");
                default -> List.of();
            };

            for (String s : subs) {
                Button b = new Button(s);
                b.setId(category.replaceAll(" ", "") + "_" + s.replaceAll(" ", ""));

                b.setStyle("-fx-background-color:#080B1A; -fx-padding: 10 10 10 10; -fx-border-radius: 10; -fx-background-radius: 10; -fx-text-fill: #FBA083; -fx-font-size: 14; -fx-background-insets: 0; -fx-border-color: transparent; -fx-min-width: 230; -fx-min-height: 30;");

                b.setOnMouseEntered(ev -> b.setStyle("-fx-background-color: #080B1A; -fx-text-fill: #FF8F6B; -fx-font-size: 15; -fx-cursor: hand; -fx-padding: 10 10 10 10; -fx-border-radius: 10; -fx-background-radius: 10; -fx-min-width: 230; -fx-min-height: 30;"));
                b.setOnMouseExited(ev -> b.setStyle("-fx-background-color: #080B1A; -fx-padding: 10 10 10 10; -fx-border-radius: 10; -fx-background-radius: 10; -fx-text-fill: #FBA083; -fx-font-size: 14; -fx-background-insets: 0; -fx-border-color: transparent; -fx-min-width: 230; -fx-min-height: 30;"));

                leftMenu.getChildren().add(b);

                if (s.equals("Guitars")) b.setOnAction(e -> openGuitars());
                if (s.equals("Violins")) b.setOnAction(e -> openViolins());
                if (s.equals("Cellos")) b.setOnAction(e -> openCellos());
            }

            animateNodesIn(List.copyOf(leftMenu.getChildren()));
        });
    }

    private void openGuitars() {
        mainPane.getChildren().clear();
        mainPane.getChildren().add(new GuitarView());
    }

    private void openViolins() {
        mainPane.getChildren().clear();
        mainPane.getChildren().add(new ViolinView());
    }

    private void openCellos() {
        mainPane.getChildren().clear();
        mainPane.getChildren().add(new CelloView());
    }

    public void restoreLeftMenu() {
        if (originalLeftMenuChildren == null) return;

        animateNodesOut(() -> {
            leftMenu.getChildren().setAll(originalLeftMenuChildren);
            bindCategoryButtons();
            animateNodesIn(List.copyOf(leftMenu.getChildren()));
        });
    }

    private StackPane createSnowyBackground(StackPane mainPane) {
        StackPane bgPane = new StackPane();
        bgPane.prefWidthProperty().bind(mainPane.widthProperty());
        bgPane.prefHeightProperty().bind(mainPane.heightProperty());

        Pane background = new Pane();
        background.prefWidthProperty().bind(bgPane.widthProperty());
        background.prefHeightProperty().bind(bgPane.heightProperty());
        background.setStyle("-fx-background-color: linear-gradient(to bottom, #0F1A3B, #1B2B4B);");

        Pane snowLayer = new Pane();
        snowLayer.prefWidthProperty().bind(bgPane.widthProperty());
        snowLayer.prefHeightProperty().bind(bgPane.heightProperty());

        bgPane.getChildren().addAll(background, snowLayer);

        int numFlakes = 600;
        final List<Circle> flakes = new ArrayList<>();
        final double[] snowHeights = new double[2000];
        double layerHeight = 1000;

        Random rand = new Random();

        for (int i = 0; i < numFlakes; i++) {
            double radius = 1 + rand.nextDouble() * 3;
            Circle flake = new Circle(radius, Color.WHITE);
            flake.setOpacity(0.3 + rand.nextDouble() * 0.7);
            flake.setTranslateX(rand.nextDouble() * 1300);
            flake.setTranslateY(rand.nextDouble() * layerHeight);

            flake.getProperties().put("speed", 0.5 + rand.nextDouble() * 1.5);
            flake.getProperties().put("drift", rand.nextDouble() * 0.5);

            flakes.add(flake);
            snowLayer.getChildren().add(flake);
        }

        Timeline timeline = new Timeline(new KeyFrame(Duration.millis(16), e -> {
            double width = snowLayer.getWidth();
            double height = snowLayer.getHeight();

            snowLayer.getChildren().removeIf(node -> node instanceof Rectangle && "snowBase".equals(node.getId()));

            for (Circle flake : flakes) {
                double speed = (double) flake.getProperties().get("speed");
                double drift = (double) flake.getProperties().get("drift");

                flake.setTranslateY(flake.getTranslateY() + speed);

                double deltaX = Math.sin(flake.getTranslateY() / (20 + rand.nextDouble() * 20)) * drift;
                flake.setTranslateX(flake.getTranslateX() + deltaX);

                int col = (int) flake.getTranslateX();
                col = Math.max(0, Math.min(col, snowHeights.length - 1));

                if (flake.getTranslateY() >= height - snowHeights[col]) {
                    snowHeights[col] += flake.getRadius() * 0.5;

                    flake.setTranslateY(-10);
                    flake.setTranslateX(rand.nextDouble() * width);
                }
            }

            for (int i = 0; i < width; i += 3) {
                double h = snowHeights[Math.min(i, snowHeights.length - 1)];
                Rectangle colRect = new Rectangle(3, h, Color.WHITE);
                colRect.setId("snowBase");
                colRect.setTranslateX(i);
                colRect.setTranslateY(height - h);
                snowLayer.getChildren().add(colRect);
            }

        }));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();

        return bgPane;
    }

    private StackPane createRainLightningBackground(StackPane mainPane) {

        StackPane bgPane = new StackPane();
        bgPane.prefWidthProperty().bind(mainPane.widthProperty());
        bgPane.prefHeightProperty().bind(mainPane.heightProperty());

        Pane background = new Pane();
        background.prefWidthProperty().bind(bgPane.widthProperty());
        background.prefHeightProperty().bind(bgPane.heightProperty());
        background.setStyle("-fx-background-color: linear-gradient(to bottom, #0B0C10, #1F2833);");

        Pane rainLayer = new Pane();
        rainLayer.prefWidthProperty().bind(bgPane.widthProperty());
        rainLayer.prefHeightProperty().bind(bgPane.heightProperty());

        bgPane.getChildren().addAll(background, rainLayer);

        List<Line> drops = new ArrayList<>();
        Random rand = new Random();

        bgPane.layoutBoundsProperty().addListener((obs, oldVal, newVal) -> {
            if (drops.isEmpty()) {
                createRainDrops(rainLayer, drops, rand);
            }
        });

        Timeline rainTimeline = new Timeline(new KeyFrame(Duration.millis(16), e -> animateRain(rainLayer, drops, rand)));
        rainTimeline.setCycleCount(Animation.INDEFINITE);
        rainTimeline.play();

        Rectangle flash = new Rectangle();
        flash.widthProperty().bind(bgPane.widthProperty());
        flash.heightProperty().bind(bgPane.heightProperty());
        flash.setFill(Color.WHITE);
        flash.setOpacity(0);
        bgPane.getChildren().add(flash);

        Timeline lightningTimeline = new Timeline(
                new KeyFrame(Duration.seconds(2 + rand.nextDouble() * 3), e -> playLightning(flash))
        );
        lightningTimeline.setCycleCount(Animation.INDEFINITE);
        lightningTimeline.play();

        return bgPane;
    }

    private void createRainDrops(Pane rainLayer, List<Line> drops, Random rand) {

        int numDrops = 400;
        double width = rainLayer.getWidth();
        double height = rainLayer.getHeight();

        for (int i = 0; i < numDrops; i++) {

            double startX = rand.nextDouble() * width;
            double startY = rand.nextDouble() * height;
            double length = 10 + rand.nextDouble() * 15;

            Line drop = new Line(startX, startY, startX, startY + length);
            drop.setStroke(Color.web("#84cafe"));
            drop.setStrokeWidth(1);
            drop.getProperties().put("speed", 4 + rand.nextDouble() * 4);

            drops.add(drop);
            rainLayer.getChildren().add(drop);
        }
    }

    private void playLightning(Rectangle flash) {

        Timeline flashTimeline = new Timeline(
                new KeyFrame(Duration.millis(0), ev -> flash.setOpacity(0.9)),
                new KeyFrame(Duration.millis(80), ev -> flash.setOpacity(0.2)),
                new KeyFrame(Duration.millis(160), ev -> flash.setOpacity(0.7)),
                new KeyFrame(Duration.millis(240), ev -> flash.setOpacity(0))
        );
        flashTimeline.play();
    }

    private void animateRain(Pane rainLayer, List<Line> drops, Random rand) {

        double width = rainLayer.getWidth();
        double height = rainLayer.getHeight();

        for (Line drop : drops) {
            double speed = (double) drop.getProperties().get("speed");

            drop.setStartY(drop.getStartY() + speed);
            drop.setEndY(drop.getEndY() + speed);

            if (drop.getStartY() > height) {
                double length = 10 + rand.nextDouble() * 15;
                double newX = rand.nextDouble() * width;

                drop.setStartY(-length);
                drop.setEndY(0);
                drop.setStartX(newX);
                drop.setEndX(newX);
            }
        }
    }


}
