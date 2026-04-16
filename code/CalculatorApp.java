import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class CalculatorApp extends JFrame implements ActionListener {
    private final JTextField display;
    private double currentValue = 0;
    private String currentOperator = "";
    private boolean startNewNumber = true;

    public CalculatorApp() {
        setTitle("Calculator App");
        setSize(320, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("SansSerif", Font.BOLD, 22));
        display.setBackground(Color.WHITE);
        display.setBorder(new EmptyBorder(12, 12, 12, 12));
        add(display, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(4, 4, 14, 14));
        buttonPanel.setBorder(new EmptyBorder(14, 14, 14, 14));
        buttonPanel.setBackground(new Color(245, 246, 248));

        String[] buttons = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "C", "0", "=", "+"
        };

        for (String label : buttons) {
            JButton button = new JButton(label);
            button.setFont(new Font("SansSerif", Font.BOLD, 18));
            button.setPreferredSize(new Dimension(58, 46));
            button.setMargin(new Insets(6, 6, 6, 6));
            button.setFocusPainted(false);
            button.setOpaque(true);
            button.setContentAreaFilled(true);
            button.setBorderPainted(false);
            button.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
            button.setBackground(buttonColor(label));
            button.setForeground(buttonTextColor(label));
            button.addActionListener(this);

            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setOpaque(false);
            wrapper.add(button);
            buttonPanel.add(wrapper);
        }

        add(buttonPanel, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CalculatorApp calculator = new CalculatorApp();
            calculator.setVisible(true);
        });
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        String command = event.getActionCommand();

        if (isDigit(command)) {
            if (startNewNumber) {
                display.setText(command);
                startNewNumber = false;
            } else {
                display.setText(display.getText() + command);
            }
            return;
        }

        if ("C".equals(command)) {
            currentValue = 0;
            currentOperator = "";
            startNewNumber = true;
            display.setText("0");
            return;
        }

        if ("=".equals(command)) {
            calculate(Double.parseDouble(display.getText()));
            currentOperator = "";
            startNewNumber = true;
            return;
        }

        if (isOperator(command)) {
            if (!currentOperator.isEmpty() && !startNewNumber) {
                calculate(Double.parseDouble(display.getText()));
            } else {
                currentValue = Double.parseDouble(display.getText());
            }

            currentOperator = command;
            startNewNumber = true;
        }
    }

    private boolean isDigit(String value) {
        return value.length() == 1 && Character.isDigit(value.charAt(0));
    }

    private boolean isOperator(String value) {
        return "+".equals(value) || "-".equals(value) || "*".equals(value) || "/".equals(value);
    }

    private Color buttonColor(String label) {
        if ("C".equals(label)) {
            return new Color(223, 96, 84);
        }
        if ("=".equals(label)) {
            return new Color(92, 170, 110);
        }
        if (isOperator(label)) {
            return new Color(88, 140, 214);
        }
        return new Color(222, 228, 236);
    }

    private Color buttonTextColor(String label) {
        if ("C".equals(label) || "=".equals(label) || isOperator(label)) {
            return Color.WHITE;
        }
        return new Color(35, 35, 35);
    }

    private void calculate(double nextValue) {
        if (currentOperator.isEmpty()) {
            currentValue = nextValue;
        } else if ("+".equals(currentOperator)) {
            currentValue += nextValue;
        } else if ("-".equals(currentOperator)) {
            currentValue -= nextValue;
        } else if ("*".equals(currentOperator)) {
            currentValue *= nextValue;
        } else if ("/".equals(currentOperator)) {
            if (nextValue == 0) {
                display.setText("Error");
                currentValue = 0;
                currentOperator = "";
                startNewNumber = true;
                return;
            }
            currentValue /= nextValue;
        }

        if (currentValue == (long) currentValue) {
            display.setText(String.valueOf((long) currentValue));
        } else {
            display.setText(String.valueOf(currentValue));
        }
    }
}
