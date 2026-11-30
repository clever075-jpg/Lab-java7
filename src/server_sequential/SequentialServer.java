package server_sequential;

import matrix.Matrix;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Серверная часть — модель ПОСЛЕДОВАТЕЛЬНОЙ обработки запросов.
 * Сервер принимает соединения по одному: пока обрабатывается один клиент,
 * остальные ждут в очереди.
 *
 * Java 7: try-with-resources.
 */
public class SequentialServer {

    private static final int PORT = 12345;

    public static void main(String[] args) {
        System.out.println("Последовательный сервер запущен на порту " + PORT);

        // Java 7: try-with-resources для ServerSocket
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                System.out.println("Ожидание подключения клиента...");
                // accept() блокирует поток до прихода клиента
                Socket clientSocket = serverSocket.accept();
                System.out.println("Клиент подключился: " + clientSocket.getInetAddress());
                handleClient(clientSocket);
            }
        } catch (IOException e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
        }
    }

    /**
     * Обрабатывает одного клиента:
     * — читает объект Matrix
     * — вычисляет сумму нечётных элементов
     * — отправляет результат (double) обратно
     */
    private static void handleClient(Socket clientSocket) {
        // Java 7: try-with-resources
        try (clientSocket;
             ObjectInputStream  ois = new ObjectInputStream(clientSocket.getInputStream());
             ObjectOutputStream oos = new ObjectOutputStream(clientSocket.getOutputStream())) {

            Matrix matrix = (Matrix) ois.readObject();
            System.out.println("Получена матрица " + matrix.getRows() + "x" + matrix.getCols() + ":");
            System.out.println(matrix);

            double result = Matrix.sumOfOddElements(matrix);
            System.out.printf("Сумма нечётных элементов: %.4f%n%n", result);

            oos.writeDouble(result);
            oos.flush();

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка при обработке клиента: " + e.getMessage());
        }
    }
}
