import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.*;

public class Main {

    // Метод для копирования одного файла
    public static void copyFile(File sourceFile, File destinationFile) throws IOException {
        Files.copy(sourceFile.toPath(), destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    // Последовательное копирование двух файлов
    public static void copySequentially(File file1, File copy1, File file2, File copy2) throws IOException {
        copyFile(file1, copy1);
        copyFile(file2, copy2);
    }

    // Параллельное копирование двух файлов
    public static void copyInParallel(File file1, File copy1, File file2, File copy2)
            throws InterruptedException, ExecutionException {

        // Создаю пул из двух потоков
        ExecutorService threadPool = Executors.newFixedThreadPool(2);

        // Первая задача: копировать первый файл
        Callable<Void> task1 = () -> {
            copyFile(file1, copy1);
            return null;
        };

        // Вторая задача: копировать второй файл
        Callable<Void> task2 = () -> {
            copyFile(file2, copy2);
            return null;
        };

        // Запускаю обе задачи параллельно
        Future<Void> result1 = threadPool.submit(task1);
        Future<Void> result2 = threadPool.submit(task2);

        // Жду завершения обеих задач
        result1.get();
        result2.get();

        // Закрываю пул потоков
        threadPool.shutdown();
    }

    public static void main(String[] args) {
        // Файлы для копирования
        File inputFile1 = new File("input1.txt");
        File outputFile1 = new File("output1.txt");
        File inputFile2 = new File("input2.txt");
        File outputFile2 = new File("output2.txt");

        try {
            System.out.println("Тестируем скорость копирования файлов...");

            // 1. Последовательное копирование
            System.out.println("\n1. Последовательное копирование:");
            long startTime = System.nanoTime();
            copySequentially(inputFile1, outputFile1, inputFile2, outputFile2);
            long endTime = System.nanoTime();
            long sequentialTime = (endTime - startTime) / 1_000_000;
            System.out.println("Время: " + sequentialTime + " мс");

            // 2. Параллельное копирование (использую другие имена файлов для наглядности)
            System.out.println("\n2. Параллельное копирование:");
            File parallelOutput1 = new File("output1_parallel.txt");
            File parallelOutput2 = new File("output2_parallel.txt");

            startTime = System.nanoTime();
            copyInParallel(inputFile1, parallelOutput1, inputFile2, parallelOutput2);
            endTime = System.nanoTime();
            long parallelTime = (endTime - startTime) / 1_000_000;
            System.out.println("Время: " + parallelTime + " мс");

            // Сравниваем результаты
            System.out.println("\n=== РЕЗУЛЬТАТЫ ===");
            System.out.println("Последовательное копирование: " + sequentialTime + " мс");
            System.out.println("Параллельное копирование:    " + parallelTime + " мс");

            if (sequentialTime > parallelTime) {
                System.out.println("✓ Параллельное копирование быстрее на " +
                        (sequentialTime - parallelTime) + " мс!");
            } else {
                System.out.println("⚠ Последовательное копирование быстрее!");
            }

        } catch (IOException e) {
            System.out.println("Ошибка при работе с файлами: " + e.getMessage());
            e.printStackTrace();
        } catch (InterruptedException e) {
            System.out.println("Параллельное копирование прервано!");
            e.printStackTrace();
        } catch (ExecutionException e) {
            System.out.println("Ошибка в параллельной задаче: " + e.getMessage());
            e.printStackTrace();
        }
    }
}