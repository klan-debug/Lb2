package ui;

import config.ApplicationConfig;
import domain.model.Exhibition;
import dto.BookingResult;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TicketSystemGUI {
    private final BookingController bookingController;
    private JFrame mainFrame;
    private JComboBox<Exhibition> exhibitionCombo;
    private JTextField visitorNameField;
    private JTextField visitorEmailField;
    private JTextField placeNumberField;
    private JTextField paymentAmountField;
    private JTextArea resultArea;

    public TicketSystemGUI(BookingController bookingController) {
        this.bookingController = bookingController;
        initializeGUI();
    }

    private void initializeGUI() {
        mainFrame = new JFrame("Museum Ticket Booking System");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(700, 500);
        mainFrame.setLayout(new BorderLayout(10, 10));

        createTitlePanel();
        createFormPanel();
        createButtonPanel();
        createResultPanel();

        loadExhibitions();

        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }

    private void createTitlePanel() {
        JPanel titlePanel = new JPanel();
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel titleLabel = new JLabel("Museum Ticket Booking System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titlePanel.add(titleLabel);
        mainFrame.add(titlePanel, BorderLayout.NORTH);
    }

    private void createFormPanel() {
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Exhibition:"));
        exhibitionCombo = new JComboBox<>();
        exhibitionCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                if (value instanceof Exhibition) {
                    Exhibition exhibition = (Exhibition) value;
                    value = exhibition.getName() + " (" + exhibition.getAvailablePlaces() + " available)";
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });
        formPanel.add(exhibitionCombo);

        formPanel.add(new JLabel("Visitor Name:"));
        visitorNameField = new JTextField();
        formPanel.add(visitorNameField);

        formPanel.add(new JLabel("Email (optional):"));
        visitorEmailField = new JTextField();
        formPanel.add(visitorEmailField);

        formPanel.add(new JLabel("Place Number:"));
        placeNumberField = new JTextField();
        formPanel.add(placeNumberField);

        formPanel.add(new JLabel("Payment Amount (UAH):"));
        paymentAmountField = new JTextField();
        formPanel.add(paymentAmountField);

        mainFrame.add(formPanel, BorderLayout.CENTER);
    }

    private void createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton bookButton = new JButton("Book Ticket");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh Exhibitions");
        JButton exitButton = new JButton("Exit");

        bookButton.addActionListener(e -> bookTicket());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> loadExhibitions());
        exitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(bookButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(exitButton);

        mainFrame.add(buttonPanel, BorderLayout.SOUTH);
    }

    private void createResultPanel() {
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Booking Result"));

        resultArea = new JTextArea(8, 40);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(resultArea);
        resultPanel.add(scrollPane, BorderLayout.CENTER);

        mainFrame.add(resultPanel, BorderLayout.EAST);
    }

    private void loadExhibitions() {
        List<Exhibition> exhibitions = bookingController.getAvailableExhibitions();
        exhibitionCombo.removeAllItems();
        for (Exhibition exhibition : exhibitions) {
            exhibitionCombo.addItem(exhibition);
        }
        if (!exhibitions.isEmpty()) {
            updateExhibitionInfo((Exhibition) exhibitionCombo.getSelectedItem());
        }
    }

    private void updateExhibitionInfo(Exhibition exhibition) {
        if (exhibition != null) {
            String info = String.format(
                    "Exhibition: %s\nType: %s\nPrice: %s\nAvailable: %d/%d\nDate: %s to %s",
                    exhibition.getName(),
                    exhibition.getType(),
                    exhibition.calculatePrice(),
                    exhibition.getAvailablePlaces(),
                    exhibition.getCapacity(),
                    exhibition.getSchedule().getStart().toLocalDate(),
                    exhibition.getSchedule().getEnd().toLocalDate()
            );
            resultArea.setText(info);
        }
    }

    private void bookTicket() {
        try {
            Exhibition selectedExhibition = (Exhibition) exhibitionCombo.getSelectedItem();
            if (selectedExhibition == null) {
                showError("Please select an exhibition");
                return;
            }

            String visitorName = visitorNameField.getText().trim();
            if (visitorName.isEmpty()) {
                showError("Please enter visitor name");
                return;
            }

            String email = visitorEmailField.getText().trim();
            int placeNumber = Integer.parseInt(placeNumberField.getText().trim());
            double paymentAmount = Double.parseDouble(paymentAmountField.getText().trim());

            if (placeNumber < 1 || placeNumber > selectedExhibition.getCapacity()) {
                showError("Place number must be between 1 and " + selectedExhibition.getCapacity());
                return;
            }

            if (paymentAmount <= 0) {
                showError("Payment amount must be positive");
                return;
            }

            BookingResult result = bookingController.bookTicket(
                    selectedExhibition.getId(), visitorName, email,
                    placeNumber, paymentAmount, "UAH"
            );

            if (result.isSuccess()) {
                showSuccess(result);
                loadExhibitions();
            } else {
                showError(result.getMessage());
            }

        } catch (NumberFormatException e) {
            showError("Please enter valid numbers for place and payment");
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    private void showSuccess(BookingResult result) {
        String successMessage = String.format(
                "BOOKING CONFIRMED!\n\n" +
                        "Booking ID: %d\n" +
                        "Visitor: %s\n" +
                        "Exhibition: %s\n" +
                        "Place: %d\n" +
                        "Total Price: %s\n" +
                        "Paid: %s\n" +
                        "Change: %s\n" +
                        "Status: %s\n\n" +
                        "Thank you for your booking!",
                result.getBooking().getId(),
                result.getBooking().getVisitorName(),
                result.getBooking().getExhibition().getName(),
                result.getBooking().getPlaceNumber(),
                result.getBooking().getExhibition().calculatePrice(),
                result.getBooking().getPaidAmount(),
                result.getChange(),
                result.getBooking().getStatus()
        );
        resultArea.setText(successMessage);
        JOptionPane.showMessageDialog(mainFrame, "Booking confirmed successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        resultArea.setText("ERROR: " + message);
        JOptionPane.showMessageDialog(mainFrame, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void clearForm() {
        visitorNameField.setText("");
        visitorEmailField.setText("");
        placeNumberField.setText("");
        paymentAmountField.setText("");
        resultArea.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Cross-platform Look and Feel
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            BookingController controller = ApplicationConfig.getInstance().getBookingController();
            new TicketSystemGUI(controller);
        });
    }
}