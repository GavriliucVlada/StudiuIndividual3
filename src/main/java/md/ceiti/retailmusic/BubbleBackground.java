package md.ceiti.retailmusic;

import javafx.animation.*;
import javafx.scene.effect.*;
import javafx.scene.layout.Pane;
import javafx.scene.paint.*;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import java.util.Random;

public class BubbleBackground {

    private static final Random random = new Random();

    private static final Color[] colors = {
            Color.web("#181D30"),
            Color.web("#212F4A"),
            Color.web("#364055"),
            Color.web("#FEA385"),
            Color.web("#B41B2C"),
            Color.web("#541B2E")
    };

    public static void addBubbles(Pane backgroundLayer, int count) {

        for (int i = 0; i < count; i++) {

            double radius = 20 + random.nextDouble() * 50;
            Circle bubble = new Circle(radius);


            Color base = colors[random.nextInt(colors.length)];


            RadialGradient gradient = new RadialGradient(
                    0,
                    0.1,
                    0.3,
                    0.3,
                    1,
                    true,
                    CycleMethod.NO_CYCLE,
                    new Stop(0, base.brighter().deriveColor(0, 1, 1.1, 0.8)),
                    new Stop(1, base.darker().deriveColor(0, 1, 0.7, 0.3))
            );
            bubble.setFill(gradient);


            DropShadow shadow = new DropShadow();
            shadow.setRadius(radius * 0.25);
            shadow.setColor(base.brighter().deriveColor(0, 1, 1.2, 0.6));
            bubble.setEffect(shadow);

            bubble.setOpacity(0.7);


            bubble.setLayoutX(random.nextInt(1000));
            bubble.setLayoutY(600 + random.nextInt(800));

            backgroundLayer.getChildren().add(bubble);


            TranslateTransition move = new TranslateTransition(
                    Duration.seconds(80 + random.nextInt(20)), bubble // mai lent decât înainte
            );
            move.setFromY(0);
            move.setToY(-1200);
            move.setCycleCount(Animation.INDEFINITE);
            move.setInterpolator(Interpolator.LINEAR);


            ScaleTransition pulse = new ScaleTransition(
                    Duration.seconds(6 + random.nextInt(4)), bubble
            );
            pulse.setFromX(0.97);
            pulse.setFromY(0.97);
            pulse.setToX(1.03);
            pulse.setToY(1.03);
            pulse.setAutoReverse(true);
            pulse.setCycleCount(Animation.INDEFINITE);


            GaussianBlur blur = new GaussianBlur(random.nextInt(6) + 2);
            bubble.setEffect(new Bloom(0.15));
            bubble.setEffect(blur);

            pulse.play();
            move.play();
        }
    }
}
