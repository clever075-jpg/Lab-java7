# Лабораторная работа №7 — Клиент-серверное приложение на Java

## Структура проекта

```
lab7/
├── src/
│   ├── matrix/
│   │   └── Matrix.java             # Класс матрицы (Serializable + Stream API)
│   ├── client/
│   │   └── MatrixClient.java       # Задание 1: клиент с GUI на Swing и валидацией
│   ├── server_sequential/
│   │   └── SequentialServer.java   # Задание 2: последовательный сервер (отдельный модуль)
│   └── server_parallel/
│       └── ParallelServer.java     # Задание 3: параллельный сервер (отдельный модуль)
├── test/
│   └── Lab7Test.java               # Комплексные проверки (матрица, сокеты, валидация, GUI)
├── out/
│   ├── client/                     # Скомпилированный модуль клиента
│   ├── server_sequential/          # Скомпилированный модуль последовательного сервера
│   ├── server_parallel/            # Скомпилированный модуль параллельного сервера
│   └── test/                       # Скомпилированные тесты
├── build.bat                       # Раздельная компиляция 3 модулей
├── run_server_sequential.bat       # Запуск последовательного сервера
├── run_server_parallel.bat         # Запуск параллельного сервера
├── run_client.bat                  # Запуск клиента (GUI)
└── run_tests.bat                   # Сборка и запуск всех проверок
```

## Пошаговый запуск

### Шаг 1. Сборка модулей
Запустите `build.bat` (или двойным кликом, или из терминала).
Скрипт скомпилирует три **независимых модуля**: `out\client`, `out\server_sequential`, `out\server_parallel`.

### Шаг 2. Запуск проверок (по желанию)
Запустите `run_tests.bat` — выполнятся модульные и интеграционные проверки (включая реальный обмен по сокетам с обоими серверами).

### Шаг 3. Запуск сервера (Окно 1)
Выберите один из серверов (порт по умолчанию `12345`):
- `run_server_sequential.bat` — **Задание 2** (последовательная обработка)
- `run_server_parallel.bat` — **Задание 3** (параллельная обработка через пул потоков)

### Шаг 4. Запуск клиента (Окно 2)
Запустите `run_client.bat` (для демонстрации параллельного сервера можно открыть сразу 2–3 окна клиента).

## Что показать на защите (нововведения Java и требования)

### Нововведения Java 7.0
1. **`try-with-resources`** (`AutoCloseable`) — автоматическое закрытие сокетов и объектных потоков (`Socket`, `ServerSocket`, `ObjectOutputStream`, `ObjectInputStream`) в `MatrixClient.java`, `SequentialServer.java`, `ParallelServer.java`.
2. **Multi-catch** (`catch (IOException | ClassNotFoundException e)`) — обработка нескольких типов исключений в одном блоке `catch` в `SequentialServer.java` и `ParallelServer.java`.
3. **`Objects.requireNonNull(...)`** (`java.util.Objects`) — проверка на `null` в `Matrix.sumOfOddElements`.

### Нововведения Java 8.0
1. **Лямбда-выражения (Lambda expressions)**:
   - Обработчик кнопки в Swing: `sendButton.addActionListener(e -> onSendButtonClicked());` (`MatrixClient.java`)
   - Запуск в потоке GUI и фоновом потоке: `SwingUtilities.invokeLater(() -> ...)`, `new Thread(() -> ...)` (`MatrixClient.java`)
   - Передача задачи в пул потоков: `pool.submit(() -> handleClient(clientSocket));` (`ParallelServer.java`)
2. **Stream API и ссылки на методы (Method References)**:
   - `Arrays.stream(m.data).flatMapToDouble(Arrays::stream).filter(v -> Double.isFinite(v) && ((long) v) % 2 != 0).sum()` (`Matrix.java`)
   - `Double.isFinite(v)` — проверка конечности `double` (Java 8).
3. **Date/Time API (`java.time.LocalTime`, `DateTimeFormatter`)** — метки времени в логах обоих серверов.

## Выполненные требования

| Требование | Реализация |
|---|---|
| Класс Матрица с `double[][]` | `Matrix.java` |
| Конструктор с размерами + случайные `double` | `Matrix(int rows, int cols)` (`[-10.0; 10.0]`) |
| Получение размеров | `getRows()`, `getCols()` |
| Получение/изменение элементов | `getElement(int, int)`, `setElement(int, int, double)` |
| Статический метод суммы нечётных | `Matrix.sumOfOddElements(Matrix)` |
| Сериализация | `implements Serializable`, `serialVersionUID = 1L` |
| Соединение через сокеты и передача объекта | `Socket` / `ServerSocket`, `ObjectOutputStream` / `ObjectInputStream` |
| GUI на Swing с выводом матрицы и суммы | `MatrixClient.java` (`JFrame`, `JTextField`, `JTextArea`, `JOptionPane`) |
| Валидация ввода (буквы, дробные, отрицательные, 0) | `MatrixClient.parsePositiveInt` |
| Отдельные модули компиляции для серверов | `out\server_sequential`, `out\server_parallel`, `out\client` |
