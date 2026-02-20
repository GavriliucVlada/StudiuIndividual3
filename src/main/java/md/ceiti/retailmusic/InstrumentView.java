package md.ceiti.retailmusic;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public abstract class InstrumentView<T extends InstrumentView.InstrumentItem> extends BorderPane {

    protected int index = 0;
    protected final List<T> items = new ArrayList<>();
    protected final GridPane imageGrid = new GridPane();
    protected final Label title = new Label();
    protected final Label desc = new Label();
    protected final Label price = new Label();
    protected final HBox buttonBar = new HBox(20);

    protected boolean isFavourite = false;
    protected boolean inCart = false;

    public InstrumentView() {
        setPadding(new Insets(20));
        VBox info = new VBox(15, title, desc, price);
        info.setAlignment(Pos.CENTER);
        info.setPadding(new Insets(30));
        info.setPrefWidth(700);

        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #ffffff");
        title.setWrapText(true);
        title.setMaxWidth(info.getPrefWidth());

        desc.setStyle("-fx-font-size: 16px; -fx-text-fill: #ffffff");
        desc.setWrapText(true);
        desc.setMaxWidth(info.getPrefWidth());

        price.setStyle("-fx-font-size: 22px; -fx-text-fill: #8A1E1E; -fx-font-weight: bold;");
        price.setWrapText(true);
        price.setMaxWidth(info.getPrefWidth());

        buttonBar.setAlignment(Pos.CENTER);
        info.getChildren().add(buttonBar);

        setLeft(info);

        imageGrid.setHgap(20);
        imageGrid.setVgap(20);
        imageGrid.setAlignment(Pos.CENTER);
        imageGrid.setStyle("-fx-background-color: #080B1A; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 30 40 30 60; -fx-min-height: 750; -fx-max-height: 750;");
        setRight(imageGrid);

        Button leftBtn = new Button("←");
        Button rightBtn = new Button("→");
        leftBtn.setStyle("-fx-font-size: 28px; -fx-background-color: transparent; -fx-text-fill: #ffffff");
        rightBtn.setStyle("-fx-font-size: 28px; -fx-background-color: transparent; -fx-text-fill: #ffffff");

        leftBtn.setOnAction(e -> showPrevious());
        rightBtn.setOnAction(e -> showNext());

        HBox nav = new HBox(30, leftBtn, rightBtn);
        nav.setAlignment(Pos.CENTER);
        nav.setPadding(new Insets(20, 0, 0, 0));
        setBottom(nav);

        loadItemsFromDB();
        if (!items.isEmpty()) loadItem(index);
    }

    protected abstract void loadItemsFromDB();


    protected void loadItem(int i) {
        if (items.isEmpty()) return;
        T item = items.get(i);

        title.setText(item.title());
        desc.setText(item.description());
        price.setText("$ " + item.price());

        inCart = checkIfInCart(item.id());
        buildButtonBar();

        imageGrid.getChildren().clear();
        List<String> imgs = item.images();
        for (int j = 0; j < imgs.size(); j++) {
            InputStream is = getClass().getResourceAsStream(imgs.get(j));
            if (is == null) continue;
            ImageView img = new ImageView(new Image(is));
            img.setPreserveRatio(true);
            img.setSmooth(true);
            addHoverEffect(img);
            animateImage(img);

            if (j == 2) {
                img.setFitWidth(190);
                imageGrid.add(img, 0, 0, 3, 1);
            } else {
                img.setFitWidth(150);
                img.setFitHeight(100);
                int col = (j == 0) ? 0 : (j == 1 ? 1 : 2);
                imageGrid.add(img, col, 1);
            }
        }
    }

    protected void buildButtonBar() {
        buttonBar.getChildren().clear();

        int productId = getCurrentProductId();
        isFavourite = checkIfFavourite(productId);

        ImageView favIcon = new ImageView(loadImage(isFavourite ? "heart_red.png" : "heart_gray.png"));
        favIcon.setFitWidth(32); favIcon.setFitHeight(32);
        Button favBtn = new Button();
        favBtn.setGraphic(favIcon);
        favBtn.setStyle("-fx-background-color: transparent;");
        favBtn.setOnAction(e -> toggleFavourite(favIcon));

        ImageView cartIcon = new ImageView(loadImage(inCart ? "cart_check.png" : "cart.png"));
        cartIcon.setFitWidth(32); cartIcon.setFitHeight(32);
        Button cartBtn = new Button();
        cartBtn.setGraphic(cartIcon);
        cartBtn.setStyle("-fx-background-color: transparent;");
        cartBtn.setOnAction(e -> toggleCart(cartIcon));

        ImageView reviewIcon = new ImageView(loadImage("review.png"));
        reviewIcon.setFitWidth(32); reviewIcon.setFitHeight(32);
        Button reviewBtn = new Button();
        reviewBtn.setGraphic(reviewIcon);
        reviewBtn.setStyle("-fx-background-color: transparent;");
        reviewBtn.setOnAction(e -> openReviewPanel());

        buttonBar.getChildren().addAll(favBtn, cartBtn, reviewBtn);
    }

    protected void toggleFavourite(ImageView icon) {
        int productId = getCurrentProductId();
        if (checkIfFavourite(productId)) {
            removeFavouriteFromDB(productId);
            icon.setImage(loadImage("heart_gray.png"));
            isFavourite = false;
        } else {
            saveFavouriteToDB(productId);
            icon.setImage(loadImage("heart_red.png"));
            isFavourite = true;
        }
    }

    protected void saveFavouriteToDB(int productId) {
        String sql = "INSERT INTO favorites (user_id, product_id) VALUES (?, ?)";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, CurrentUser.id);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    protected void removeFavouriteFromDB(int productId) {
        String sql = "DELETE FROM favorites WHERE user_id = ? AND product_id = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, CurrentUser.id);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    protected boolean checkIfFavourite(int productId) {
        String sql = "SELECT 1 FROM favorites WHERE user_id = ? AND product_id = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, CurrentUser.id);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    protected void toggleCart(ImageView icon) {
        inCart = !inCart;
        icon.setImage(loadImage(inCart ? "cart_check.png" : "cart.png"));
        if (inCart) addToCartDB();
        else removeFromCartDB();
    }

    protected void addToCartDB() {
        String sql = "INSERT INTO cart_items (user_id, product_id, quantity) VALUES (?, ?, 1)";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, CurrentUser.id);
            ps.setInt(2, getCurrentProductId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    protected void removeFromCartDB() {
        String sql = "DELETE FROM cart_items WHERE user_id = ? AND product_id = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, CurrentUser.id);
            ps.setInt(2, getCurrentProductId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    protected boolean checkIfInCart(int productId) {
        String sql = "SELECT 1 FROM cart_items WHERE user_id = ? AND product_id = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, CurrentUser.id);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    protected int getCurrentProductId() { return items.get(index).id(); }

    protected void openReviewPanel() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #121212; -fx-background-radius: 15;");
        root.setAlignment(Pos.TOP_CENTER);

        Label header = new Label("Reviews");
        header.setStyle("-fx-text-fill: #FFD700; -fx-font-size: 20px; -fx-font-weight: bold;");

        VBox commentsBox = new VBox(15);
        commentsBox.setPadding(new Insets(10));
        commentsBox.setFillWidth(true);

        List<ReviewItem> reviews = loadReviewsFromDB(getCurrentProductId());
        for (ReviewItem r : reviews) commentsBox.getChildren().add(createReviewCard(r));

        ScrollPane scrollPane = new ScrollPane(commentsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(300);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        Label ratingLabel = new Label("Your rating:");
        ratingLabel.setStyle("-fx-text-fill: #FFD700; -fx-font-size: 14;");

        Slider ratingSlider = new Slider(0, 5, 0);
        ratingSlider.setBlockIncrement(1);
        ratingSlider.setMajorTickUnit(1);
        ratingSlider.setMinorTickCount(0);
        ratingSlider.setSnapToTicks(true);
        ratingSlider.setShowTickLabels(true);
        ratingSlider.setShowTickMarks(true);
        ratingSlider.setStyle(
                "-fx-control-inner-background: #1E1E1E;" +
                        "-fx-tick-label-fill: #FFD700;" +
                        "-fx-base: #FFD700;" +
                        "-fx-background-color: #1E1E1E;" +
                        "-fx-font-weight: bold;"
        );
        ratingSlider.setPrefWidth(200);

        Label commentLabel = new Label("Your comment:");
        commentLabel.setStyle("-fx-text-fill: #FFD700; -fx-font-size: 14;");
        TextArea commentArea = new TextArea();
        commentArea.setPrefSize(360, 100);
        commentArea.setWrapText(true);
        commentArea.setStyle("-fx-background-color: #1E1E1E; -fx-text-fill: #000000; -fx-background-radius: 8; -fx-border-radius: 8;");

        Button postBtn = new Button("Post Review");
        postBtn.setStyle(
                "-fx-background-color: #FFD700; " +
                        "-fx-text-fill: black; " +
                        "-fx-font-weight: bold; " +
                        "-fx-background-radius: 8; " +
                        "-fx-padding: 8 16 8 16;"
        );

        postBtn.setOnAction(e -> {
            int rating = (int) ratingSlider.getValue();
            String commentText = commentArea.getText().trim();
            if (commentText.isEmpty()) return;

            insertReviewToDB(getCurrentProductId(), CurrentUser.id, rating, commentText);

            commentsBox.getChildren().clear();
            List<ReviewItem> updatedReviews = loadReviewsFromDB(getCurrentProductId());
            for (ReviewItem r2 : updatedReviews) commentsBox.getChildren().add(createReviewCard(r2));

            ratingSlider.setValue(0);
            commentArea.clear();
        });

        VBox inputBox = new VBox(12, ratingLabel, ratingSlider, commentLabel, commentArea, postBtn);
        inputBox.setAlignment(Pos.CENTER);
        inputBox.setPadding(new Insets(10));

        root.getChildren().addAll(header, scrollPane, inputBox);

        javafx.stage.Stage s = new javafx.stage.Stage();
        s.setTitle("Reviews");
        s.setScene(new javafx.scene.Scene(root, 450, 650));
        s.show();
    }

    protected VBox createReviewCard(ReviewItem r) {
        VBox singleReview = new VBox(5);
        singleReview.setStyle(
                "-fx-background-color: #1E1E1E; " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 12; " +
                        "-fx-border-color: #333; " +
                        "-fx-border-radius: 10; " +
                        "-fx-border-width: 1;"
        );
        singleReview.setMaxWidth(Double.MAX_VALUE);

        Label userAndRating = new Label(r.username() + " - Rating: " + r.rating() + "/5");
        userAndRating.setStyle("-fx-text-fill: #FFD700; -fx-font-weight: bold; -fx-font-size: 14;");

        Label comment = new Label(r.comment());
        comment.setStyle("-fx-text-fill: #EEEEEE; -fx-font-size: 13;");
        comment.setWrapText(true);
        comment.setMaxWidth(360);

        Label date = new Label(r.reviewDate().toString());
        date.setStyle("-fx-text-fill: #AAAAAA; -fx-font-size: 11;");

        singleReview.getChildren().addAll(userAndRating, comment, date);

        singleReview.setOnMouseEntered(e -> singleReview.setStyle(
                "-fx-background-color: #2A2A2A; " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 12; " +
                        "-fx-border-color: #FFD700; " +
                        "-fx-border-radius: 10; " +
                        "-fx-border-width: 1;"
        ));
        singleReview.setOnMouseExited(e -> singleReview.setStyle(
                "-fx-background-color: #1E1E1E; " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 12; " +
                        "-fx-border-color: #333; " +
                        "-fx-border-radius: 10; " +
                        "-fx-border-width: 1;"
        ));

        return singleReview;
    }

    protected List<ReviewItem> loadReviewsFromDB(int productId) {
        List<ReviewItem> list = new ArrayList<>();
        String sql = "SELECT r.rating, r.comment, r.review_date, u.username " +
                "FROM reviews r JOIN users u ON r.user_id = u.user_id " +
                "WHERE r.product_id = ? ORDER BY r.review_date DESC";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ReviewItem(
                            rs.getString("username"),
                            rs.getInt("rating"),
                            rs.getString("comment"),
                            rs.getTimestamp("review_date")
                    ));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    protected void insertReviewToDB(int productId, int userId, int rating, String comment) {
        String sql = "INSERT INTO reviews (product_id, user_id, rating, comment, review_date) VALUES (?, ?, ?, ?, now())";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setInt(2, userId);
            ps.setInt(3, rating);
            ps.setString(4, comment);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    protected void animateImage(ImageView img) {
        img.setOpacity(0);
        TranslateTransition tt = new TranslateTransition(Duration.millis(400), img);
        tt.setFromX(40); tt.setToX(0);
        FadeTransition ft = new FadeTransition(Duration.millis(400), img);
        ft.setFromValue(0); ft.setToValue(1);
        new ParallelTransition(tt, ft).play();
    }

    protected void addHoverEffect(ImageView img) {
        img.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), img);
            st.setToX(1.1); st.setToY(1.1); st.play();
        });
        img.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), img);
            st.setToX(1.0); st.setToY(1.0); st.play();
        });
    }

    protected void showNext() {
        if (items.isEmpty()) return;
        index = (index + 1) % items.size();
        loadItem(index);
    }

    protected void showPrevious() {
        if (items.isEmpty()) return;
        index = (index - 1 + items.size()) % items.size();
        loadItem(index);
    }

    protected Image loadImage(String fileName) {
        try {
            return new Image(getClass().getResourceAsStream("/images/" + fileName));
        } catch (Exception e) {
            System.out.println("Image not found: " + fileName);
            return new Image(getClass().getResourceAsStream("/images/fallback.png"));
        }
    }

    protected record ReviewItem(String username, int rating, String comment, Timestamp reviewDate) {}
    protected record InstrumentItem(int id, String title, String description, String price, List<String> images) {}
}
