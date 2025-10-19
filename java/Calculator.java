package CalculatorApp;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Calculator extends JFrame implements ActionListener {
    private JTextField display;
    private JLabel historyLabel;
    private double firstOperand = 0, secondOperand = 0, result = 0;
    private String operator = "";
    private boolean startNew = true;

    public Calculator() {
        setTitle("Digital Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 600);
        setResizable(false);
        setLocationRelativeTo(null);

        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        // ===== Display Section =====
        historyLabel = new JLabel("");
        historyLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        historyLabel.setForeground(Color.LIGHT_GRAY);
        historyLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        display = new JTextField("0");
        display.setFont(new Font("Arial", Font.BOLD, 42));
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setEditable(false);
        display.setBackground(Color.BLACK);
        display.setForeground(Color.WHITE);
        display.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(10, 10, 0, 10);
        panel.add(historyLabel, gbc);

        gbc.gridy = 1; gbc.insets = new Insets(0, 10, 10, 10);
        panel.add(display, gbc);

        // ===== Buttons =====
        String[][] buttons = {
            {"C", "⌫", "%", "/"},
            {"7", "8", "9", "*"},
            {"4", "5", "6", "-"},
            {"1", "2", "3", "+"},
            {"+/-", "0", ".", "="}
        };

        for (int r = 0; r < buttons.length; r++) {
            for (int c = 0; c < buttons[r].length; c++) {
                String text = buttons[r][c];
                JButton btn = createButton(text);
                gbc.gridx = c;
                gbc.gridy = r + 2;
                gbc.gridwidth = 1;
                gbc.fill = GridBagConstraints.BOTH;
                gbc.insets = new Insets(5, 5, 5, 5);
                panel.add(btn, gbc);
            }
        }

        add(panel);
        setVisible(true);
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 24));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);

        Color darkGray = new Color(45, 45, 45);
        Color orange = new Color(255, 149, 0);
        Color lightGray = new Color(165, 165, 165);

        if (text.matches("[0-9\\.]")) {
            btn.setBackground(darkGray);
            btn.setForeground(Color.WHITE);
        } else if (text.equals("=")) {
            btn.setBackground(orange);
            btn.setForeground(Color.WHITE);
        } else if ("/*-+%".contains(text)) {
            btn.setBackground(orange.darker());
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(lightGray);
            btn.setForeground(Color.BLACK);
        }

        btn.addActionListener(this);
        return btn;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if (cmd.matches("[0-9]")) {
            if (startNew) {
                display.setText(cmd);
                startNew = false;
            } else {
                display.setText(display.getText().equals("0") ? cmd : display.getText() + cmd);
            }
        }
        else if (cmd.equals(".")) {
            if (startNew) {
                display.setText("0.");
                startNew = false;
            } else if (!display.getText().contains(".")) {
                display.setText(display.getText() + ".");
            }
        }
        else if (cmd.equals("C")) {
            display.setText("0");
            historyLabel.setText("");
            firstOperand = 0; secondOperand = 0; operator = "";
            startNew = true;
        }
        else if (cmd.equals("⌫")) {
            if (!startNew && display.getText().length() > 1) {
                display.setText(display.getText().substring(0, display.getText().length() - 1));
            } else {
                display.setText("0");
                startNew = true;
            }
        }
        else if (cmd.equals("+/-")) {
            if (!display.getText().equals("0")) {
                if (display.getText().startsWith("-"))
                    display.setText(display.getText().substring(1));
                else
                    display.setText("-" + display.getText());
            }
        }
        else if (cmd.equals("%")) {
            double val = Double.parseDouble(display.getText());
            display.setText(format(val / 100));
        }
        else if ("/*-+".contains(cmd)) {
            computePending();
            operator = cmd;
            firstOperand = Double.parseDouble(display.getText());
            historyLabel.setText(format(firstOperand) + " " + cmd);
            startNew = true;
        }
        else if (cmd.equals("=")) {
            if (!operator.isEmpty()) {
                secondOperand = Double.parseDouble(display.getText());
                result = calculate(firstOperand, secondOperand, operator);
                historyLabel.setText(format(firstOperand) + " " + operator + " " + format(secondOperand) + " =");
                display.setText(format(result));
                firstOperand = result; // allow chaining
                startNew = true;
            }
        }
    }

    private void computePending() {
        if (!operator.isEmpty() && !startNew) {
            secondOperand = Double.parseDouble(display.getText());
            result = calculate(firstOperand, secondOperand, operator);
            display.setText(format(result));
            firstOperand = result;
            startNew = true;
        }
    }

    private double calculate(double a, double b, String op) {
        return switch (op) {
            case "+" -> a + b;
            case "-" -> a - b;
            case "*" -> a * b;
            case "/" -> (b != 0) ? a / b : Double.NaN;
            case "%" -> a % b;
            default -> b;
        };
    }

    private String format(double val) {
        if (Double.isNaN(val) || Double.isInfinite(val)) return "Error";
        if (val == (long) val) return String.format("%d", (long) val);
        return String.format("%.8f", val).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Calculator::new);
    }
}
