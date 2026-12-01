package server_parallel;

import matrix.Matrix;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Серверная часть (Задание 3) — модель ПАРАЛЛЕЛЬНОЙ обработки запросов.
 * Каждый клиент обслуживается в отдельном потоке из пула потоков (Thread Pool).
 *
 * Нововведения Java:
 * - Java 7: try-with-resources, multi-catch (IOException | ClassNotFoundException).
 * - Java 8: лямбда-выражение в pool.submit(() -> handleClient(clientSocket)),
 *           новый API даты и времени (java.time.LocalTime).
 */
public class ParallelServer {

    public static final int DEFAULT_PORT = 12345;
    private static final int THREAD_POOL_SIZE = 10;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        System.out.printf("[%s] Параллельный сервер запущен на порту %d (пул потоков: %d)%n",
                LocalTime.now().format(TIME_FMT), port, THREAD_POOL_SIZE);

        ExecutorService pool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

        // Java 7: try-with-resources для ServerSocket
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (!Thread.currentThread().isInterrupted()) {
                System.out.println("Ожидание подключения клиента...");
                Socket clientSocket = serverSocket.accept();
                System.out.printf("[%s] Клиент подключился: %s:%d%n",
                        LocalTime.now().format(TIME_FMT),
                        clientSocket.getInetAddress(), clientSocket.getPort());

                // Java 8: лямбда вместо анонимного Runnable
                pool.submit(() -> handleClient(clientSocket));
            }
        } catch (IOException e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }

    /**
     * Обрабатывает клиента в потоке из пула:
     * — читает объект Matrix
     * — вычисляет сумму нечётных по значению элементов
     * — отправляет результат (double) обратно
     */
    public static void handleClient(Socket clientSocket) {
        String threadName = Thread.currentThread().getName();
        String clientInfo = clientSocket.getInetAddress() + ":" + clientSocket.getPort();
        System.out.printf("[%s] [%s] Обработка клиента %s%n",
                LocalTime.now().format(TIME_FMT), threadName, clientInfo);

        // Java 7: try-with-resources + multi-catch
        try (Socket socket = clientSocket;
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream())) {

            oos.flush();
            try (ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {
                Matrix matrix = (Matrix) ois.readObject();
                System.out.printf("[%s] [%s] Матрица %dx%d получена:%n%s",
                        LocalTime.now().format(TIME_FMT), threadName,
                        matrix.getRows(), matrix.getCols(), matrix);

                double result = Matrix.sumOfOddElements(matrix);
                System.out.printf("[%s] [%s] Сумма нечётных элементов: %.4f%n%n",
                        LocalTime.now().format(TIME_FMT), threadName, result);

                oos.writeDouble(result);
                oos.flush();
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.printf("[%s] [%s] Ошибка при обработке клиента %s: %s%n",
                    LocalTime.now().format(TIME_FMT), threadName, clientInfo, e.getMessage());
        }
    }
}
