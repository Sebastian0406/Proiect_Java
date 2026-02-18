import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.print.*;
import javax.imageio.ImageIO;
import java.io.File;

public class ContrastApp extends JFrame {
    private BufferedImage originalImage, processedImage;
    private JLabel imageLabel;
    private JPanel graphPanel;
    private JSlider paramSlider;
    private JComboBox<String> typeCombo;
    private HistogramPanel histOriginal, histProcessed;

    public ContrastApp() {
        setTitle("Analiză Contrast: JPG & PDF Export");
        setSize(1300, 950);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- Panel Control ---
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton loadBtn = new JButton("Încarcă Imagine");
        JButton equalizeBtn = new JButton("Egalizare Automată");
        JButton saveBtn = new JButton("Salvează (JPG/PDF)");

        typeCombo = new JComboBox<>(new String[]{"Compandare (Log)", "Expandare (Exp)"});
        paramSlider = new JSlider(1, 250, 100);
        paramSlider.setPreferredSize(new Dimension(200, 45));

        controlPanel.add(loadBtn);
        controlPanel.add(new JLabel("Metodă:"));
        controlPanel.add(typeCombo);
        controlPanel.add(paramSlider);
        controlPanel.add(equalizeBtn);
        controlPanel.add(saveBtn);
        add(controlPanel, BorderLayout.NORTH);

        imageLabel = new JLabel("Încărcați o imagine", SwingConstants.CENTER);
        add(new JScrollPane(imageLabel), BorderLayout.CENTER);

        graphPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawFunctionGraph(g);
            }
        };
        graphPanel.setPreferredSize(new Dimension(220, 220));
        graphPanel.setBackground(Color.WHITE);
        graphPanel.setBorder(BorderFactory.createTitledBorder("Curba de Transfer"));
        add(graphPanel, BorderLayout.EAST);

        JPanel southPanel = new JPanel(new GridLayout(1, 2));
        histOriginal = new HistogramPanel("Histogramă Originală", new Color(127, 140, 141));
        histProcessed = new HistogramPanel("Histogramă Procesată", new Color(41, 128, 185));
        southPanel.add(histOriginal);
        southPanel.add(histProcessed);
        add(southPanel, BorderLayout.SOUTH);

        loadBtn.addActionListener(e -> loadImage());
        saveBtn.addActionListener(e -> saveImage());
        paramSlider.addChangeListener(e -> processImage());
        typeCombo.addActionListener(e -> processImage());
        equalizeBtn.addActionListener(e -> applyEqualization());
    }

    // --- SALVARE REPARATĂ ---
    private void saveImage() {
        if (processedImage == null) return;

        JFileChooser fc = new JFileChooser();
        fc.setAcceptAllFileFilterUsed(false);
        FileNameExtensionFilter jpgFilter = new FileNameExtensionFilter("Imagine JPEG (.jpg)", "jpg");
        FileNameExtensionFilter pdfFilter = new FileNameExtensionFilter("Document PDF (.pdf)", "pdf");
        fc.addChoosableFileFilter(jpgFilter);
        fc.addChoosableFileFilter(pdfFilter);

        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            String ext = ((FileNameExtensionFilter)fc.getFileFilter()).getExtensions()[0];
            String path = file.getAbsolutePath();
            if (!path.toLowerCase().endsWith("." + ext)) file = new File(path + "." + ext);

            try {
                if (ext.equals("jpg")) {
                    BufferedImage jpgImg = new BufferedImage(processedImage.getWidth(), processedImage.getHeight(), BufferedImage.TYPE_INT_RGB);
                    Graphics2D g2d = jpgImg.createGraphics();
                    g2d.drawImage(processedImage, 0, 0, Color.WHITE, null);
                    g2d.dispose();
                    ImageIO.write(jpgImg, "jpg", file);
                    JOptionPane.showMessageDialog(this, "Salvat ca: " + file.getName());
                } else {
                    saveAsPDF();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Eroare: " + ex.getMessage());
            }
        }
    }

    private void saveAsPDF() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable((g, pf, page) -> {
            if (page > 0) return Printable.NO_SUCH_PAGE;
            Graphics2D g2d = (Graphics2D) g;
            g2d.translate(pf.getImageableX(), pf.getImageableY());
            double scale = Math.min(pf.getImageableWidth()/processedImage.getWidth(), pf.getImageableHeight()/processedImage.getHeight());
            g2d.drawImage(processedImage, 0, 0, (int)(processedImage.getWidth()*scale), (int)(processedImage.getHeight()*scale), null);
            return Printable.PAGE_EXISTS;
        });

        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(this, "Eroare la generarea PDF-ului.");
            }
        }
    }

    //LOGICA DE PROCESARE
    private int transformVal(int v, double a, boolean isLog) {
        double r = v / 255.0;
        double s = isLog ? Math.log(1 + a * r) / Math.log(1 + a) : (Math.exp(a * r) - 1) / (Math.exp(a) - 1);
        return (int) Math.min(255, Math.max(0, s * 255));
    }

    private void processImage() {
        if (originalImage == null) return;
        double a = paramSlider.getValue() / 10.0;
        boolean isLog = typeCombo.getSelectedIndex() == 0;
        processedImage = new BufferedImage(originalImage.getWidth(), originalImage.getHeight(), originalImage.getType());
        for (int y = 0; y < originalImage.getHeight(); y++) {
            for (int x = 0; x < originalImage.getWidth(); x++) {
                int rgb = originalImage.getRGB(x, y);
                int r = transformVal((rgb >> 16) & 0xff, a, isLog);
                int g = transformVal((rgb >> 8) & 0xff, a, isLog);
                int b = transformVal(rgb & 0xff, a, isLog);
                processedImage.setRGB(x, y, (0xff << 24) | (r << 16) | (g << 8) | b);
            }
        }
        updateUIComponents();
    }

    private void applyEqualization() {
        if (originalImage == null) return;
        int w = originalImage.getWidth(), h = originalImage.getHeight();
        int[] hist = new int[256];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) hist[getGrayscale(originalImage.getRGB(x, y))]++;
        int[] cdf = new int[256]; cdf[0] = hist[0];
        for (int i = 1; i < 256; i++) cdf[i] = cdf[i-1] + hist[i];
        processedImage = new BufferedImage(w, h, originalImage.getType());
        int total = w * h, minCdf = 0;
        for (int v : cdf) if (v > 0) { minCdf = v; break; }
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = originalImage.getRGB(x, y);
                int r = (int)(((float)(cdf[(rgb >> 16) & 0xff] - minCdf)/(total - minCdf)) * 255);
                int g = (int)(((float)(cdf[(rgb >> 8) & 0xff] - minCdf)/(total - minCdf)) * 255);
                int b = (int)(((float)(cdf[rgb & 0xff] - minCdf)/(total - minCdf)) * 255);
                processedImage.setRGB(x, y, (0xff << 24) | (r << 16) | (g << 8) | b);
            }
        }
        updateUIComponents();
    }

    class HistogramPanel extends JPanel {
        private int[] data = new int[256];
        private Color color;
        public HistogramPanel(String t, Color c) { this.color = c; setBorder(BorderFactory.createTitledBorder(t)); setPreferredSize(new Dimension(500, 200)); }
        public void update(BufferedImage img) {
            data = new int[256]; if (img == null) return;
            for (int y = 0; y < img.getHeight(); y++)
                for (int x = 0; x < img.getWidth(); x++) data[getGrayscale(img.getRGB(x, y))]++;
            repaint();
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int max = 0; for (int v : data) if (v > max) max = v;
            g.setColor(color);
            int startX = (getWidth() - 256) / 2;
            for (int i = 0; i < 256; i++) {
                if (max > 0) {
                    int h = (int) (((double) data[i] / max) * (getHeight() - 60));
                    g.fillRect(startX + i, getHeight() - h - 25, 1, h);
                }
            }
        }
    }

    private int getGrayscale(int rgb) { return (int)(0.299*((rgb>>16)&0xff) + 0.587*((rgb>>8)&0xff) + 0.114*(rgb&0xff)); }

    private void drawFunctionGraph(Graphics g) {
        Graphics2D g2 = (Graphics2D) g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int m = 30, sz = 160; g2.setColor(Color.RED);
        double a = paramSlider.getValue() / 10.0; boolean isLog = typeCombo.getSelectedIndex() == 0;
        for (int i = 0; i < sz; i++) {
            int y1 = transformVal(i * 255 / sz, a, isLog) * sz / 255;
            int y2 = transformVal((i + 1) * 255 / sz, a, isLog) * sz / 255;
            g2.drawLine(m + i, m + sz - y1, m + i + 1, m + sz - y2);
        }
    }

    private void updateUIComponents() {
        if (processedImage == null) return;
        imageLabel.setIcon(new ImageIcon(processedImage.getScaledInstance(-1, 480, Image.SCALE_SMOOTH)));
        imageLabel.setText(""); histOriginal.update(originalImage); histProcessed.update(processedImage); graphPanel.repaint();
    }

    private void loadImage() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try { originalImage = ImageIO.read(fc.getSelectedFile()); processImage(); } catch (Exception ex) {}
        }
    }

    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new ContrastApp().setVisible(true)); }
}