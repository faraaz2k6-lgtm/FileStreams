import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class RandProductMaker extends JFrame {
    private static final String FILE_NAME = "products.dat";

    private JTextField nameField;
    private JTextField descriptionField;
    private JTextField idField;
    private JTextField costField;
    private JTextField recordCountField;

    private JButton addButton;
    private JButton quitButton;

    public RandProductMaker() {
        setTitle("Random Product Maker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 300);
        setLocationRelativeTo(null);

        initComponents();
        layoutComponents();
        addListeners();

        updateRecordCount();
    }

    private void initComponents() {
        nameField = new JTextField(25);
        descriptionField = new JTextField(25);
        idField = new JTextField(25);
        costField = new JTextField(25);

        recordCountField = new JTextField(10);
        recordCountField.setEditable(false);

        addButton = new JButton("Add");
        quitButton = new JButton("Quit");
    }

    private void layoutComponents() {
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        formPanel.add(new JLabel("Product Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Description:"));
        formPanel.add(descriptionField);

        formPanel.add(new JLabel("Product ID:"));
        formPanel.add(idField);

        formPanel.add(new JLabel("Cost:"));
        formPanel.add(costField);

        formPanel.add(new JLabel("Next Record #:"));
        formPanel.add(recordCountField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(quitButton);

        setLayout(new BorderLayout());
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addListeners() {
        addButton.addActionListener(e -> addRecord());
        quitButton.addActionListener(e -> System.exit(0));
    }

    private void addRecord() {
        String name = nameField.getText().trim();
        String description = descriptionField.getText().trim();
        String id = idField.getText().trim();
        String costText = costField.getText().trim();

        if (name.isEmpty() || description.isEmpty() || id.isEmpty() || costText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields.",
                    "Missing Data",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (name.length() > Product.NAME_LENGTH) {
            JOptionPane.showMessageDialog(this,
                    "Name must be at most " + Product.NAME_LENGTH + " characters.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (description.length() > Product.DESCRIPTION_LENGTH) {
            JOptionPane.showMessageDialog(this,
                    "Description must be at most " + Product.DESCRIPTION_LENGTH + " characters.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (id.length() > Product.ID_LENGTH) {
            JOptionPane.showMessageDialog(this,
                    "ID must be at most " + Product.ID_LENGTH + " characters.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        double cost;
        try {
            cost = Double.parseDouble(costText);
            if (cost < 0) {
                JOptionPane.showMessageDialog(this,
                        "Cost cannot be negative.",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Cost must be a valid number.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Product product = new Product(name, description, id, cost);

        try (RandomAccessFile raf = new RandomAccessFile(FILE_NAME, "rw")) {
            raf.seek(raf.length());
            product.writeToFile(raf);

            JOptionPane.showMessageDialog(this,
                    "Product record added successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            clearFields();
            updateRecordCount();
            nameField.requestFocus();

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error writing to file:\n" + ex.getMessage(),
                    "File Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        nameField.setText("");
        descriptionField.setText("");
        idField.setText("");
        costField.setText("");
    }

    private void updateRecordCount() {
        File file = new File(FILE_NAME);
        long count = 1;

        if (file.exists() && file.length() > 0) {
            count = (file.length() / Product.RECORD_SIZE) + 1;
        }

        recordCountField.setText(String.valueOf(count));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RandProductMaker frame = new RandProductMaker();
            frame.setVisible(true);
        });
    }
}
