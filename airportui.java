import javax.swing.*;
import java.awt.*;

public class airportui {

    public static void main(String[] args) {

        JFrame frame = new JFrame("Airport Baggage System");

        // Backend objects
        BeltSegment segment = new BeltSegment();

        BaggageRouter router =
                new BaggageRouter(segment, 10);

        DestinationLane laneA =
                new DestinationLane("A", 1);

        DestinationLane laneB =
                new DestinationLane("B", 2);

        router.addLane(laneA);
        router.addLane(laneB);

        Sensor sensor = new Sensor(router);

        // Colors
        Color blue = new Color(37, 99, 235);
        Color darkBlue = new Color(23, 78, 166);
        Color lightBlue = new Color(239, 246, 255);
        Color borderBlue = new Color(191, 219, 254);

        // Heading
        JLabel heading =
                new JLabel("Airport Baggage System");

        heading.setPreferredSize(new Dimension(400, 65));
        heading.setHorizontalAlignment(JLabel.CENTER);
        heading.setFont(
                new Font("Arial", Font.BOLD, 23)
        );
        heading.setOpaque(true);
        heading.setBackground(darkBlue);
        heading.setForeground(Color.WHITE);

        // Labels
        JLabel idLabel = new JLabel("Bag ID:");
        JLabel destLabel = new JLabel("Destination:");
        JLabel priorityLabel = new JLabel("Priority:");
        JLabel outputLabel = new JLabel("Output:");

        JLabel[] labels = {
            idLabel, destLabel, priorityLabel, outputLabel
        };

        for (JLabel label : labels) {
            label.setForeground(darkBlue);
            label.setFont(
                    new Font("Arial", Font.BOLD, 14)
            );
        }

        // Input components
        JTextField idField = new JTextField();

        String[] destinations = {"A", "B"};

        JComboBox<String> destBox =
                new JComboBox<>(destinations);

        JComboBox<Priority> priorityBox =
                new JComboBox<>(Priority.values());

        // Input colors
        idField.setBackground(lightBlue);
        idField.setForeground(darkBlue);
        idField.setBorder(
                BorderFactory.createLineBorder(borderBlue)
        );

        destBox.setBackground(lightBlue);
        destBox.setForeground(darkBlue);

        priorityBox.setBackground(lightBlue);
        priorityBox.setForeground(darkBlue);

        // Buttons
        JButton detect = new JButton("Detect");
        JButton dispatch = new JButton("Dispatch");
        JButton retry = new JButton("Retry");

        JButton[] buttons = {detect, dispatch, retry};

        for (JButton button : buttons) {

            button.setBackground(blue);
            button.setForeground(Color.WHITE);

            button.setFont(
                    new Font("Arial", Font.BOLD, 13)
            );

            button.setFocusPainted(false);
            button.setOpaque(true);
            button.setBorderPainted(false);

            button.setCursor(
                    new Cursor(Cursor.HAND_CURSOR)
            );
        }

        // Output area
        JTextArea output = new JTextArea();

        output.setEditable(false);
        output.setBackground(lightBlue);
        output.setForeground(darkBlue);

        output.setFont(
                new Font("Consolas", Font.PLAIN, 14)
        );

        output.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                borderBlue
                        ),
                        BorderFactory.createEmptyBorder(
                                8, 8, 8, 8
                        )
                )
        );

        JScrollPane scroll =
                new JScrollPane(output);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 12, 12));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 24, 10, 24)
        );
        formPanel.add(idLabel);
        formPanel.add(idField);
        formPanel.add(destLabel);
        formPanel.add(destBox);
        formPanel.add(priorityLabel);
        formPanel.add(priorityBox);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(0, 14, 10, 14)
        );
        buttonPanel.add(detect);
        buttonPanel.add(dispatch);
        buttonPanel.add(retry);

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBackground(Color.WHITE);
        inputPanel.add(formPanel, BorderLayout.CENTER);
        inputPanel.add(buttonPanel, BorderLayout.SOUTH);

        JPanel outputPanel = new JPanel(new BorderLayout(0, 8));
        outputPanel.setBackground(Color.WHITE);
        outputPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 24, 24, 24)
        );
        outputPanel.add(outputLabel, BorderLayout.NORTH);
        outputPanel.add(scroll, BorderLayout.CENTER);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.add(inputPanel, BorderLayout.NORTH);
        contentPanel.add(outputPanel, BorderLayout.CENTER);

        frame.setLayout(new BorderLayout());
        frame.add(heading, BorderLayout.NORTH);
        frame.add(contentPanel, BorderLayout.CENTER);

        // Detect button
        detect.addActionListener(e -> {

            String id = idField.getText().trim();

            String dest =
                    (String) destBox.getSelectedItem();

            Priority p =
                    (Priority) priorityBox.getSelectedItem();

            if (id.isEmpty()) {
                output.append("Enter Bag ID\n");
                return;
            }

            Bag bag = new Bag(id, dest, p);

            sensor.detect(bag);

            output.append("Detected: " + id + "\n");

            output.append(
                    "Lane A load: "
                    + laneA.currentLoad() + "\n"
            );

            output.append(
                    "Lane B load: "
                    + laneB.currentLoad() + "\n"
            );

            output.append(
                    "Buffered bags: "
                    + router.bufferedCount() + "\n\n"
            );

            idField.setText("");
        });

        // Dispatch button
        dispatch.addActionListener(e -> {

            String dest =
                    (String) destBox.getSelectedItem();

            Bag bag;

            if (dest.equals("A")) {
                bag = laneA.dispatch();
            } else {
                bag = laneB.dispatch();
            }

            if (bag == null) {
                output.append("Lane is empty\n\n");
            } else {
                output.append(
                        "Dispatched: " + bag.id + "\n\n"
                );
            }
        });

        // Retry button
        retry.addActionListener(e -> {

            router.retryBuffered();

            output.append("Retry completed\n");

            output.append(
                    "Buffered bags: "
                    + router.bufferedCount() + "\n\n"
            );
        });

        // Frame settings
        frame.setSize(1000, 700);
        frame.setMinimumSize(new Dimension(700, 500));

        frame.getContentPane().setBackground(
                Color.WHITE
        );

        frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        frame.setLocationRelativeTo(null);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setVisible(true);
    }
}