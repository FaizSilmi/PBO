package com.inventory.login;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Tugas3_LoginJavaFX extends Application {

    @Override
    public void start(Stage primaryStage) {
        // --- 1. ROOT LAYOUT (VBox berdasarkan Diagram Scene Graph) ---
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #ffffff; -fx-border-color: #dcdcdc; -fx-border-radius: 10; -fx-background-radius: 10;");

        // --- 2. KOMPONEN UI ---
        Label lblTitle = new Label("LOGIN SISTEM");
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        TextField tfNim = new TextField();
        tfNim.setPromptText("NIM (10 Digit)");
        tfNim.setMaxWidth(250);

        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Password (Min 6 Karakter)");
        pfPass.setMaxWidth(250);

        Button btnMasuk = new Button("MASUK");
        btnMasuk.setMaxWidth(250);
        btnMasuk.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        // Label Bind Validasi
        Label lblValidation = new Label();
        lblValidation.setTextFill(Color.RED);
        lblValidation.setFont(Font.font("Arial", 12));

        // Menambahkan semua komponen ke VBox (Sesuai Diagram)
        root.getChildren().addAll(lblTitle, tfNim, pfPass, btnMasuk, lblValidation);

        // --- 3. VALIDASI REAL-TIME ---
        tfNim.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                tfNim.setText(newValue.replaceAll("[^\\d]", ""));
            }
            if (tfNim.getText().length() > 10) {
                tfNim.setText(tfNim.getText().substring(0, 10));
            }
        });

        // --- 4. ANIMASI FADE IN (Saat Aplikasi Dibuka) ---
        FadeTransition fade = new FadeTransition(Duration.seconds(2), root);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        // --- 5. LOGIKA TOMBOL & SHAKE ANIMATION ---
        btnMasuk.setOnAction(e -> {
            String nim = tfNim.getText();
            String pass = pfPass.getText();

            if (nim.length() == 10 && pass.length() >= 6) {
                lblValidation.setTextFill(Color.GREEN);
                lblValidation.setText("Validasi Berhasil! Mencoba masuk...");
            } else {
                lblValidation.setTextFill(Color.RED);
                lblValidation.setText("NIM harus 10 digit & Password min 6 karakter!");
                
                // Shake Animation jika salah
                TranslateTransition shake = new TranslateTransition(Duration.millis(50), root);
                shake.setByX(10);
                shake.setCycleCount(6);
                shake.setAutoReverse(true);
                shake.play();
            }
        });

        // --- 6. SCENE & STAGE ---
        Scene scene = new Scene(root, 400, 450);
        primaryStage.setTitle("Tugas 3 - JavaFX Login Animation");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}