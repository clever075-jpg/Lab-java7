package server_sequential;

import matrix.Matrix;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Серверная часть (Задание 2) — модель ПОСЛЕДОВАТЕЛЬНОЙ обработки запросов.
 * Сервер принимает соединения по одному в главном потоке: пока обрабатывается
 * один клиент, остальные ждут в очереди.
 *
 * Нововведения Java:
 * - Java 7: try-with-resources, multi-catch (IOException | ClassNotFoundException).
 * - Java 8: новый API даты и времени (java.time.LocalTime).
 */
public class SequentialServer {

    public static final int DEFAULT_PORT = 12345;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        System.out.printf("[%s] Последовательный сервер запущен на порту %d%n",
                LocalTime.now().format(TIME_FMT), port);

        // Java 7: try-with-resources для ServerSocket
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (!Thread.currentThread().isInterrupted()) {
                System.out.println("Ожидание подключения клиента...");
                // accept() блокирует поток до подключения очередного клиента
                Socket clientSocket = serverSocket.accept();
                System.out.printf("[%s] Клиент подключился: %s:%d%n",
                        LocalTime.now().format(TIME_FMT),
                        clientSocket.getInetAddress(), clientSocket.getPort());
                handleClient(clientSocket);
            }
        } catch (IOException e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
        }
    }

    /**
     * Обрабатывает одного клиента последовательно:
     * — читает сериализованный объект Matrix
     * — вычисляет сумму нечётных по значению элементов
     * — отправляет результат (double) обратно
     */
    public static void handleClient(Socket clientSocket) {
        // Java 7: try-with-resources + multi-catch
        try (Socket socket = clientSocket;
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream())) {

            oos.flush();
            try (ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {
                Matrix matrix = (Matrix) ois.readObject();
                System.out.printf("[%s] Получена матрица %dx%d:%n%s",
                        LocalTime.now().format(TIME_FMT),
                        matrix.getRows(), matrix.getCols(), matrix);

                double result = Matrix.sumOfOddElements(matrix);
                System.out.printf("[%s] Сумма нечётных элементов: %.4f%n%n",
                        LocalTime.now().format(TIME_FMT), result);

                oos.writeDouble(result);
                oos.flush();
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка при обработке клиента: " + e.getMessage());
        }
    }
}
