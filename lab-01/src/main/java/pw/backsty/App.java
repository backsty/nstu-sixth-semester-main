package pw.backsty;

import java.io.InputStream;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

public class App extends Application {

    private static final Logger log = LoggerFactory.getLogger(App.class);

    private static final double MIN_W  = 1280;
    private static final double MIN_H  = 760;
    private static final double PREF_W = 1420;
    private static final double PREF_H = 850;

    private static final Color SCENE_BG = Color.web("#111827");

    // ── Точка входа ───────────────────────────────────────────────────────────

    @Override
    public void start(Stage primary) {
        log.info("=== Запуск «Школьная библиотека» ===");
        preloadIkonliFonts();
        showSplash(primary);
    }

    // ── Шрифт иконок ─────────────────────────────────────────────────────────

    private void preloadIkonliFonts() {
        String path = "META-INF/resources/materialdesign2/7.4.47/fonts/materialdesignicons-webfont.ttf";
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        try (InputStream is = cl.getResourceAsStream(path)) {
            if (is != null) {
                javafx.scene.text.Font f = javafx.scene.text.Font.loadFont(is, 12);
                log.info("✅ Шрифт MDI загружен: {}", f);
            } else {
                log.error("❌ Шрифт не найден: {}", path);
            }
        } catch (Exception e) {
            log.error("❌ Ошибка загрузки шрифта: {}", e.getMessage());
        }
    }

    // ── Splash-экран ──────────────────────────────────────────────────────────

    private void showSplash(Stage mainStage) {
        Stage splash = new Stage(StageStyle.TRANSPARENT);
        splash.setAlwaysOnTop(true);

        VBox card = buildSplashCard();
        StackPane root = new StackPane(card);
        root.setStyle("-fx-background-color: transparent;");

        Scene scene = new Scene(root, 480, 310);
        scene.setFill(Color.TRANSPARENT);
        splash.setScene(scene);
        splash.centerOnScreen();

        card.setOpacity(0);
        card.setScaleX(0.93);
        card.setScaleY(0.93);
        splash.show();

        FadeTransition fadeIn = new FadeTransition(Duration.millis(350), card);
        fadeIn.setToValue(1.0);

        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(380), card);
        scaleIn.setToX(1.0);
        scaleIn.setToY(1.0);
        scaleIn.setInterpolator(Interpolator.EASE_OUT);

        ParallelTransition intro = new ParallelTransition(fadeIn, scaleIn);
        intro.setOnFinished(e -> {
            ProgressBar pb     = (ProgressBar) card.lookup("#pb");
            Label       status = (Label)       card.lookup("#status");
            if (pb != null && status != null) {
                runSplashAsync(pb, status, splash, card, mainStage);
            } else {
                log.error("Splash: элементы не найдены, открываю сразу");
                openMain(mainStage);
            }
        });
        intro.play();
    }

    private void runSplashAsync(ProgressBar pb, Label status,
                                Stage splash, VBox card, Stage mainStage) {
        DataInitializer initializer = new DataInitializer();
        initializer.setStatusListener(msg   -> Platform.runLater(() -> status.setText(msg)));
        initializer.setProgressListener(val -> Platform.runLater(() -> pb.setProgress(val)));

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                log.info("DataInitializer thread: {}", Thread.currentThread().getName());
                initializer.init();
                return null;
            }
        };

        task.setOnSucceeded(event -> {
            PauseTransition pause = new PauseTransition(Duration.millis(400));
            pause.setOnFinished(e -> {
                closeSplash(splash, card);
                openMain(mainStage);
            });
            pause.play();
        });

        task.setOnFailed(event ->
            Platform.runLater(() -> {
                log.error("Ошибка инициализации", task.getException());
                openMain(mainStage);
            })
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private VBox buildSplashCard() {
        VBox card = new VBox(0);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPrefSize(460, 300);
        card.setMaxSize(460, 300);
        card.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #0f172a 0%, #1e2d45 100%);" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: rgba(99,102,241,0.30);" +
            "-fx-border-radius: 14;" +
            "-fx-border-width: 1;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.65), 36, 0, 0, 12);");

        // ── Верхняя часть ─────────────────────────────────────────────────────
        VBox top = new VBox(10);
        top.setAlignment(Pos.CENTER);
        top.setPadding(new Insets(34, 40, 24, 40));
        VBox.setVgrow(top, Priority.ALWAYS);

        Label emoji = new Label("📚");
        emoji.setStyle("-fx-font-size: 50px;");

        ScaleTransition pulse = new ScaleTransition(Duration.millis(900), emoji);
        pulse.setFromX(1.0); pulse.setToX(1.09);
        pulse.setFromY(1.0); pulse.setToY(1.09);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setInterpolator(Interpolator.EASE_BOTH);
        pulse.play();

        Label title = new Label("Школьная библиотека");
        title.setStyle(
            "-fx-text-fill: rgba(255,255,255,0.92); -fx-font-size: 21px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI','Ubuntu',sans-serif;");

        Label sub = new Label("Система книговыдачи с QR-кодами");
        sub.setStyle(
            "-fx-text-fill: rgba(148,163,184,0.85); -fx-font-size: 12px;" +
            "-fx-font-family: 'Segoe UI','Ubuntu',sans-serif;");

        top.getChildren().addAll(emoji, title, sub);

        // ── Разделитель ───────────────────────────────────────────────────────
        Region div = new Region();
        div.setMinHeight(1);
        div.setMaxHeight(1);
        div.setStyle("-fx-background-color: rgba(99,102,241,0.20);");

        // ── Нижняя часть ──────────────────────────────────────────────────────
        VBox bot = new VBox(8);
        bot.setPadding(new Insets(16, 40, 22, 40));
        bot.setAlignment(Pos.CENTER_LEFT);

        ProgressBar pb = new ProgressBar(0);
        pb.setId("pb");
        pb.setMaxWidth(Double.MAX_VALUE);
        pb.setPrefHeight(12);
        pb.setMinHeight(12);
        pb.setStyle(
            "-fx-accent: #818cf8;" +
            "-fx-control-inner-background: rgba(99,102,241,0.25);" +
            "-fx-background-radius: 6;" +
            "-fx-background-insets: 0;");

        Label status = new Label("Запуск...");
        status.setId("status");
        status.setStyle(
            "-fx-text-fill: rgba(148,163,184,0.65); -fx-font-size: 12px;" +
            "-fx-font-family: 'Segoe UI','Ubuntu',sans-serif;");

        HBox footer = new HBox();
        Label ver = new Label("v1.0");
        ver.setStyle("-fx-text-fill: rgba(255,255,255,0.18); -fx-font-size: 10px;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label auth = new Label("НГТУ 2026 · backsty");
        auth.setStyle("-fx-text-fill: rgba(255,255,255,0.18); -fx-font-size: 10px;");
        footer.getChildren().addAll(ver, sp, auth);

        bot.getChildren().addAll(pb, status, footer);
        card.getChildren().addAll(top, div, bot);
        return card;
    }

    private void closeSplash(Stage splash, VBox card) {
        FadeTransition out = new FadeTransition(Duration.millis(280), card);
        out.setToValue(0);
        out.setOnFinished(e -> splash.close());
        out.play();
    }

    // ── Главное окно ──────────────────────────────────────────────────────────

    private void openMain(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(
                Objects.requireNonNull(getClass().getResource("/fxml/MainWindow.fxml"),
                    "/fxml/MainWindow.fxml not found"));
            Parent root = loader.load();

            Scene scene = new Scene(root, PREF_W, PREF_H);
            scene.setFill(SCENE_BG);
            scene.getStylesheets().add(
                "/org/kordamp/ikonli/materialdesign2/javafx/materialdesign2.css");
            scene.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/css/style.css"),
                    "/css/style.css not found").toExternalForm());

            stage.setScene(scene);
            stage.setTitle("Школьная библиотека — Система книговыдачи");
            stage.setMinWidth(MIN_W);
            stage.setMinHeight(MIN_H);
            stage.setWidth(PREF_W);
            stage.setHeight(PREF_H);
            stage.setOnCloseRequest(e -> { log.info("Закрыто"); Platform.exit(); });

            loadIcon(stage);

            stage.setOpacity(0);
            root.setTranslateY(18);
            stage.centerOnScreen();
            stage.show();

            Timeline fade = new Timeline(
                new KeyFrame(Duration.ZERO,         new KeyValue(stage.opacityProperty(),    0.0)),
                new KeyFrame(Duration.millis(480),  new KeyValue(stage.opacityProperty(),    1.0, Interpolator.EASE_OUT)));
            Timeline slide = new Timeline(
                new KeyFrame(Duration.ZERO,         new KeyValue(root.translateYProperty(), 18.0)),
                new KeyFrame(Duration.millis(520),  new KeyValue(root.translateYProperty(),  0.0, Interpolator.EASE_OUT)));
            new ParallelTransition(fade, slide).play();

            log.info("Окно открыто {}×{}", (int) stage.getWidth(), (int) stage.getHeight());

        } catch (Exception e) {
            log.error("Ошибка запуска", e);
            showError(e);
        }
    }

    private void loadIcon(Stage stage) {
        try (InputStream is = getClass().getResourceAsStream("/images/app-icon-1.png")) {
            if (is != null) stage.getIcons().add(new Image(is));
        } catch (Exception e) {
            log.error("Ошибка загрузки иконки", e);
        }
    }

    private void showError(Exception e) {
        Stage err = new Stage();
        err.setTitle("Ошибка запуска");
        VBox box = new VBox(14);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(32));
        box.setStyle("-fx-background-color: white;");

        Label t = new Label("⛔ Не удалось запустить");
        t.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #dc2626;");

        Label m = new Label(e.getMessage() != null ? e.getMessage() : e.getClass().getName());
        m.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569; -fx-wrap-text: true;");
        m.setMaxWidth(480);

        Label h = new Label(
            "Проверьте: JDK 25, build.gradle содержит ikonli-materialdesign2-pack,\n" +
            "MainWindow.fxml находится в src/main/resources/fxml/");
        h.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8; -fx-wrap-text: true;");
        h.setMaxWidth(480);

        box.getChildren().addAll(t, m, h);
        err.setScene(new Scene(box, 560, 240));
        err.show();
    }
}
