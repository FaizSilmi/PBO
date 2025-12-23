package com.inventory.crudmahasiswa;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.ArrayList;

public class Tugas2_CRUDMahasiswa extends JFrame {

    private final Path FILE = Paths.get("mahasiswa.csv");
    private final String[] KOLOM = {"No", "NIM", "Nama", "Jenis Kelamin", "Prodi", "IPK"};
    private DefaultTableModel model;
    private JTable table;
    private JTextField tfNim, tfNama, tfIpk, tfCari;
    private JComboBox<String> cbJk, cbProdi;
    private TableRowSorter<DefaultTableModel> sorter;

    public Tugas2_CRUDMahasiswa() {
        setTitle("Sistem Manajemen Mahasiswa - Swing Version");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        initUI();
        bacaDariFile();
    }

    private void initUI() {
        // --- PANEL KIRI (FORM INPUT) ---
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Input Data Mahasiswa"));

        tfNim = new JTextField();
        tfNama = new JTextField();
        tfIpk = new JTextField();
        cbJk = new JComboBox<>(new String[]{"Laki-laki", "Perempuan"});
        cbProdi = new JComboBox<>(new String[]{
            "Teknik Informatika", "Sistem Informasi", "Teknik Komputer", "Manajemen Informatika"
        });

        form.add(new JLabel("NIM:")); form.add(tfNim);
        form.add(new JLabel("Nama:")); form.add(tfNama);
        form.add(new JLabel("Jenis Kelamin:")); form.add(cbJk);
        form.add(new JLabel("Prodi:")); form.add(cbProdi);
        form.add(new JLabel("IPK:")); form.add(tfIpk);

        // --- PANEL TOMBOL ---
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnClear = new JButton("Bersihkan");

        btnTambah.setBackground(new Color(144, 238, 144));
        btnHapus.setBackground(new Color(255, 182, 193));

        btnPanel.add(btnTambah); btnPanel.add(btnUbah);
        btnPanel.add(btnHapus); btnPanel.add(btnClear);

        leftPanel.add(form, BorderLayout.NORTH);
        leftPanel.add(btnPanel, BorderLayout.CENTER);

        // --- PANEL TENGAH (TABEL & CARI) ---
        model = new DefaultTableModel(KOLOM, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // Bagian Pencarian (Fix: Tanpa setPromptText)
        JPanel pnlAtasTabel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tfCari = new JTextField(20);
        // Hint manual menggunakan ToolTip
        tfCari.setToolTipText("Ketik Nama atau NIM untuk mencari");
        
        pnlAtasTabel.add(new JLabel("Cari (Nama/NIM): "));
        pnlAtasTabel.add(tfCari);

        JPanel pnlTabel = new JPanel(new BorderLayout());
        pnlTabel.add(pnlAtasTabel, BorderLayout.NORTH);
        pnlTabel.add(new JScrollPane(table), BorderLayout.CENTER);

        // --- EVENT HANDLING ---
        btnTambah.addActionListener(e -> tambahData());
        btnUbah.addActionListener(e -> ubahData());
        btnHapus.addActionListener(e -> hapusData());
        btnClear.addActionListener(e -> clearForm());

        // Logika Filter Pencarian
        tfCari.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String text = tfCari.getText();
                if (text.trim().length() == 0) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                isiFormDariTabel();
            }
        });

        // Susun Frame Utama
        setLayout(new BorderLayout());
        add(pnlTabel, BorderLayout.CENTER);
        add(leftPanel, BorderLayout.WEST);

        setLocationRelativeTo(null);
    }

    private void tambahData() {
        if (!validasiInput()) return;
        
        // Cek duplikasi NIM
        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 1).equals(tfNim.getText())) {
                JOptionPane.showMessageDialog(this, "NIM " + tfNim.getText() + " sudah terdaftar!");
                return;
            }
        }

        model.addRow(new Object[]{
            model.getRowCount() + 1, tfNim.getText(), tfNama.getText(),
            cbJk.getSelectedItem(), cbProdi.getSelectedItem(), tfIpk.getText()
        });
        simpanKeFile();
        clearForm();
    }

    private void ubahData() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel dahulu!");
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        if (!validasiInput()) return;

        model.setValueAt(tfNim.getText(), modelRow, 1);
        model.setValueAt(tfNama.getText(), modelRow, 2);
        model.setValueAt(cbJk.getSelectedItem(), modelRow, 3);
        model.setValueAt(cbProdi.getSelectedItem(), modelRow, 4);
        model.setValueAt(tfIpk.getText(), modelRow, 5);

        simpanKeFile();
        JOptionPane.showMessageDialog(this, "Data Berhasil Diubah!");
    }

    private void hapusData() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int modelRow = table.convertRowIndexToModel(row);
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            model.removeRow(modelRow);
            for (int i = 0; i < model.getRowCount(); i++) model.setValueAt(i + 1, i, 0);
            simpanKeFile();
            clearForm();
        }
    }

    private void clearForm() {
        tfNim.setText(""); tfNama.setText(""); tfIpk.setText("");
        cbJk.setSelectedIndex(0); cbProdi.setSelectedIndex(0);
        table.clearSelection();
    }

    private void isiFormDariTabel() {
        int row = table.getSelectedRow();
        int modelRow = table.convertRowIndexToModel(row);
        tfNim.setText(model.getValueAt(modelRow, 1).toString());
        tfNama.setText(model.getValueAt(modelRow, 2).toString());
        cbJk.setSelectedItem(model.getValueAt(modelRow, 3));
        cbProdi.setSelectedItem(model.getValueAt(modelRow, 4));
        tfIpk.setText(model.getValueAt(modelRow, 5).toString());
    }

    private boolean validasiInput() {
        if (tfNim.getText().isEmpty() || tfNama.getText().isEmpty() || tfIpk.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lengkapi semua data!");
            return false;
        }
        try {
            double ipk = Double.parseDouble(tfIpk.getText());
            if (ipk < 0 || ipk > 4) throw new Exception();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "IPK harus angka (0.0 - 4.0)!");
            return false;
        }
        return true;
    }

    private void simpanKeFile() {
        try {
            List<String> lines = new ArrayList<>();
            for (int i = 0; i < model.getRowCount(); i++) {
                lines.add(String.format("%s,%s,%s,%s,%s",
                    model.getValueAt(i, 1), model.getValueAt(i, 2),
                    model.getValueAt(i, 3), model.getValueAt(i, 4), model.getValueAt(i, 5)));
            }
            Files.write(FILE, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan ke file mahasiswa.csv");
        }
    }

    private void bacaDariFile() {
        if (!Files.exists(FILE)) return;
        try {
            List<String> lines = Files.readAllLines(FILE, StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                String[] d = lines.get(i).split(",");
                if (d.length == 5) model.addRow(new Object[]{i + 1, d[0], d[1], d[2], d[3], d[4]});
            }
        } catch (IOException e) {
            System.err.println("File CSV tidak ditemukan atau rusak.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Tugas2_CRUDMahasiswa().setVisible(true));
    }
}