package matrix;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.DoubleStream;

/**
 * Класс Матрица — инкапсулирует вещественный двумерный массив.
 * Подготовлен к сериализации (implements Serializable).
 * Использует Java 7: try-with-resources (в клиенте),
 *             Java 8: Stream API (stream().filter().sum()).
 */
public class Matrix implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int rows;
    private final int cols;
    private final double[][] data;

    /**
     * Конструктор: создаёт матрицу rows × cols,
     * заполняет случайными вещественными значениями в диапазоне [-10; 10].
     */
    public Matrix(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Размеры матрицы должны быть положительными числами.");
        }
        this.rows = rows;
        this.cols = cols;
        this.data = new double[rows][cols];

        Random rnd = new Random();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                // Значения в диапазоне [-10, 10]
                data[i][j] = rnd.nextDouble() * 20.0 - 10.0;
            }
        }
    }

    // --- Геттеры размеров ---

    public int getRows() { return rows; }
    public int getCols() { return cols; }

    // --- Доступ к элементам ---

    public double getElement(int row, int col) {
        checkBounds(row, col);
        return data[row][col];
    }

    public void setElement(int row, int col, double value) {
        checkBounds(row, col);
        data[row][col] = value;
    }

    private void checkBounds(int row, int col) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            throw new IndexOutOfBoundsException(
                    String.format("Индекс [%d][%d] выходит за пределы матрицы %dx%d", row, col, rows, cols));
        }
    }

    /**
     * Статический метод: возвращает сумму нечётных (по значению) элементов матрицы.
     * «Нечётный по значению» — элемент, целая часть которого нечётна и не равна нулю.
     * Используется Java 8 Stream API.
     */
    public static double sumOfOddElements(Matrix m) {
        return Arrays.stream(m.data)             // Stream<double[]>
                .flatMapToDouble(Arrays::stream) // DoubleStream
                .filter(v -> {
                    long intPart = (long) Math.abs(v);
                    return intPart % 2 != 0 && intPart != 0;
                })
                .sum();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            sb.append("[ ");
            for (int j = 0; j < cols; j++) {
                sb.append(String.format("%8.3f", data[i][j]));
                if (j < cols - 1) sb.append(", ");
            }
            sb.append(" ]\n");
        }
        return sb.toString();
    }
}
