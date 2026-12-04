package com.example.virtualpetgame;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

// NEW IMPORT FOR DOWNLOADING FILES
import javafx.stage.FileChooser;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.AudioClip;

import java.io.File;
import java.io.FileWriter;

public class GameUI extends Application {

    private Pet pet;
    private Stage window;

    // NEW: Added modeScene
    private Scene modeScene, selectionScene, gameScene, reportScene;

    // UI Elements
    private ProgressBar hungerBar, happinessBar, energyBar, cleanlinessBar, healthBar;
    private Label moodLabel, coinLabel, petInfoLabel, dayLabel, strikeLabel;
    private boolean isDay = true;
    private VBox mainCard;

    // Tracking Variables
    private int coins = 0;
    private int dayCount = 1;
    private Timeline decayTimer, dayNightTimer;
    private MediaPlayer bgmPlayer;

    // NEW: Mode Tracker
    private boolean isCoupleMode = true;

    // Achievement Flags
    private boolean achFedUnlocked = false;
    private boolean achBathUnlocked = false;

    private void playSound(String filename) {
        try {
            String path = getClass().getResource("/com/example/virtualpetgame/" + filename).toExternalForm();
            AudioClip clip = new AudioClip(path);
            clip.play();
        } catch (Exception e) { System.out.println("Sound Note: " + filename); }
    }

    private String generateDynamicCSS() {
        String css = """
            .root { -fx-background-color: linear-gradient(to bottom right, #fbc2eb, #a6c1ee); -fx-font-family: 'Comic Sans MS', 'Quicksand', 'Nunito', sans-serif; }
            .mobile-card { -fx-background-color: #ffffff; -fx-background-radius: 40; -fx-effect: dropshadow(gaussian, rgba(255, 105, 180, 0.25), 30, 0, 0, 10); -fx-padding: 30; }
            .dark-mode-card { -fx-background-color: #2c2c54; -fx-background-radius: 40; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.4), 30, 0, 0, 10); -fx-padding: 30; }
            .title-text { -fx-font-size: 26px; -fx-font-weight: 900; -fx-text-fill: #ff7675; }
            .button { -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 50; -fx-padding: 10 20; -fx-cursor: hand; -fx-text-fill: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 5, 0, 0, 3); }
            .button:hover { -fx-translate-y: -2px; -fx-scale-x: 1.05; -fx-scale-y: 1.05; }
            .btn-feed { -fx-background-color: #ff9ff3; } .btn-play { -fx-background-color: #1dd1a1; }
            .btn-sleep { -fx-background-color: #a29bfe; } .btn-bathe { -fx-background-color: #48dbfb; }
            .btn-heal { -fx-background-color: #ff6b6b; } .btn-back { -fx-background-color: #c8d6e5; -fx-text-fill: #222f3e; }
            .btn-boost { -fx-background-color: #feca57; -fx-text-fill: #576574; }
            .radio-button { -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #fd79a8; }
            .progress-bar { -fx-pref-height: 20px; }
            .progress-bar > .track { -fx-background-color: #f1f2f6; -fx-background-radius: 20; -fx-background-insets: 0; }
            .progress-bar > .bar { -fx-background-radius: 20; -fx-background-insets: 0; }
            #hunger-bar > .bar { -fx-background-color: linear-gradient(to right, #ff9a9e, #fecfef); }
            #happiness-bar > .bar { -fx-background-color: linear-gradient(to right, #f6d365, #fda085); }
            #energy-bar > .bar { -fx-background-color: linear-gradient(to right, #84fab0, #8fd3f4); }
            #cleanliness-bar > .bar { -fx-background-color: linear-gradient(to right, #a1c4fd, #c2e9fb); }
            #health-bar > .bar { -fx-background-color: linear-gradient(to right, #ff4757, #ff6b81); }
            .certificate-card { -fx-background-color: #fff9c4; -fx-border-color: #f1c40f; -fx-border-width: 12; -fx-border-radius: 20; -fx-background-radius: 30; -fx-padding: 40; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 30, 0, 0, 10); }
        """;
        try {
            File tempCss = new File("theme.css");
            FileWriter writer = new FileWriter(tempCss); writer.write(css); writer.close();
            return tempCss.toURI().toString();
        } catch (Exception e) { return ""; }
    }

    @Override
    public void start(Stage primaryStage) {
        window = primaryStage;
        window.setTitle("Perrito: Pet Adoption Tool");

        // NEW: Build the scenes in order
        buildSelectionScene(); // Build this first so it's ready in memory
        buildModeScene();      // Build the very first screen

        window.setScene(modeScene);
        window.show();
    }

    // NEW: The Mode Selection Screen
    private void buildModeScene() {
        VBox appCard = new VBox(25);
        appCard.setAlignment(Pos.CENTER);
        appCard.getStyleClass().add("mobile-card");
        appCard.setMaxSize(400, 450);

        Label titleLabel = new Label("Select Game Mode 🎮");
        titleLabel.getStyleClass().add("title-text");

        Button singleBtn = new Button("👤 Single Mode");
        singleBtn.getStyleClass().addAll("button", "btn-feed");
        singleBtn.setStyle("-fx-font-size: 18px; -fx-padding: 15 30;"); // Make it a bit bigger

        Button coupleBtn = new Button("👩‍❤️‍👨 Couple Mode");
        coupleBtn.getStyleClass().addAll("button", "btn-bathe");
        coupleBtn.setStyle("-fx-font-size: 18px; -fx-padding: 15 30;");

        singleBtn.setMaxWidth(250); coupleBtn.setMaxWidth(250);

        // Wiring the buttons to set the mode and move to Pet Selection
        singleBtn.setOnAction(e -> {
            playSound("click.mp3");
            isCoupleMode = false;
            window.setScene(selectionScene);
        });

        coupleBtn.setOnAction(e -> {
            playSound("click.mp3");
            isCoupleMode = true;
            window.setScene(selectionScene);
        });

        appCard.getChildren().addAll(titleLabel, singleBtn, coupleBtn);

        StackPane background = new StackPane(appCard);
        modeScene = new Scene(background, 600, 800);
        modeScene.getStylesheets().add(generateDynamicCSS());
    }

    private void buildSelectionScene() {
        VBox appCard = new VBox(25);
        appCard.setAlignment(Pos.CENTER);
        appCard.getStyleClass().add("mobile-card");
        appCard.setMaxSize(400, 500);

        // NEW: Added a back button to go back to mode selection
        Button backBtn = new Button("⬅️ Back");
        backBtn.getStyleClass().addAll("button", "btn-back");
        backBtn.setOnAction(e -> window.setScene(modeScene));

        Label titleLabel = new Label("Choose Your Pet ");
        titleLabel.getStyleClass().add("title-text");

        Button angelaBtn = new Button("Adopt Angela 🐱"); angelaBtn.getStyleClass().addAll("button", "btn-feed");
        Button tomBtn = new Button("Adopt Tom 😼"); tomBtn.getStyleClass().addAll("button", "btn-play");
        Button benBtn = new Button("Adopt Ben 🐶"); benBtn.getStyleClass().addAll("button", "btn-bathe");

        angelaBtn.setMaxWidth(200); tomBtn.setMaxWidth(200); benBtn.setMaxWidth(200);

        angelaBtn.setOnAction(e -> startGame("Angela", "Female Cat"));
        tomBtn.setOnAction(e -> startGame("Tom", "Male Cat"));
        benBtn.setOnAction(e -> startGame("Ben", "Dog"));

        appCard.getChildren().addAll(backBtn, titleLabel, angelaBtn, tomBtn, benBtn);

        StackPane background = new StackPane(appCard);
        selectionScene = new Scene(background, 600, 800);
        selectionScene.getStylesheets().add(generateDynamicCSS());
    }

    private void startGame(String petName, String petType) {
        pet = new Pet(petName, petType);
        dayCount = 1; coins = 0;
        achFedUnlocked = false; achBathUnlocked = false;

        buildGameScene();

        try {
            String bgmPath = getClass().getResource("/com/example/virtualpetgame/bgm.mp3").toExternalForm();
            Media bgmMedia = new Media(bgmPath);
            bgmPlayer = new MediaPlayer(bgmMedia);
            bgmPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            bgmPlayer.setVolume(0.3);
            bgmPlayer.play();
        } catch (Exception e) { }

        window.setScene(gameScene);
        startGameLoops();
    }

    private void buildGameScene() {
        mainCard = new VBox(15);
        mainCard.getStyleClass().add("mobile-card");
        mainCard.setMaxSize(440, 720);

        Button backBtn = new Button("⬅️ Give Up");
        backBtn.getStyleClass().addAll("button", "btn-back");
        backBtn.setOnAction(e -> {
            decayTimer.stop(); dayNightTimer.stop();
            if (bgmPlayer != null) bgmPlayer.stop();
            window.setScene(modeScene); // Go all the way back to mode selection
        });

        HBox header = new HBox(50);
        header.setAlignment(Pos.CENTER);
        dayLabel = new Label("Day: 1 / 7");
        dayLabel.setStyle("-fx-font-weight: 900; -fx-font-size: 16px; -fx-text-fill: #a29bfe;");
        coinLabel = new Label("🪙 " + coins);
        coinLabel.setStyle("-fx-font-weight: 900; -fx-font-size: 16px; -fx-text-fill: #feca57;");
        header.getChildren().addAll(backBtn, dayLabel, coinLabel);

        VBox infoBox = new VBox(5);
        infoBox.setAlignment(Pos.CENTER);
        petInfoLabel = new Label(pet.getName() + " the " + pet.getType());
        petInfoLabel.getStyleClass().add("title-text");
        moodLabel = new Label("Happy! 🙂");
        moodLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #636e72; -fx-font-weight: bold;");
        strikeLabel = new Label("Strikes: 0");
        strikeLabel.setStyle("-fx-font-weight: 900; -fx-text-fill: #ff7675;");
        infoBox.getChildren().addAll(petInfoLabel, moodLabel, strikeLabel);

        String imgPath = pet.getType().equals("Dog") ? "/com/example/virtualpetgame/goldo.gif" :
                pet.getType().equals("Female Cat") ? "/com/example/virtualpetgame/cat3.gif" :
                        "/com/example/virtualpetgame/cat.gif";

        ImageView petView = new ImageView();
        try {
            Image petImg = new Image(getClass().getResourceAsStream(imgPath));
            petView.setImage(petImg);
            petView.setFitWidth(170); petView.setFitHeight(170); petView.setPreserveRatio(true);
        } catch (Exception e) {}

        ScaleTransition breathe = new ScaleTransition(Duration.seconds(1.5), petView);
        breathe.setByX(0.04); breathe.setByY(0.04);
        breathe.setCycleCount(Timeline.INDEFINITE); breathe.setAutoReverse(true); breathe.play();

        ToggleGroup playerGroup = new ToggleGroup();
        RadioButton p1Radio = new RadioButton(pet.getPlayer1Name()); p1Radio.setToggleGroup(playerGroup); p1Radio.setSelected(true); p1Radio.getStyleClass().add("radio-button");
        RadioButton p2Radio = new RadioButton(pet.getPlayer2Name()); p2Radio.setToggleGroup(playerGroup); p2Radio.getStyleClass().add("radio-button");
        HBox toggleBox = new HBox(20, p1Radio, p2Radio);
        toggleBox.setAlignment(Pos.CENTER); toggleBox.setStyle("-fx-background-color: #ffeaa7; -fx-padding: 8 16; -fx-background-radius: 30;");

        // NEW: Hide the toggle box if it's Single Player Mode!
        if (!isCoupleMode) {
            toggleBox.setVisible(false);
            toggleBox.setManaged(false); // Removes it from layout entirely
        }

        VBox statsPanel = new VBox(10);
        statsPanel.setAlignment(Pos.CENTER);

        healthBar = new ProgressBar(1.0); healthBar.setId("health-bar");
        hungerBar = new ProgressBar(0.5); hungerBar.setId("hunger-bar");
        happinessBar = new ProgressBar(0.5); happinessBar.setId("happiness-bar");
        energyBar = new ProgressBar(0.5); energyBar.setId("energy-bar");
        cleanlinessBar = new ProgressBar(1.0); cleanlinessBar.setId("cleanliness-bar");

        healthBar.setPrefWidth(250); hungerBar.setPrefWidth(250); happinessBar.setPrefWidth(250);
        energyBar.setPrefWidth(250); cleanlinessBar.setPrefWidth(250);

        statsPanel.getChildren().addAll(
                createLabeledBar("Health", healthBar),
                createLabeledBar("Hunger", hungerBar),
                createLabeledBar("Happy", happinessBar),
                createLabeledBar("Energy", energyBar),
                createLabeledBar("Clean", cleanlinessBar)
        );

        HBox row1 = new HBox(10); row1.setAlignment(Pos.CENTER);
        HBox row2 = new HBox(10); row2.setAlignment(Pos.CENTER);

        Button feedBtn = new Button("🍓 Feed"); feedBtn.getStyleClass().addAll("button", "btn-feed");
        Button playBtn = new Button("🎾 Play"); playBtn.getStyleClass().addAll("button", "btn-play");
        Button sleepBtn = new Button("💤 Nap"); sleepBtn.getStyleClass().addAll("button", "btn-sleep");
        Button batheBtn = new Button("🛁 Wash"); batheBtn.getStyleClass().addAll("button", "btn-bathe");
        Button healBtn = new Button("💊 Heal"); healBtn.getStyleClass().addAll("button", "btn-heal");
        Button boostBtn = new Button("✨ Boost (20🪙)"); boostBtn.getStyleClass().addAll("button", "btn-boost");

        row1.getChildren().addAll(feedBtn, playBtn, healBtn);
        row2.getChildren().addAll(sleepBtn, batheBtn, boostBtn);

        mainCard.getChildren().addAll(header, infoBox, petView, toggleBox, statsPanel, row1, row2);
        mainCard.setAlignment(Pos.TOP_CENTER);

        feedBtn.setOnAction(e -> { playSound("crunch.mp3"); pet.feed(p1Radio.isSelected() ? 1 : 2); updateBars(); });
        playBtn.setOnAction(e -> { playSound(pet.getType().equals("Dog") ? "bark.mp3" : "meow.mp3"); pet.play(p1Radio.isSelected() ? 1 : 2); updateBars(); });
        sleepBtn.setOnAction(e -> { playSound("snore.mp3"); pet.sleep(p1Radio.isSelected() ? 1 : 2); updateBars(); });
        batheBtn.setOnAction(e -> { playSound("splash.mp3"); pet.bathe(p1Radio.isSelected() ? 1 : 2); updateBars(); });
        healBtn.setOnAction(e -> { playSound("click.mp3"); pet.heal(p1Radio.isSelected() ? 1 : 2); updateBars(); });

        boostBtn.setOnAction(e -> {
            if (coins >= 20) { coins -= 20; playSound("snore.mp3"); pet.sleep(p1Radio.isSelected() ? 1 : 2); updateBars(); }
            else { showAlert("Need more coins!"); }
        });

        updateBars();

        StackPane background = new StackPane(mainCard);
        gameScene = new Scene(background, 600, 800);
        gameScene.getStylesheets().add(generateDynamicCSS());
    }

    private void startGameLoops() {
        decayTimer = new Timeline(new KeyFrame(Duration.seconds(5), e -> {
            pet.decay(); updateBars();
        }));
        decayTimer.setCycleCount(Timeline.INDEFINITE); decayTimer.play();

        dayNightTimer = new Timeline(new KeyFrame(Duration.seconds(2), e -> {
            isDay = !isDay;
            if (isDay) {
                mainCard.getStyleClass().remove("dark-mode-card"); mainCard.getStyleClass().add("mobile-card");
                petInfoLabel.setStyle("-fx-text-fill: #ff7675;"); moodLabel.setStyle("-fx-text-fill: #636e72;");
                dayCount++;
                if (dayCount > 7) { endTrial(); return; }
                dayLabel.setText("Day: " + dayCount + " / 7");
            } else {
                mainCard.getStyleClass().remove("mobile-card"); mainCard.getStyleClass().add("dark-mode-card");
                petInfoLabel.setStyle("-fx-text-fill: #dfe6e9;"); moodLabel.setStyle("-fx-text-fill: #b2bec3;");
                pet.decay();
            }
            updateBars();
        }));
        dayNightTimer.setCycleCount(Timeline.INDEFINITE); dayNightTimer.play();
    }

    private void updateBars() {
        hungerBar.setProgress(pet.getHunger() / 100.0);
        happinessBar.setProgress(pet.getHappiness() / 100.0);
        energyBar.setProgress(pet.getEnergy() / 100.0);
        cleanlinessBar.setProgress(pet.getCleanliness() / 100.0);
        healthBar.setProgress(pet.getHealth() / 100.0);

        coinLabel.setText("🪙 " + coins);
        strikeLabel.setText("Strikes: " + pet.getStrikes());

        if (pet.getHappiness() > 80) { coins += 2; }

        if (pet.isSick()) { moodLabel.setText("Sick 🤢 (Needs Healing!)"); moodLabel.setStyle("-fx-text-fill: #ff6b6b; -fx-font-weight: bold;"); }
        else {
            moodLabel.setStyle("-fx-text-fill: #636e72; -fx-font-weight: bold;");
            if (pet.getHunger() > 80) { moodLabel.setText("Very Hungry 😡"); }
            else if (pet.getCleanliness() < 30) { moodLabel.setText("Very Dirty 🤢"); }
            else if (pet.getEnergy() < 20) { moodLabel.setText("Very Tired 😴"); }
            else if (pet.getHappiness() < 20) { moodLabel.setText("Sad 😢"); }
            else if (pet.getHappiness() > 80) { moodLabel.setText("Super Happy! 😊"); }
            else { moodLabel.setText("Normal 🙂"); }
        }

        if (pet.getTimesFed() == 5 && !achFedUnlocked) {
            achFedUnlocked = true; showAlert("🏆 ACHIEVEMENT UNLOCKED: Master Chef! (Fed 5 times)"); coins += 20;
        }
        if (pet.getTimesBathed() == 3 && !achBathUnlocked) {
            achBathUnlocked = true; showAlert("🏆 ACHIEVEMENT UNLOCKED: Squeaky Clean! (Bathed 3 times)"); coins += 20;
        }
    }

    private void endTrial() {
        decayTimer.stop(); dayNightTimer.stop();
        if (bgmPlayer != null) bgmPlayer.stop();

        int score = 100 - (pet.getStrikes() * 15);
        if (score < 0) score = 0;

        int p1Score = pet.getPlayer1Score(); int p2Score = pet.getPlayer2Score();

        // NEW: Dynamic Text based on Mode Selection
        String slackerText = "";
        if (isCoupleMode) {
            if (p1Score > p2Score + 5) slackerText = "\n🚨 " + pet.getPlayer2Name() + " needs to step up!";
            else if (p2Score > p1Score + 5) slackerText = "\n🚨 " + pet.getPlayer1Name() + " needs to step up!";
            else slackerText = "\n🤝 Great teamwork! Both helped out.";
        } else {
            slackerText = "\n⭐ Amazing job taking care of your pet!";
        }

        VBox reportCard = new VBox(20);
        reportCard.setAlignment(Pos.CENTER);
        reportCard.setMaxSize(450, 550);

        Label title = new Label();
        Label verdict = new Label();

        if (score >= 70) {
            reportCard.getStyleClass().add("certificate-card");
            title.setText("🏆 Certificate of Adoption 🏆");
            title.setStyle("-fx-font-size: 20px; -fx-font-weight: 900; -fx-text-fill: #d35400;");
            verdict.setText("This certifies that you are officially ready to adopt a real pet!");
            playSound("crunch.mp3");
        } else {
            reportCard.getStyleClass().add("mobile-card");
            title.setText("Trial Failed ❌");
            title.getStyleClass().add("title-text");
            verdict.setText("Verdict: Try keeping a houseplant alive first. 🌵");
        }

        Label scoreLabel = new Label("Adoption Readiness: " + score + "%");
        scoreLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: 900; -fx-text-fill: " + (score >= 70 ? "#00b894;" : "#ff7675;"));

        // NEW: Dynamic Report Card Body
        Label statsLabel;
        if (isCoupleMode) {
            statsLabel = new Label(
                    pet.getPlayer1Name() + "'s Effort: " + p1Score + " actions\n" +
                            pet.getPlayer2Name() + "'s Effort: " + p2Score + " actions\n" +
                            "Neglect Strikes: " + pet.getStrikes() +
                            slackerText
            );
        } else {
            statsLabel = new Label(
                    "Total Effort: " + p1Score + " actions\n" +
                            "Neglect Strikes: " + pet.getStrikes() +
                            slackerText
            );
        }

        statsLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #636e72; -fx-text-alignment: center;");
        verdict.setStyle("-fx-font-size: 16px; -fx-font-weight: 900; -fx-text-fill: #2d3436; -fx-text-alignment: center; -fx-wrap-text: true;");

        HBox btnBox = new HBox(15);
        btnBox.setAlignment(Pos.CENTER);

        // 📥 THE NEW DOWNLOAD BUTTON LOGIC
        if (score >= 70) {
            final int finalScore = score; // 👈 Add this line! It creates a frozen, safe copy.

            Button downloadBtn = new Button("📥 Save Cert");
            downloadBtn.getStyleClass().addAll("button", "btn-boost");
            downloadBtn.setOnAction(e -> generateHTMLCertificate(finalScore)); // 👈 Pass in the safe copy here
            btnBox.getChildren().add(downloadBtn);
        }

        Button replayBtn = new Button("🔄 Replay / Main Menu");
        replayBtn.getStyleClass().addAll("button", "btn-play");
        replayBtn.setOnAction(e -> window.setScene(modeScene)); // Back to main menu

        Button exitBtn = new Button("❌ Exit");
        exitBtn.getStyleClass().addAll("button", "btn-heal");
        exitBtn.setOnAction(e -> Platform.exit());

        btnBox.getChildren().addAll(replayBtn, exitBtn);

        reportCard.getChildren().addAll(title, scoreLabel, statsLabel, verdict, btnBox);

        StackPane background = new StackPane(reportCard);
        reportScene = new Scene(background, 600, 800);
        reportScene.getStylesheets().add(generateDynamicCSS());
        window.setScene(reportScene);
    }

    // 🖨️ THE HTML CERTIFICATE GENERATOR ENGINE
    private void generateHTMLCertificate(int score) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Certificate");
        fileChooser.setInitialFileName(pet.getName() + "_Certificate.html");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("HTML Files", "*.html"));

        File file = fileChooser.showSaveDialog(window);
        if (file != null) {
            try {
                FileWriter writer = new FileWriter(file);
                String owners = isCoupleMode ? pet.getPlayer1Name() + " & " + pet.getPlayer2Name() : "The Player";
                String html = "<html><head><style>" +
                        "body { font-family: 'Segoe UI', Arial, sans-serif; background-color: #fdf6e3; text-align: center; padding: 50px; }" +
                        ".cert { border: 12px double #f1c40f; padding: 50px; background: white; border-radius: 10px; box-shadow: 0 0 20px rgba(0,0,0,0.2); max-width: 700px; margin: auto; }" +
                        "h1 { color: #d35400; font-size: 45px; margin-bottom: 10px; }" +
                        "h2 { color: #2c3e50; font-size: 28px; }" +
                        "p { font-size: 20px; color: #7f8c8d; }" +
                        ".score { font-size: 26px; font-weight: bold; color: #27ae60; background: #e8f8f5; padding: 10px; border-radius: 10px; display: inline-block; }" +
                        "</style></head><body>" +
                        "<div class='cert'>" +
                        "<h1>🏆 Official Certificate of Adoption 🏆</h1>" +
                        "<p>This document officially certifies that</p>" +
                        "<h2>" + owners + "</h2>" +
                        "<p>have successfully completed the rigorous 7-Day Readiness Trial and are officially authorized to adopt</p>" +
                        "<h2>" + pet.getName() + " the " + pet.getType() + "</h2>" +
                        "<p class='score'>Final Readiness Score: " + score + "%</p>" +
                        "<br><br><p><i>Issued by the Virtual Pet Adoption Engine</i></p>" +
                        "</div></body></html>";
                writer.write(html);
                writer.close();
                showAlert("Certificate Saved! Double-click the file to open it in your browser to view or print.");
            } catch (Exception ex) {
                showAlert("Error: Could not save the certificate.");
            }
        }
    }

    private HBox createLabeledBar(String text, ProgressBar bar) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        Label label = new Label(text);
        label.setPrefWidth(75);
        label.setStyle("-fx-font-weight: 900; -fx-text-fill: #a29bfe; -fx-font-size: 14px;");
        box.getChildren().addAll(label, bar);
        return box;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null); alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) { launch(args); }
}