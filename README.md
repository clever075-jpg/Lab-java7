# Лабораторная работа №7 — Клиент-серверное приложение на Java

## Структура проекта

```
lab7/
├── src/
│   ├── matrix/
│   │   └── Matrix.java             # Класс матрицы (Serializable)
│   ├── client/
│   │   └── MatrixClient.java       # Клиент с GUI на Swing
│   ├── server_sequential/
│   │   └── SequentialServer.java   # Задание 2: последовательный сервер
│   └── server_parallel/
│       └── ParallelServer.java     # Задание 3: параллельный сервер
├── out/classes/                    # Скомпилированные .class файлы
├── build.bat                       # Скрипт сборки
├── run_server_sequential.bat       # Запуск последовательного сервера
├── run_server_parallel.bat         # Запуск параллельного сервера
└── run_client.bat                  # Запуск клиента
```

## Как запустить

### 1. Сборка
```
build.bat
```

### 2. Запуск (нужно 2 окна терминала)
**Окно 1 — сервер** (выберите один):
```
run_server_sequential.bat    ← последовательный (Задание 2)
run_server_parallel.bat      ← параллельный    (Задание 3)
```
**Окно 2 — клиент:**
```
run_client.bat
```

## Выполненные требования

| Требование | Реализация |
|---|---|
| Класс Матрица с `double[][]` | `Matrix.java` |
| Конструктор с размерами | `Matrix(int rows, int cols)` |
| Случайное заполнение | `Random` в конструкторе |
| Получение размеров | `getRows()`, `getCols()` |
| Получение/изменение элементов | `getElement()`, `setElement()` |
| Статический метод суммы нечётных | `Matrix.sumOfOddElements(Matrix)` |
| Сериализация | `implements Serializable` |
| Соединение через сокеты | `Socket` / `ServerSocket` |
| Передача объекта | `ObjectOutputStream` / `ObjectInputStream` |
| GUI с вводом размеров | Swing (`JFrame`, `JTextField`, `JButton`) |
| Валидация ввода | Проверка на буквы, дробные, отрицательные |
| Java 7: try-with-resources | Во всех сокетных блоках |
| Java 8: лямбда / Stream API | `addActionListener(e -> ...)`, `Arrays.stream(...).filter(...).sum()` |
| Последовательная обработка | `SequentialServer.java` (Задание 2) |
| Параллельная обработка | `ParallelServer.java` + `ExecutorService` (Задание 3) |

## Технические детали

- **Порт:** `12345`
- **Хост сервера:** `localhost` (настраивается в `MatrixClient.java`)
- **Пул потоков:** 10 потоков (параллельный сервер)
- **Диапазон значений матрицы:** `[-10.0; 10.0]`
- **Нечётный элемент:** элемент, у которого `|целая_часть| % 2 != 0` и `|целая_часть| != 0`
