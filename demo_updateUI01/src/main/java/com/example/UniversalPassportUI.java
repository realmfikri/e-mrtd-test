package com.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;

public class UniversalPassportUI extends JFrame {

    // ====== NAV (CardLayout) ======
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    // ====== Page 1: Form ======
    private JTextField tfDoc, tfDob, tfExp;
    private JButton btnScan;

    // ====== Page 2: Result ======
    private JLabel lblPhoto;
    private JLabel vDoc, vName, vNationality, vDob, vExp, vImageMime, vImageSize;
    private JTextArea taMRZ;
    private JButton btnBack;

    public UniversalPassportUI() {
        super("ePassport Login Page");

        // 1) scale semua default font LAF (komponen yang dibuat SETELAH ini ikut besar)
        scaleUIDefaults(1.90f); // ~50% lebih besar

        // Fullscreen window (tetap decorated biar ada tombol close)
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        root.add(buildFormPage(), "form");
        root.add(buildResultPage(), "result");
        setContentPane(root);

        // 2) bump font seluruh komponen yang SUDAH ada
        bumpFonts(root, 1.90f); // tambah ~40%

        cards.show(root, "form");
    }

    // ====== Page 1 (Form) ======
    private JPanel buildFormPage() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(24, 32, 24, 32));
        p.setBackground(Color.WHITE);

        var title = new JLabel("ePassport Login Page", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setBorder(new EmptyBorder(8, 0, 24, 0));
        p.add(title, BorderLayout.NORTH);

        // form grid
        var form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        var gc = new GridBagConstraints();
        gc.insets = new Insets(10, 10, 10, 10);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        tfDoc = new JTextField(20);
        tfDob = new JTextField(20);
        tfExp = new JTextField(20);

        int r = 0;
        addRow(form, gc, r++, "Nomor Dokumen (Document Number):", tfDoc);
        addRow(form, gc, r++, "Tanggal Lahir (Date of Birth) [YYMMDD]:", tfDob);
        addRow(form, gc, r++, "Tanggal Kadaluarsa (Date of Expiry) [YYMMDD]:", tfExp);

        btnScan = new JButton("Scan ePassport");
        btnScan.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnScan.addActionListener(e -> startScan());
        gc.gridx = 1; gc.gridy = r++;
        gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        form.add(btnScan, gc);

        p.add(form, BorderLayout.CENTER);
        return p;
    }

    private static void addRow(JPanel form, GridBagConstraints gc, int row, String label, JComponent field) {
        var l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        gc.gridx = 0; gc.gridy = row; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;
        form.add(l, gc);
        gc.gridx = 1; gc.gridy = row; gc.weightx = 1.0; gc.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, gc);
    }

    // ====== Page 2 (Result) ======
    private JPanel buildResultPage() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(24, 32, 24, 32));
        p.setBackground(Color.WHITE);

        var title = new JLabel("ePassport Result", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setBorder(new EmptyBorder(8, 0, 24, 0));
        p.add(title, BorderLayout.NORTH);

        var center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        var gc = new GridBagConstraints();
        gc.insets = new Insets(8, 12, 8, 12);
        gc.anchor = GridBagConstraints.NORTHWEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        // Foto di kiri
        lblPhoto = new JLabel("No Photo", SwingConstants.CENTER);
        lblPhoto.setPreferredSize(new Dimension(360, 480));
        lblPhoto.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        gc.gridx = 0; gc.gridy = 0; gc.gridheight = 6; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        center.add(lblPhoto, gc);

        // Data di kanan
        var dataPanel = new JPanel(new GridBagLayout());
        dataPanel.setOpaque(false);
        var g2 = new GridBagConstraints();
        g2.insets = new Insets(6, 6, 6, 6);
        g2.anchor = GridBagConstraints.WEST;
        g2.fill = GridBagConstraints.HORIZONTAL;

        vDoc = addKV(dataPanel, g2, 0, "Document Number:");
        vName = addKV(dataPanel, g2, 1, "Full Name:");
        vNationality = addKV(dataPanel, g2, 2, "Nationality:");
        vDob = addKV(dataPanel, g2, 3, "Date of Birth (YYMMDD):");
        vExp = addKV(dataPanel, g2, 4, "Date of Expiry (YYMMDD):");
        /*
        vImageMime = addKV(dataPanel, g2, 5, "Image MIME:");
        vImageSize = addKV(dataPanel, g2, 6, "Image Size:");

        // MRZ box
        var mrzLabel = new JLabel("MRZ (raw):");
        mrzLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.gridx = 0; g2.gridy = 7; g2.weightx = 0; g2.gridwidth = 1;
        dataPanel.add(mrzLabel, g2);

        taMRZ = new JTextArea(4, 40);
        taMRZ.setLineWrap(true);
        taMRZ.setWrapStyleWord(true);
        taMRZ.setEditable(false);
        taMRZ.setFont(new Font("Monospaced", Font.PLAIN, 16));
        var sp = new JScrollPane(taMRZ);
        g2.gridx = 1; g2.gridy = 7; g2.weightx = 1; g2.gridwidth = 1;
        dataPanel.add(sp, g2);
        */

        gc.gridx = 1; gc.gridy = 0; gc.gridheight = 1; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL;
        center.add(dataPanel, gc);

        p.add(center, BorderLayout.CENTER);

        // Bottom bar
        var bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnBack = new JButton("Back");
        btnBack.addActionListener(e -> cards.show(root, "form"));
        bottom.add(btnBack);
        p.add(bottom, BorderLayout.SOUTH);

        return p;
    }

    private static JLabel addKV(JPanel panel, GridBagConstraints g2, int row, String key) {
        var lk = new JLabel(key);
        lk.setFont(new Font("Segoe UI", Font.BOLD, 18));
        var lv = new JLabel("-");
        lv.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        g2.gridx = 0; g2.gridy = row; g2.weightx = 0;
        panel.add(lk, g2);
        g2.gridx = 1; g2.gridy = row; g2.weightx = 1;
        panel.add(lv, g2);
        return lv;
    }

    // ====== Actions ======
    private void startScan() {
        btnScan.setEnabled(false);

        final String doc = normDoc(tfDoc.getText());
        final String dob = normDate6(tfDob.getText());
        final String exp = normDate6(tfExp.getText());

        // Validasi simple
        if (doc.length() != 9 || dob.length() != 6 || exp.length() != 6) {
            JOptionPane.showMessageDialog(this,
                    "Input tidak valid.\nNomor Dokumen harus 8-9 karakter.\nDate of Birth dan Date of Expiry harus YYMMDD.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            btnScan.setEnabled(true);
            return;
        }

        // Background thread supaya UI nggak freeze
        new Thread(() -> {
            try {
                PassportData data = UniversalPassportReader.readPassport(doc, dob, exp);
                SwingUtilities.invokeLater(() -> showResult(data));
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                            "Paspor tidak terbaca / data tidak valid.\n" +
                            "Cek reader, paspor menempel, dan input MRZ.\n\n" +
                            "[" + ex.getClass().getSimpleName() + "] " + ex.getMessage(),
                            "Authentication Failed", JOptionPane.ERROR_MESSAGE);
                    btnScan.setEnabled(true);
                });
            }
        }, "scan-thread").start();
    }

// ===== gantikan isi showResult(...) kamu dengan ini =====
private void showResult(PassportData p) {
    vDoc.setText(formatDoc(p.documentNumber()));
    vName.setText(formatNameComma(p.fullName()));
    vNationality.setText(countryName(p.nationality()));
    vDob.setText(nullToDash(p.dateOfBirth()));
    vExp.setText(nullToDash(p.dateOfExpiry()));
    //vImageMime.setText(nullToDash(p.imageMime()));
    //vImageSize.setText(p.imageBytes() == null ? "-" : (p.imageBytes().length + " bytes"));
    //taMRZ.setText(p.mrz() == null ? "-" : p.mrz());

    setPhoto(p.imageBytes(), p.imageMime());
    cards.show(root, "result");
    btnScan.setEnabled(true);
}

// ====== Helpers ======

// Hapus semua '<' dari nomor dokumen
private static String formatDoc(String s) {
    if (s == null || s.isBlank()) return "-";
    return s.replace("<", "");
}

// Tampilkan nama sebagai "KATA_PERTAMA, sisa_kata"
private static String formatNameComma(String s) {
    if (s == null) return "-";
    s = s.trim().replaceAll("\\s+", " ");
    if (s.isEmpty()) return "-";
    String[] parts = s.split(" ");
    if (parts.length == 1) return parts[0];
    StringBuilder rest = new StringBuilder();
    for (int i = 1; i < parts.length; i++) {
        if (i > 1) rest.append(' ');
        rest.append(parts[i]);
    }
    return parts[0] + ", " + rest.toString();
}

// Map kode negara MRZ ke nama negara (minimal yang diperlukan)
private static String countryName(String code) {
    if (code == null || code.isBlank()) return "-";
    String c = code.trim().toUpperCase();
    switch (c) {
        case "IDN": return "INDONESIA";
        case "USA": return "UNITED STATES";
        case "GBR": return "UNITED KINGDOM";
        case "AUS": return "AUSTRALIA";
        case "MYS": return "MALAYSIA";
        case "SGP": return "SINGAPORE";
        // tambahkan bila perlu...
        default:     return c; // fallback: tampilkan kode aslinya
    }
}

    private void setPhoto(byte[] bytes, String mime) {
        if (bytes == null || bytes.length == 0) {
            lblPhoto.setText("No Photo");
            lblPhoto.setIcon(null);
            return;
        }
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img == null) {
                // Kemungkinan JPEG2000 tanpa codec
                lblPhoto.setText("Image not decodable.\n(Install JPEG2000 codec)");
                lblPhoto.setIcon(null);
                return;
            }
            Image scaled = img.getScaledInstance(lblPhoto.getWidth(), lblPhoto.getHeight(), Image.SCALE_SMOOTH);
            lblPhoto.setIcon(new ImageIcon(scaled));
            lblPhoto.setText("");
        } catch (Exception e) {
            lblPhoto.setText("Error load image: " + e.getMessage());
            lblPhoto.setIcon(null);
        }
    }

    private static String normDoc(String s) {
        if (s == null) return "";
        s = s.trim().toUpperCase().replace(" ", "");
        s = s.replaceAll("[^A-Z0-9<]", "");
        if (s.length() > 9) s = s.substring(0, 9);
        while (s.length() < 9) s = s + "<";
        return s;
    }

    private static String normDate6(String s) {
        if (s == null) return "";
        s = s.trim().replaceAll("\\D", "");
        if (s.length() > 6) s = s.substring(0, 6);
        return s;
    }

    private static String nullToDash(String s) {
        return (s == null || s.isBlank()) ? "-" : s;
    }

    // ====== Global font scalers ======
    // Scale default font UIManager (pengaruhnya ke komponen yang DIBUAT setelah ini)
    private static void scaleUIDefaults(float factor) {
        java.util.Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object k = keys.nextElement();
            Object v = UIManager.get(k);
            if (v instanceof Font f) {
                UIManager.put(k, f.deriveFont(f.getSize2D() * factor));
            }
        }
    }

    // Naikkan font semua komponen yang SUDAH ada (rekursif)
    private static void bumpFonts(Component c, float factor) {
        if (c == null) return;
        Font f = c.getFont();
        if (f != null) c.setFont(f.deriveFont(f.getSize2D() * factor));
        if (c instanceof Container cont) {
            for (Component child : cont.getComponents()) bumpFonts(child, factor);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UniversalPassportUI().setVisible(true));
    }
}

