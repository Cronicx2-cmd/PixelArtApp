import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class LivePixelArtApp extends JFrame {

    private JTextArea inputTextArea;
    private JPanel canvasPanel;
    private String currentData = "";

    public LivePixelArtApp() {
        setTitle("AI Pixel Art Live Viewer");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Główny podział okna: Lewo (Obraz) / Prawo (Tekst)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(450);
        splitPane.setResizeWeight(0.6);

        // LEWA STRONA: Panel do rysowania
        canvasPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawPixelArt(g, getWidth(), getHeight());
            }
        };
        canvasPanel.setBackground(Color.DARK_GRAY);

        // PRAWA STRONA: Panel na tekst z przyciskiem zapisu
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Wklej ciąg liczb od AI:"));
        
        inputTextArea = new JTextArea();
        inputTextArea.setLineWrap(true);
        inputTextArea.setFont(new Font("Monospaced", Font.BOLD, 16));
        
        inputTextArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateCanvas(); }
            public void removeUpdate(DocumentEvent e) { updateCanvas(); }
            public void changedUpdate(DocumentEvent e) { updateCanvas(); }
        });

        rightPanel.add(new JScrollPane(inputTextArea), BorderLayout.CENTER);

        // NOWOŚĆ: Przycisk zapisu do pliku PNG
        JButton saveButton = new JButton("Zapisz jako plik PNG");
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        saveButton.addActionListener(e -> saveToImage());
        rightPanel.add(saveButton, BorderLayout.SOUTH);


        rightPanel.add(new JScrollPane(inputTextArea), BorderLayout.CENTER);

        // Łączenie paneli
        splitPane.setLeftComponent(canvasPanel);
        splitPane.setRightComponent(rightPanel);
        add(splitPane);
    }

    private void updateCanvas() {
        // Usuwamy entery, spacje i zostawiamy tylko cyfry
        currentData = inputTextArea.getText().replaceAll("\\s+", "").toUpperCase().replaceAll("[^0-9A-F]", "");
        canvasPanel.repaint();
    }

    private void drawPixelArt(Graphics g, int width, int height) {
        if (currentData.isEmpty()) {
            g.setColor(Color.WHITE);
            g.drawString("Wklej liczby po prawej stronie...", 20, 30);
            return;
        }

        int length = currentData.length();
        
        // NOWOŚĆ: Stała szerokość 32, a wysokość dopasowuje się automatycznie
        int gridWidth = 32;
        int gridHeight = length / gridWidth;

        // Sprawdzamy, czy ciąg równo dzieli się na linie po 32 znaki
        if (length % gridWidth != 0 || length == 0) {
            g.setColor(Color.ORANGE);
            g.drawString("Błędna długość ciągu (musi być wielokrotnością 32, np. 1024 lub 2048)!", 20, 30);
            return;
        }

        // Automatyczne dopasowanie wielkości piksela z uwzględnieniem prostokąta
        int pixelSize = Math.min(width / gridWidth, height / gridHeight);
        if (pixelSize == 0) pixelSize = 1; // Zabezpieczenie przed dzieleniem przez 0

        int offsetX = (width - (gridWidth * pixelSize)) / 2;
        int offsetY = (height - (gridHeight * pixelSize)) / 2;

        for (int i = 0; i < length; i++) {
            int row = i / gridWidth;
            int col = i % gridWidth;
            int value = Character.getNumericValue(currentData.charAt(i));

            g.setColor(getColor(value));
            g.fillRect(offsetX + (col * pixelSize), offsetY + (row * pixelSize), pixelSize, pixelSize);
            
            // Delikatne siatkowanie pikseli
            g.setColor(new Color(255, 255, 255, 15)); // Zmniejszyłem widoczność siatki dla wyższej rozdzielczości
            g.drawRect(offsetX + (col * pixelSize), offsetY + (row * pixelSize), pixelSize, pixelSize);
        }
    }

    private Color getColor(int value) {
    switch (value) {
        case 0: return Color.BLACK;
        case 1: return Color.WHITE;
        case 2: return Color.RED;
        case 3: return Color.BLUE;
        case 4: return Color.YELLOW;
        case 5: return Color.GREEN;
        case 6: return Color.ORANGE;
        case 7: return Color.MAGENTA;
        case 8: return Color.CYAN;
        case 9: return Color.DARK_GRAY;
        case 10: return new Color(255, 175, 175); // Jasnoróżowy (A)
        case 11: return new Color(128, 0, 0);     // Bordowy (B)
        case 12: return new Color(210, 180, 140); // Jasnobrązowy (C)
        case 13: return new Color(101, 67, 33);   // Ciemnobrązowy (D)
        case 14: return new Color(128, 0, 128);   // Fioletowy (E)
        case 15: return new Color(0, 0, 128);     // Granatowy (F)
        default: return Color.GRAY;
        }
    }

    private void saveToImage() {
        if (currentData.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Brak obrazu do zapisania!", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Tworzymy czysty plik graficzny w pamięci o wymiarach naszego panelu do rysowania
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
            canvasPanel.getWidth(), canvasPanel.getHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB
        );
        
        // Rysujemy zawartość panelu bezpośrednio na grafikę w pamięci
        Graphics2D g2d = image.createGraphics();
        canvasPanel.paint(g2d);
        g2d.dispose();
        
        // Okienko wyboru miejsca zapisu pliku
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Wybierz gdzie zapisać swój Pixel Art");
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            // Automatycznie dodajemy rozszerzenie .png, jeśli zapomniałeś go wpisać
            if (!file.getName().toLowerCase().endsWith(".png")) {
                file = new java.io.File(file.getAbsolutePath() + ".png");
            }
            try {
                javax.imageio.ImageIO.write(image, "png", file);
                JOptionPane.showMessageDialog(this, "Obraz zapisany pomyślnie!", "Sukces", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Błąd podczas zapisu pliku: " + ex.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LivePixelArtApp().setVisible(true);
            }
        });
    }
}
