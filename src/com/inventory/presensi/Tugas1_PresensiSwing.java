package com.inventory.presensi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets; // Penting: Tambahkan ini
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Tugas1_PresensiSwing extends JFrame {
    private final Path FILE = Paths.get("presensi.txt");
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    
    private JTextField tfNim, tfNama;
    private DefaultTableModel model;
    private JLabel lblStatus;

    public Tugas1_PresensiSwing() {
        // 1. Pengaturan Frame
        setTitle("Sistem Presensi - Tugas 1");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(750, 500);
        setLayout(new BorderLayout(10, 10));

        // 2. Panel Input (Atas)
        JPanel pnlInput = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        tfNim = new JTextField(10);
        tfNama = new JTextField(15);
        JButton btnAbsen = new JButton("Absen Sekarang");
        btnAbsen.setBackground(new Color(144, 238, 144));

        pnlInput.add(new JLabel("NIM:"));
        pnlInput.add(tfNim);
        pnlInput.add(new JLabel("Nama:"));
        pnlInput.add(tfNama);
        pnlInput.add(btnAbsen);

        // 3. Tabel (Tengah)
        model = new DefaultTableModel(new String[]{"No", "NIM", "Nama", "Tanggal", "Waktu"}, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        // 4. Panel Bawah (Status & Tombol Rekap)
        JPanel pnlSouth = new JPanel(new BorderLayout());
        lblStatus = new JLabel(" Siap absen");
        lblStatus.setFont(new Font("SansSerif", Font.ITALIC, 12));
        
        JButton btnRekap = new JButton("Refresh Rekap");
        pnlSouth.add(lblStatus, BorderLayout.WEST);
        pnlSouth.add(btnRekap, BorderLayout.EAST);
        pnlSouth.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // 5. Event Handling
        btnAbsen.addActionListener(e -> simpanPresensi());
        btnRekap.addActionListener(e -> bacaRekap());

        // 6. Menyusun ke Frame
        add(pnlInput, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(pnlSouth, BorderLayout.SOUTH);

        // 7. Inisialisasi Data
        setLocationRelativeTo(null);
        bacaRekap(); // Langsung tampilkan data lama saat buka aplikasi
    }

    private void simpanPresensi() {
        String nim = tfNim.getText().trim();
        String nama = tfNama.getText().trim();

        if (nim.isEmpty() || nama.isEmpty()) {
            lblStatus.setText("Error: NIM dan Nama wajib diisi!");
            lblStatus.setForeground(Color.RED);
            return;
        }

        String waktu = LocalDateTime.now().format(fmt);
        String line = String.format("%s,%s,%s%n", nim, nama, waktu);

        try {
            Files.writeString(FILE, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            
            lblStatus.setText("Absen berhasil disimpan pada: " + waktu);
            lblStatus.setForeground(new Color(0, 100, 0));
            
            tfNim.setText("");
            tfNama.setText("");
            bacaRekap(); // Refresh tabel otomatis
        } catch (IOException ex) {
            lblStatus.setText("Gagal simpan ke file!");
            lblStatus.setForeground(Color.RED);
        }
    }

    private void bacaRekap() {
        model.setRowCount(0);
        if (!Files.exists(FILE)) return;

        try {
            var lines = Files.readAllLines(FILE, StandardCharsets.UTF_8);
            int no = 1;
            for (String l : lines) {
                String[] p = l.split(",");
                if (p.length == 3) {
                    // Split tanggal dan waktu dari string waktu (dd-MM-yyyy HH:mm)
                    String tanggal = p[2].substring(0, 10);
                    String jam = p[2].substring(11);
                    model.addRow(new Object[]{no++, p[0], p[1], tanggal, jam});
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal membaca file presensi!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Tugas1_PresensiSwing().setVisible(true));
    }
}