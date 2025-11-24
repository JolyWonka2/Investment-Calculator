package com.example.InvestmentCalculator;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SwingApp {

    private JTextField principalField = new JTextField(10);
    private JTextField rateField = new JTextField(10);
    private JTextField periodsField = new JTextField(10);
    private JTextField yearsField = new JTextField(10);
    private JButton calculateButton = new JButton("Розрахувати");
    private JButton saveButton = new JButton("Зберегти Результати");
    private JTextArea statusArea = new JTextArea(5, 30);


    private JTable resultsTable;
    private HistoryTableModel tableModel;


    private InvestmentCalculator calculator = new InvestmentCalculator();

    public SwingApp() {

        JFrame frame = new JFrame("Investment Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));


        tableModel = new HistoryTableModel();
        resultsTable = new JTable(tableModel);
        resultsTable.setFillsViewportHeight(true);
        resultsTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);


        JTableHeader header = resultsTable.getTableHeader();
        header.setFont(header.getFont().deriveFont(Font.BOLD));



        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        inputPanel.add(new JLabel("Початкова сума (P):"));
        inputPanel.add(principalField);
        inputPanel.add(new JLabel("Річна ставка (r, %):"));
        inputPanel.add(rateField);
        inputPanel.add(new JLabel("Нарахувань на рік (n):"));
        inputPanel.add(periodsField);
        inputPanel.add(new JLabel("Кількість років (t):"));
        inputPanel.add(yearsField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(calculateButton);
        buttonPanel.add(saveButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);

        frame.add(topPanel, BorderLayout.NORTH);


        statusArea.setEditable(false);
        statusArea.setForeground(Color.RED);
        JScrollPane statusScrollPane = new JScrollPane(statusArea);


        JSplitPane centerSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        centerSplit.setTopComponent(new JScrollPane(resultsTable));
        centerSplit.setBottomComponent(statusScrollPane);
        centerSplit.setResizeWeight(0.7);

        frame.add(centerSplit, BorderLayout.CENTER);


        calculateButton.addActionListener(e -> handleCalculate());
        saveButton.addActionListener(e -> handleSave());


        frame.pack();
        frame.setSize(600, 450);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }


    private void handleCalculate() {
        statusArea.setText("");

        String pStr = principalField.getText();
        String rStr = rateField.getText();
        String nStr = periodsField.getText();
        String tStr = yearsField.getText();

        try {

            if (!InputValidator.isPositiveDouble(pStr, true)) {
                throw new IllegalArgumentException("Початкова сума (P) має бути додатним числом.");
            }
            if (!InputValidator.isPositiveDouble(rStr, false)) {
                throw new IllegalArgumentException("Ставка (r) має бути додатним числом або нулем.");
            }
            if (!InputValidator.isPositiveInteger(nStr)) {
                throw new IllegalArgumentException("Періоди нарахування (n) мають бути цілим числом > 0.");
            }
            if (!InputValidator.isPositiveDouble(tStr, true)) {
                throw new IllegalArgumentException("Кількість років (t) має бути додатним числом.");
            }


            double principal = Double.parseDouble(pStr);
            double ratePercent = Double.parseDouble(rStr);
            double rateDecimal = ratePercent / 100.0;
            int periods = Integer.parseInt(nStr);
            double years = Double.parseDouble(tStr);

            double futureValue = calculator.calculateFutureValue(principal, rateDecimal, periods, years);


            statusArea.setForeground(new Color(0, 100, 0)); // Темно-зелений
            statusArea.setText(String.format(" Розрахунок успішний! Майбутня вартість (FV): %.2f", futureValue));


            tableModel.addResult(principal, ratePercent, periods, years, futureValue);

        } catch (IllegalArgumentException ex) {
            statusArea.setForeground(Color.RED);
            statusArea.setText(" ПОМИЛКА ВАЛІДАЦІЇ:\n" + ex.getMessage());
        } catch (Exception ex) {
            statusArea.setForeground(Color.RED);
            statusArea.setText(" Непередбачена помилка: " + ex.getMessage());
            ex.printStackTrace();
        }
    }


    private void handleSave() {
        if (tableModel.getRowCount() == 0) {
            statusArea.setForeground(Color.ORANGE);
            statusArea.setText(" Таблиця порожня. Немає даних для збереження.");
            return;
        }


        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Зберегти результати розрахунку");

        int userSelection = fileChooser.showSaveDialog(null);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();


            String filePath = fileToSave.getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".txt")) {
                fileToSave = new java.io.File(filePath + ".txt");
            }

            try (PrintWriter writer = new PrintWriter(new FileWriter(fileToSave))) {


                writer.println("Investment Calculator - Звіт про розрахунки");
                writer.println("Дата та час: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                writer.println("--------------------------------------------------");


                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    writer.printf("%-18s", tableModel.getColumnName(i));
                }
                writer.println();
                writer.println("--------------------------------------------------");


                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        writer.printf("%-18s", tableModel.getValueAt(i, j).toString());
                    }
                    writer.println();
                }

                writer.println("--------------------------------------------------");

                statusArea.setForeground(new Color(0, 100, 0));
                statusArea.setText(" Дані успішно збережено у файл:\n" + fileToSave.getName());

            } catch (IOException ex) {
                statusArea.setForeground(Color.RED);
                statusArea.setText(" Помилка при збереженні файлу:\n" + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(SwingApp::new);
    }
}


