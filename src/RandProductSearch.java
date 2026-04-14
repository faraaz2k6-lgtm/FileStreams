import javax.swing.*;
import java.awt.*;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class RandProductSearch extends JFrame {
    private static final String FILE_NAME = "products.dat";

    private JTextField searchField;
    private JTextArea resultsArea;
    private JButton searchButton;
    private JButton clearButton;
    private JButton quitButton;

    public RandProductSearch() {
        setTitle("Random Product Search");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(650, 420);
        setLocationRelativeTo(null);

        initComponents();
        layoutComponents();
        addListeners();
    }

    private void initComponents() {
        searchField = new JTextField(25);
        resultsArea = new JTextArea(15, 45);
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        searchButton = new JButton("Search");
        clearButton = new JButton("Clear");
        quitButton = new JButton("Quit");
    }

    private void layoutComponents() {
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Enter partial product name:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);

        JScrollPane scrollPane = new JScrollPane(resultsArea);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(clearButton);
        buttonPanel.add(quitButton);

        setLayout(new BorderLayout(10, 10));
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addListeners() {
        searchButton.addActionListener(e -> searchProducts());

        clearButton.addActionListener(e -> {
            searchField.setText("");
            resultsArea.setText("");
            searchField.requestFocus();
        });

        quitButton.addActionListener(e -> System.exit(0));
    }

    private void searchProducts() {
        String searchText = searchField.getText().trim().toLowerCase();

        if (searchText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter part of a product name to search.",
                    "Missing Search Text",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        File file = new File(FILE_NAME);
        if (!file.exists() || file.length() == 0) {
            JOptionPane.showMessageDialog(this,
                    "No product file found or file is empty.",
                    "File Not Found",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        StringBuilder matches = new StringBuilder();
        int matchCount = 0;

        try (RandomAccessFile raf = new RandomAccessFile(FILE_NAME, "r")) {
            while (true) {
                Product product = Product.readFromFile(raf);

                if (product.getName().toLowerCase().contains(searchText)) {
                    matchCount++;
                    matches.append("Match #").append(matchCount).append("\n");
                    matches.append(product).append("\n");
                    matches.append("----------------------------------------\n");
                }
            }
        } catch (EOFException eof) {
            if (matchCount == 0) {
                resultsArea.setText("No matching products found.");
            } else {
                resultsArea.setText(matches.toString());
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error reading file:\n" + ex.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RandProductSearch frame = new RandProductSearch();
            frame.setVisible(true);
        });
    }
}
