import functions.*;
import java.io.*;
import functions.basic.*;

class lab_4 {
    static public void main(String[] args) {
        try {
            System.out.println("ЗАДАНИЕ 8: ПРОВЕРКА РАБОТЫ НАПИСАННЫХ КЛАССОВ\n");

            testTask8Part1();
            testTask8Part2();
            testTask8Part3();
            testTask8Part4();

            System.out.println("\n\nЗАДАНИЕ 9: СЕРИАЛИЗАЦИЯ\n");

            testTask9Serializable();
            testTask9Externalizable();

            System.out.println("\n=== ВСЕ ЗАДАНИЯ ВЫПОЛНЕНЫ ===");

        } catch (Exception e) {
            System.out.println("Ошибка при тестировании: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void testTask8Part1() throws Exception {
        System.out.println("1. СОЗДАНИЕ Sin И Cos, ВЫВОД ЗНАЧЕНИЙ НА [0, π] С ШАГОМ 0.1:");

        Sin sin = new Sin();
        Cos cos = new Cos();

        System.out.println("\n   Значения Sin и Cos:");
        System.out.println("   x\t\tSin(x)\t\tCos(x)");
        for (double x = 0; x <= Math.PI; x += 0.1) {
            System.out.printf("   %.1f\t\t%.6f\t%.6f%n", x, sin.getFunctionValue(x), cos.getFunctionValue(x));
        }

        System.out.println("\n2. СОЗДАНИЕ ТАБУЛИРОВАННЫХ АНАЛОГОВ С 10 ТОЧКАМИ:");

        TabulatedFunction tabulatedSin = TabulatedFunctions.tabulate(sin, 0, Math.PI, 10);
        TabulatedFunction tabulatedCos = TabulatedFunctions.tabulate(cos, 0, Math.PI, 10);

        System.out.println("\n   Точки табулированного синуса:");
        for (int i = 0; i < tabulatedSin.getPointsCount(); i++) {
            System.out.printf("   Точка %d: (%.6f, %.6f)%n", i, tabulatedSin.getPointX(i), tabulatedSin.getPointY(i));
        }

        System.out.println("\n   Точки табулированного косинуса:");
        for (int i = 0; i < tabulatedCos.getPointsCount(); i++) {
            System.out.printf("   Точка %d: (%.6f, %.6f)%n", i, tabulatedCos.getPointX(i), tabulatedCos.getPointY(i));
        }

        System.out.println("\n3. СРАВНЕНИЕ ИСХОДНЫХ И ТАБУЛИРОВАННЫХ ФУНКЦИЙ:");
        System.out.println("   x\t\tSin(x)\t\tTabSin(x)\tРазница\t\t\tCos(x)\t\tTabCos(x)\tРазница");
        for (double x = 0; x <= Math.PI; x += 0.1) {
            double sinExact = sin.getFunctionValue(x);
            double sinTab = tabulatedSin.getFunctionValue(x);
            double sinDiff = Math.abs(sinExact - sinTab);

            double cosExact = cos.getFunctionValue(x);
            double cosTab = tabulatedCos.getFunctionValue(x);
            double cosDiff = Math.abs(cosExact - cosTab);

            System.out.printf("   %.1f\t\t%.4f\t\t%.4f\t\t%.6f\t\t%.4f\t\t%.4f\t\t%.6f%n",
                    x, sinExact, sinTab, sinDiff, cosExact, cosTab, cosDiff);
        }
    }

    public static void testTask8Part2() throws Exception {
        System.out.println("\n4. СУММА КВАДРАТОВ ТАБУЛИРОВАННЫХ СИНУСА И КОСИНУСА:");

        int[] pointCounts = {5, 10, 20, 50};

        for (int pointsCount : pointCounts) {
            System.out.println("\n   Количество точек в табулированных аналогах: " + pointsCount);

            TabulatedFunction tabulatedSin = TabulatedFunctions.tabulate(new Sin(), 0, Math.PI, pointsCount);
            TabulatedFunction tabulatedCos = TabulatedFunctions.tabulate(new Cos(), 0, Math.PI, pointsCount);

            Function sumOfSquares = Functions.sum(
                    Functions.power(tabulatedSin, 2),
                    Functions.power(tabulatedCos, 2)
            );

            System.out.println("   x\t\tsin²(x)+cos²(x)");
            for (double x = 0; x <= Math.PI; x += 0.1) {
                double result = sumOfSquares.getFunctionValue(x);
                System.out.printf("   %.1f\t\t%.8f%n", x, result);
            }

            double totalDeviation = 0;
            int samples = 0;
            for (double x = 0; x <= Math.PI; x += 0.05) {
                double deviation = Math.abs(1.0 - sumOfSquares.getFunctionValue(x));
                totalDeviation += deviation;
                samples++;
            }
            System.out.printf("   Среднее отклонение от 1: %.10f%n", totalDeviation / samples);
        }
    }

    public static void testTask8Part3() throws Exception {
        System.out.println("\n5. ЭКСПОНЕНТА - ТЕКСТОВЫЙ ФОРМАТ:");

        TabulatedFunction tabulatedExp = TabulatedFunctions.tabulate(new Exp(), 0, 10, 11);

        System.out.println("\n   Исходная табулированная экспонента (11 точек):");
        for (int i = 0; i < tabulatedExp.getPointsCount(); i++) {
            System.out.printf("   Точка %d: (%.1f, %.6f)%n", i, tabulatedExp.getPointX(i), tabulatedExp.getPointY(i));
        }

        try (FileWriter writer = new FileWriter("exp_function.txt")) {
            TabulatedFunctions.writeTabulatedFunction(tabulatedExp, writer);
            System.out.println("\n   Функция записана в файл: exp_function.txt");
        }

        TabulatedFunction readExp;
        try (FileReader reader = new FileReader("exp_function.txt")) {
            readExp = TabulatedFunctions.readTabulatedFunction(reader);
            System.out.println("   Функция прочитана из файла: exp_function.txt");
        }

        System.out.println("\n   СРАВНЕНИЕ ИСХОДНОЙ И ПРОЧИТАННОЙ ЭКСПОНЕНТЫ:");
        System.out.println("   x\t\tИсходная\tПрочитанная\tСовпадают");
        for (double x = 0; x <= 10; x += 1.0) {
            double original = tabulatedExp.getFunctionValue(x);
            double read = readExp.getFunctionValue(x);
            boolean matches = Math.abs(original - read) < 1e-10;
            System.out.printf("   %.1f\t\t%.6f\t%.6f\t%s%n", x, original, read, matches ? "Да" : "НЕТ!");
        }

        System.out.println("\n   АНАЛИЗ ТЕКСТОВОГО ФАЙЛА:");
        File textFile = new File("exp_function.txt");
        System.out.println("   Размер файла: " + textFile.length() + " байт");
        System.out.println("   Содержимое файла:");
        try (BufferedReader br = new BufferedReader(new FileReader("exp_function.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println("   " + line);
            }
        }
    }

    public static void testTask8Part4() throws Exception {
        System.out.println("\n6. ЛОГАРИФМ - БИНАРНЫЙ ФОРМАТ:");

        TabulatedFunction tabulatedLog = TabulatedFunctions.tabulate(new Log(Math.E), 1, 10, 11);

        System.out.println("\n   Исходный табулированный логарифм (11 точек):");
        for (int i = 0; i < tabulatedLog.getPointsCount(); i++) {
            System.out.printf("   Точка %d: (%.1f, %.6f)%n", i, tabulatedLog.getPointX(i), tabulatedLog.getPointY(i));
        }

        try (FileOutputStream fos = new FileOutputStream("log_function.bin")) {
            TabulatedFunctions.outputTabulatedFunction(tabulatedLog, fos);
            System.out.println("\n   Функция записана в файл: log_function.bin");
        }

        TabulatedFunction readLog;
        try (FileInputStream fis = new FileInputStream("log_function.bin")) {
            readLog = TabulatedFunctions.inputTabulatedFunction(fis);
            System.out.println("   Функция прочитана из файла: log_function.bin");
        }

        System.out.println("\n   СРАВНЕНИЕ ИСХОДНОГО И ПРОЧИТАННОГО ЛОГАРИФМА:");
        System.out.println("   x\t\tИсходный\tПрочитанный\tСовпадают");
        for (double x = 1; x <= 10; x += 1.0) {
            double original = tabulatedLog.getFunctionValue(x);
            double read = readLog.getFunctionValue(x);
            boolean matches = Math.abs(original - read) < 1e-10;
            System.out.printf("   %.1f\t\t%.6f\t%.6f\t%s%n", x, original, read, matches ? "Да" : "НЕТ!");
        }

        System.out.println("\n   СРАВНЕНИЕ ФОРМАТОВ ХРАНЕНИЯ:");
        File textFile = new File("exp_function.txt");
        File binFile = new File("log_function.bin");

        System.out.println("   Текстовый файл (exp_function.txt): " + textFile.length() + " байт");
        System.out.println("   Бинарный файл (log_function.bin): " + binFile.length() + " байт");
    }

    public static void testTask9Serializable() throws Exception {
        System.out.println("\n7. СЕРИАЛИЗАЦИЯ ЧЕРЕЗ Serializable:");

        TabulatedFunction originalFunction = TabulatedFunctions.tabulate(
                Functions.composition(new Log(Math.E), new Exp()), 0, 10, 11
        );

        System.out.println("\n   Исходная функция ln(exp(x)) = x (11 точек):");
        for (int i = 0; i < originalFunction.getPointsCount(); i++) {
            System.out.printf("   Точка %d: (%.1f, %.6f)%n", i, originalFunction.getPointX(i), originalFunction.getPointY(i));
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream("function_serializable.ser"))) {
            oos.writeObject(originalFunction);
            System.out.println("\n   Функция сериализована в файл: function_serializable.ser");
        }

        TabulatedFunction deserializedFunction;
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream("function_serializable.ser"))) {
            deserializedFunction = (TabulatedFunction) ois.readObject();
            System.out.println("   Функция десериализована из файла: function_serializable.ser");
        }

        System.out.println("\n   СРАВНЕНИЕ ИСХОДНОЙ И ДЕСЕРИАЛИЗОВАННОЙ ФУНКЦИИ:");
        System.out.println("   x\t\tИсходная\tВосстановленная\tСовпадают");
        for (double x = 0; x <= 10; x += 1.0) {
            double original = originalFunction.getFunctionValue(x);
            double restored = deserializedFunction.getFunctionValue(x);
            boolean matches = Math.abs(original - restored) < 1e-10;
            System.out.printf("   %.1f\t\t%.6f\t%.6f\t%s%n", x, original, restored, matches ? "Да" : "НЕТ!");
        }

        File serFile = new File("function_serializable.ser");
        System.out.println("\n   Размер файла Serializable: " + serFile.length() + " байт");

        System.out.println("   Первые 32 байта файла (hex):");
        try (FileInputStream fis = new FileInputStream("function_serializable.ser")) {
            byte[] buffer = new byte[32];
            int bytesRead = fis.read(buffer);
            for (int i = 0; i < bytesRead; i++) {
                System.out.printf("%02X ", buffer[i]);
                if ((i + 1) % 16 == 0) System.out.println();
            }
            System.out.println();
        }
    }

    public static void testTask9Externalizable() throws Exception {
        System.out.println("\n8. СЕРИАЛИЗАЦИЯ ЧЕРЕЗ Externalizable:");

        TabulatedFunction originalFunction = TabulatedFunctions.tabulate(
                Functions.composition(new Log(Math.E), new Exp()), 0, 10, 11
        );

        System.out.println("\n   Исходная функция (LinkedList):");
        for (int i = 0; i < originalFunction.getPointsCount(); i++) {
            System.out.printf("   Точка %d: (%.1f, %.6f)%n", i, originalFunction.getPointX(i), originalFunction.getPointY(i));
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream("function_externalizable.ser"))) {
            oos.writeObject(originalFunction);
            System.out.println("\n   Функция сериализована в файл: function_externalizable.ser");
        }

        TabulatedFunction deserializedFunction;
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream("function_externalizable.ser"))) {
            deserializedFunction = (TabulatedFunction) ois.readObject();
            System.out.println("   Функция десериализована из файла: function_externalizable.ser");
        }

        System.out.println("\n   СРАВНЕНИЕ ИСХОДНОЙ И ДЕСЕРИАЛИЗОВАННОЙ ФУНКЦИИ:");
        System.out.println("   x\t\tИсходная\tВосстановленная\tСовпадают");
        for (double x = 0; x <= 10; x += 1.0) {
            double original = originalFunction.getFunctionValue(x);
            double restored = deserializedFunction.getFunctionValue(x);
            boolean matches = Math.abs(original - restored) < 1e-10;
            System.out.printf("   %.1f\t\t%.6f\t%.6f\t%s%n", x, original, restored, matches ? "Да" : "НЕТ!");
        }

        System.out.println("\n9. СРАВНЕНИЕ МЕТОДОВ СЕРИАЛИЗАЦИИ:");
        File serFile = new File("function_serializable.ser");
        File extFile = new File("function_externalizable.ser");
        File binFile = new File("log_function.bin");

        System.out.println("   Размеры файлов:");
        System.out.println("   - Бинарный формат: " + binFile.length() + " байт");
        System.out.println("   - Serializable: " + serFile.length() + " байт");
        System.out.println("   - Externalizable: " + extFile.length() + " байт");
    }
}