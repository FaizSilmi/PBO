package com.inventory.hybridapp;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Font;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Tugas5_HybridApp {

    public static void main(String[] args) {
        // Menggunakan tema System agar JOptionPane terlihat modern
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}

        String[] options = {"Swing Version", "JavaFX Version", "Keluar"};
        int choice = JOptionPane.showOptionDialog(null,
                "Selamat Datang di Hybrid App 2025\nSilahkan pilih engine tampilan yang ingin digunakan:", 
                "Hybrid App Selector",
                JOptionPane.DEFAULT_OPTION, 
                JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);

        if (choice == 0) {
            // Menjalankan Swing
            SwingUtilities.invokeLater(SwingVersion::new);
        } else if (choice == 1) {
            // Menjalankan JavaFX (Menggunakan launcher untuk menghindari error runtime)
            new Thread(() -> Application.launch(JavaFXVersion.class, args)).start();
        } else {
            System.exit(0);
        }
    }

    // --- 1. ENGINE SWING ---
    static class SwingVersion {
        SwingVersion() {
            JFrame f = new JFrame("Hybrid App - Swing Mode 2025");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setSize(450, 300);
            
            JLabel lbl = new JLabel("Engine: SWING", SwingConstants.CENTER);
            lbl.setFont(new Font("Serif", Font.BOLD, 24));
            lbl.setForeground(java.awt.Color.RED);
            
            f.add(lbl, BorderLayout.CENTER);
            f.add(new JLabel("Versi ini menggunakan javax.swing library", SwingConstants.CENTER), BorderLayout.SOUTH);
            
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        }
    }

    // --- 2. ENGINE JAVAFX ---
    public static class JavaFXVersion extends Application {
        @Override
        public void start(Stage stage) {
            Label label = new Label("Engine: JAVAFX");
            label.setStyle("-fx-font-size: 32; -fx-font-weight: bold; -fx-text-fill: #1e88e5;");
            
            Label subLabel = new Label("Versi ini menggunakan javafx library 2025");
            subLabel.setStyle("-fx-font-size: 14; -fx-text-fill: #555555;");

            VBox layout = new VBox(20, label, subLabel);
            layout.setAlignment(Pos.CENTER);
            layout.setStyle("-fx-background-color: #f0f7ff;");

            Scene scene = new Scene(layout, 500, 400);
            stage.setScene(scene);
            stage.setTitle("Hybrid App - JavaFX Mode 2025");
            
            // Memastikan aplikasi benar-benar tertutup saat window X ditekan
            stage.setOnCloseRequest(e -> System.exit(0));
            stage.show();
        }
    }
}