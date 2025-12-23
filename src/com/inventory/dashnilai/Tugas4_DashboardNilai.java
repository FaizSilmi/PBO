package com.inventory.dashnilai;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class Tugas4_DashboardNilai extends Application {

    @Override
    public void start(Stage primaryStage) {
        // --- 1. ROOT LAYOUT (BorderPane sesuai gambar) ---
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        // --- 2. TOP: Label Dashboard Nilai ---
        Label lblTitle = new Label("Dashboard Nilai Mahasiswa");
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        BorderPane.setAlignment(lblTitle, Pos.CENTER);
        root.setTop(lblTitle);

        // --- 3. CENTER: LineChart Tren Semester ---
        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Semester");
        NumberAxis yAxis = new NumberAxis(0, 4, 0.5);
        yAxis.setLabel("IPK");

        LineChart<Number, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Tren IPK Per Semester");

        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("IPK");
        series.getData().add(new XYChart.Data<>(1, 3.2));
        series.getData().add(new XYChart.Data<>(2, 3.5));
        series.getData().add(new XYChart.Data<>(3, 3.8));
        series.getData().add(new XYChart.Data<>(4, 3.9));

        lineChart.getData().add(series);
        root.setCenter(lineChart);

        // --- 4. BOTTOM: TableView Detail Mata Kuliah ---
        TableView<MataKuliah> table = new TableView<>();
        
        TableColumn<MataKuliah, String> colKode = new TableColumn<>("Kode MK");
        colKode.setCellValueFactory(data -> data.getValue().kodeProperty());

        TableColumn<MataKuliah, String> colNama = new TableColumn<>("Nama Mata Kuliah");
        colNama.setCellValueFactory(data -> data.getValue().namaProperty());

        TableColumn<MataKuliah, String> colNilai = new TableColumn<>("Nilai");
        colNilai.setCellValueFactory(data -> data.getValue().nilaiProperty());

        table.getColumns().addAll(colKode, colNama, colNilai);
        table.setItems(getSampleData());
        table.setPrefHeight(150);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        VBox bottomBox = new VBox(10, new Label("Detail Nilai Terakhir:"), table);
        bottomBox.setPadding(new Insets(10, 0, 0, 0));
        root.setBottom(bottomBox);

        // --- 5. SCENE & STAGE ---
        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("Tugas 4 - Dashboard Visualisasi Data");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Helper data untuk TableView
    private ObservableList<MataKuliah> getSampleData() {
        return FXCollections.observableArrayList(
            new MataKuliah("INF01", "Pemrograman Berorientasi Objek", "A"),
            new MataKuliah("INF02", "Struktur Data", "A-"),
            new MataKuliah("INF03", "Basis Data", "B+")
        );
    }

    // Inner class untuk model data tabel
    public static class MataKuliah {
        private final SimpleStringProperty kode;
        private final SimpleStringProperty nama;
        private final SimpleStringProperty nilai;

        public MataKuliah(String kode, String nama, String nilai) {
            this.kode = new SimpleStringProperty(kode);
            this.nama = new SimpleStringProperty(nama);
            this.nilai = new SimpleStringProperty(nilai);
        }
        public SimpleStringProperty kodeProperty() { return kode; }
        public SimpleStringProperty namaProperty() { return nama; }
        public SimpleStringProperty nilaiProperty() { return nilai; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}