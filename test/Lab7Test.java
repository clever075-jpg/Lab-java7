package test;

import client.MatrixClient;
import matrix.Matrix;

import javax.swing.SwingUtilities;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Комплексный набор проверок для лабораторной работы №7:
 * 1. Класс Matrix (конструктор, геттеры/сеттеры, границы, sumOfOddElements, сериализация)
 * 2. Валидация ввода в MatrixClient (буквы, дробные, отрицательные, 0, переполнение)
 * 3. Реальный клиент-серверный обмен через сокеты с SequentialServer (отдельный процесс/модуль)
 * 4. Параллельные одновременные подключения к ParallelServer (отдельный процесс/модуль)
 * 5. Инициализация Swing GUI
 */
public class Lab7Test {

    private static final double EPS = 1e-9;

    public static void main(String[] args) throws Exception {
        System.out.println("=== Запуск полных проверок Lab 7 ===");
        testMatrixBasics();
        testMatrixSumOfOddElements();
        testMatrixSerialization();
        testInputValidation();
        testSequentialServerProcess();
        testParallelServerProcess();
        testSwingGuiInit();
        System.out.println("=== ВСЕ ПРОВЕРКИ ПРОЙДЕНЫ УСПЕШНО ===");
    }

    private static void testMatrixBasics() {
        Matrix m = new Matrix(3, 4);
        assertEquals(3, m.getRows(), "getRows()");
        assertEquals(4, m.getCols(), "getCols()");

        boolean hasNonZero = false;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 4; j++) {
                double v = m.getElement(i, j);
                assertTrue(Double.isFinite(v), "Element should be finite");
                assertTrue(v >= -10.0 && v <= 10.0, "Random element in [-10, 10]");
                if (v != 0.0) hasNonZero = true;
            }
        }
        assertTrue(hasNonZero, "Matrix should contain random non-zero elements");

        m.setElement(1, 2, 7.25);
        assertClose(7.25, m.getElement(1, 2), "setElement / getElement");

        assertThrows(IllegalArgumentException.class, () -> new Matrix(0, 3), "rows=0");
        assertThrows(IllegalArgumentException.class, () -> new Matrix(3, -2), "cols=-2");
        assertThrows(IndexOutOfBoundsException.class, () -> m.getElement(-1, 0), "row=-1");
        assertThrows(IndexOutOfBoundsException.class, () -> m.getElement(3, 0), "row=3");
        assertThrows(IndexOutOfBoundsException.class, () -> m.setElement(0, 4, 1.0), "col=4");
        System.out.println("[OK] Matrix: конструктор, размеры, элементы, границы");
    }

    private static void testMatrixSumOfOddElements() {
        Matrix m = new Matrix(2, 4);
        // Обнулим и зададим точные значения:
        // Нечётные по целой части: 3.7, -5.2, 1.9, -1.1
        // Чётные по целой части: 2.9, -4.5, 0.9, -0.8
        m.setElement(0, 0, 3.7);
        m.setElement(0, 1, 2.9);
        m.setElement(0, 2, -5.2);
        m.setElement(0, 3, 0.9);
        m.setElement(1, 0, -4.5);
        m.setElement(1, 1, 1.9);
        m.setElement(1, 2, -0.8);
        m.setElement(1, 3, -1.1);

        double expected = 3.7 + (-5.2) + 1.9 + (-1.1);
        assertClose(expected, Matrix.sumOfOddElements(m), "sumOfOddElements mixed values");

        // Проверка специальных нечисловых значений
        m.setElement(0, 0, Double.NaN);
        m.setElement(1, 1, Double.POSITIVE_INFINITY);
        double expectedSpecial = (-5.2) + (-1.1);
        assertClose(expectedSpecial, Matrix.sumOfOddElements(m), "sumOfOddElements ignores NaN/Infinity");

        assertThrows(NullPointerException.class, () -> Matrix.sumOfOddElements(null), "null matrix");
        System.out.println("[OK] Matrix.sumOfOddElements: точный расчёт, NaN/Inf, null");
    }

    private static void testMatrixSerialization() throws Exception {
        Matrix original = new Matrix(2, 3);
        original.setElement(0, 0, 5.5);
        original.setElement(1, 2, -3.25);

        byte[] serialized;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(original);
            oos.flush();
            serialized = baos.toByteArray();
        }

        Matrix restored;
        try (ByteArrayInputStream bais = new ByteArrayInputStream(serialized);
             ObjectInputStream ois = new ObjectInputStream(bais)) {
            restored = (Matrix) ois.readObject();
        }

        assertEquals(original.getRows(), restored.getRows(), "deserialized rows");
        assertEquals(original.getCols(), restored.getCols(), "deserialized cols");
        for (int i = 0; i < original.getRows(); i++) {
            for (int j = 0; j < original.getCols(); j++) {
                assertClose(original.getElement(i, j), restored.getElement(i, j), "deserialized element");
            }
        }
        assertClose(Matrix.sumOfOddElements(original), Matrix.sumOfOddElements(restored), "deserialized sum");
        System.out.println("[OK] Сериализация/десериализация Matrix");
    }

    private static void testInputValidation() {
        assertEquals(1, MatrixClient.parsePositiveInt("1", "Строки"), "valid 1");
        assertEquals(42, MatrixClient.parsePositiveInt(" 42 ", "Строки"), "valid trimmed 42");
        assertEquals(5, MatrixClient.parsePositiveInt("+5", "Столбцы"), "valid +5");
        assertEquals(500, MatrixClient.parsePositiveInt("500", "Строки"), "valid max 500");

        String[] invalidInputs = {
                "", "   ", null,
                "abc", "3d", "3f", "12a", "NaN", "Infinity", "-Infinity", "0x10",
                "3.5", "3,5", "3.0", "-2.5", ".5", "5.",
                "-1", "-100", "0", "-0",
                "9999999999999", "501"
        };
        for (String bad : invalidInputs) {
            assertThrows(IllegalArgumentException.class,
                    () -> MatrixClient.parsePositiveInt(bad, "Тест"),
                    "invalid input: " + bad);
        }
        System.out.println("[OK] Валидация ввода: корректные и все ошибочные случаи");
    }

    private static void testSequentialServerProcess() throws Exception {
        int port = 23451;
        Process server = startServerProcess("out/server_sequential", "server_sequential.SequentialServer", port);
        try {
            waitForPort("localhost", port);

            for (int k = 1; k <= 3; k++) {
                Matrix m = new Matrix(2 + k, 3);
                double expected = Matrix.sumOfOddElements(m);
                double actual = MatrixClient.sendToServer(m, "localhost", port);
                assertClose(expected, actual, "SequentialServer response #" + k);
            }
            System.out.println("[OK] SequentialServer (отдельный модуль): 3 последовательных запроса");
        } finally {
            stopServerProcess(server, "SequentialServer");
        }
    }

    private static void testParallelServerProcess() throws Exception {
        int port = 23452;
        Process server = startServerProcess("out/server_parallel", "server_parallel.ParallelServer", port);
        try {
            waitForPort("localhost", port);

            int clientsCount = 6;
            ExecutorService pool = Executors.newFixedThreadPool(clientsCount);
            List<Callable<Boolean>> tasks = new ArrayList<>();
            for (int i = 0; i < clientsCount; i++) {
                final int idx = i;
                tasks.add(() -> {
                    Matrix m = new Matrix(3, 3 + (idx % 3));
                    double expected = Matrix.sumOfOddElements(m);
                    double actual = MatrixClient.sendToServer(m, "localhost", port);
                    assertClose(expected, actual, "ParallelServer client #" + idx);
                    return true;
                });
            }

            List<Future<Boolean>> results = pool.invokeAll(tasks);
            for (Future<Boolean> f : results) {
                assertTrue(f.get(5, TimeUnit.SECONDS), "Concurrent client succeeded");
            }
            pool.shutdownNow();
            System.out.println("[OK] ParallelServer (отдельный модуль): 6 параллельных клиентов");
        } finally {
            stopServerProcess(server, "ParallelServer");
        }
    }

    private static void testSwingGuiInit() throws Exception {
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            System.out.println("[SKIP] Swing GUI: headless окружение");
            return;
        }
        SwingUtilities.invokeAndWait(() -> {
            MatrixClient frame = new MatrixClient();
            assertEquals("Лабораторная работа №7 — Клиент", frame.getTitle(), "Window title");
            frame.dispose();
        });
        System.out.println("[OK] Swing GUI: инициализация окна MatrixClient");
    }

    private static Process startServerProcess(String classpath, String mainClass, int port) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(
                "java",
                "-Dfile.encoding=UTF-8",
                "-Dstdout.encoding=UTF-8",
                "-Dstderr.encoding=UTF-8",
                "-cp", classpath,
                mainClass,
                String.valueOf(port)
        );
        pb.redirectErrorStream(true);
        return pb.start();
    }

    private static void waitForPort(String host, int port) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < deadline) {
            try (Socket ignored = new Socket(host, port)) {
                // Отметим, что соединение закрывается — сервер поймает EOF и продолжит accept()
                return;
            } catch (IOException e) {
                Thread.sleep(50);
            }
        }
        throw new AssertionError("Сервер не открыл порт " + port + " за 5 секунд");
    }

    private static void stopServerProcess(Process server, String name) throws Exception {
        server.destroyForcibly();
        server.waitFor(3, TimeUnit.SECONDS);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        int n;
        while ((n = server.getInputStream().read(buf)) != -1) {
            baos.write(buf, 0, n);
        }
        String output = new String(baos.toByteArray(), StandardCharsets.UTF_8);
        assertTrue(!output.isEmpty(), name + " должен писать логи в stdout");
        if ("ParallelServer".equals(name)) {
            assertTrue(output.contains("pool-"), "ParallelServer должен использовать пул потоков");
        }
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError("Assertion failed: " + msg);
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError(msg + ": expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertClose(double expected, double actual, String msg) {
        if (Double.isNaN(actual) || Math.abs(expected - actual) > EPS) {
            throw new AssertionError(msg + ": expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String msg) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) return;
            throw new AssertionError(msg + ": expected " + expectedType.getSimpleName()
                    + " but got " + t.getClass().getSimpleName(), t);
        }
        throw new AssertionError(msg + ": expected " + expectedType.getSimpleName() + " to be thrown");
    }
}
