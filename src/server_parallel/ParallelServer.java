package server_parallel;

import matrix.Matrix;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Серверная часть — модель ПАРАЛЛЕЛЬНОЙ обработки запросов.
 * Каждый клиент обслуживается в отдельном потоке из пула потоков (Thread Pool).
 *
 * Java 7: try-with-resources.
 * Java 8: лямбда вместо Runnable при передаче задачи в executor.
 */
public class ParallelServer {

    private static final int PORT = 12345;
    // Пул из 10 рабочих потоков (можно изменить под нагрузку)
    private static final int THREAD_POOL_SIZE = 10;

    public static void main(String[] args) {
        System.out.println("Параллельный сервер запущен на порту " + PORT
                + " (пул потоков: " + THREAD_POOL_SIZE + ")");

        ExecutorService pool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

        // Java 7: try-with-resources для ServerSocket
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                System.out.println("Ожидание подключения клиента...");
                Socket clientSocket = serverSocket.accept();
                System.out.println("Клиент подключился: " + clientSocket.getInetAddress());

                // Java 8: лямбда вместо new Runnable() { ... }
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
     * — вычисляет сумму нечётных элементов
     * — отправляет результат (double) обратно
     */
    private static void handleClient(Socket clientSocket) {
        String clientInfo = clientSocket.getInetAddress() + ":" + clientSocket.getPort();
        System.out.println("[" + Thread.currentThread().getName() + "] Обработка клиента " + clientInfo);

        // Java 7: try-with-resources
        try (clientSocket;
             ObjectInputStream  ois = new ObjectInputStream(clientSocket.getInputStream());
             ObjectOutputStream oos = new ObjectOutputStream(clientSocket.getOutputStream())) {

            Matrix matrix = (Matrix) ois.readObject();
            System.out.printf("[%s] Матрица %dx%d получена.%n",
                    Thread.currentThread().getName(), matrix.getRows(), matrix.getCols());
            System.out.println(matrix);

            double result = Matrix.sumOfOddElements(matrix);
            System.out.printf("[%s] Сумма нечётных элементов: %.4f%n%n",
                    Thread.currentThread().getName(), result);

            oos.writeDouble(result);
            oos.flush();

        } catch (IOException | ClassNotFoundException e) {
            System.err.printf("[%s] Ошибка при обработке клиента %s: %s%n",
                    Thread.currentThread().getName(), clientInfo, e.getMessage());
        }
    }
}
