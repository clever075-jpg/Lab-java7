package client;

import matrix.Matrix;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.*;
import java.net.Socket;

/**
 * Клиентская часть приложения с GUI на Swing.
 *
 * Java 7: try-with-resources при работе с сокетом и потоками.
 * Java 8: лямбда-выражение в обработчике кнопки (ActionListener).
 */
public class MatrixClient extends JFrame {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 12345;

    // --- GUI компоненты ---
    private final JTextField rowsField = new JTextField("3", 5);
    private final JTextField colsField = new JTextField("3", 5);
    private final JTextArea matrixArea = new JTextArea(10, 40);
    private final JLabel resultLabel = new JLabel("Результат: —");
    private final JButton sendButton = new JButton("Сгенерировать и отправить на сервер");
    private final JLabel statusLabel = new JLabel("Готов к подключению");

    public MatrixClient() {
        super("Лабораторная работа №7 — Клиент");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Панель ввода размеров
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.setBorder(new TitledBorder("Параметры матрицы"));
        inputPanel.add(new JLabel("Строки:"));
        inputPanel.add(rowsField);
        inputPanel.add(new JLabel("Столбцы:"));
        inputPanel.add(colsField);
        inputPanel.add(sendButton);

        // Область отображения матрицы
        matrixArea.setEditable(false);
        matrixArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(matrixArea);
        scroll.setBorder(new TitledBorder("Матрица"));

        // Панель результата
        JPanel resultPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        resultPanel.setBorder(new TitledBorder("Ответ сервера"));
        resultLabel.setFont(resultLabel.getFont().deriveFont(Font.BOLD, 14f));
        resultPanel.add(resultLabel);

        // Статусная строка
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.add(new JLabel("Статус: "));
        statusPanel.add(statusLabel);

        add(inputPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(resultPanel, BorderLayout.EAST);
        add(statusPanel, BorderLayout.SOUTH);

        // Java 8: лямбда вместо анонимного ActionListener
        sendButton.addActionListener(e -> onSendButtonClicked());

        pack();
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(700, 450));
    }

    /** Обработка нажатия кнопки */
    private void onSendButtonClicked() {
        int rows, cols;

        // --- Валидация ввода ---
        try {
            rows = parsePositiveInt(rowsField.getText().trim(), "Строки");
            cols = parsePositiveInt(colsField.getText().trim(), "Столбцы");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Генерируем матрицу
        Matrix matrix = new Matrix(rows, cols);
        matrixArea.setText(matrix.toString());
        statusLabel.setText("Подключение к серверу...");
        sendButton.setEnabled(false);

        // Отправка в отдельном потоке, чтобы GUI не зависал
        new Thread(() -> {
            try {
                double result = sendToServer(matrix);
                SwingUtilities.invokeLater(() -> {
                    resultLabel.setText(String.format("Сумма нечётных: %.4f", result));
                    statusLabel.setText("Успешно получен ответ от сервера.");
                    sendButton.setEnabled(true);
                });
            } catch (IOException ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(MatrixClient.this,
                            "Ошибка соединения с сервером:\n" + ex.getMessage(),
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                    statusLabel.setText("Ошибка соединения.");
                    sendButton.setEnabled(true);
                });
            }
        }, "client-sender").start();
    }

    /**
     * Устанавливает соединение с сервером, сериализует матрицу,
     * получает результат (double).
     * Java 7: try-with-resources
     */
    private double sendToServer(Matrix matrix) throws IOException {
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream  ois = new ObjectInputStream(socket.getInputStream())) {

            oos.writeObject(matrix);
            oos.flush();
            return ois.readDouble();
        }
    }

    /**
     * Парсит строку как положительное целое число.
     * Выбрасывает IllegalArgumentException с понятным сообщением.
     */
    private static int parsePositiveInt(String text, String fieldName) {
        if (text.isEmpty()) {
            throw new IllegalArgumentException(fieldName + ": поле не должно быть пустым.");
        }
        double dVal;
        try {
            dVal = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    fieldName + ": введите целое число (вы ввели буквы или недопустимые символы).");
        }
        if (dVal != Math.floor(dVal)) {
            throw new IllegalArgumentException(fieldName + ": введите целое число (не дробное).");
        }
        int val = (int) dVal;
        if (val <= 0) {
            throw new IllegalArgumentException(fieldName + ": число должно быть положительным (> 0).");
        }
        return val;
    }

    public static void main(String[] args) {
        // Java 8: лямбда вместо Runnable
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new MatrixClient().setVisible(true);
        });
    }
}
