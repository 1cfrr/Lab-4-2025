import functions.*;
import java.io.*;
import functions.basic.*;
import functions.meta.Composition;

class lab_4 {
    static public void main(String[] args) {
        try {
            System.out.println("=== ЗАДАНИЕ 8: ПРОВЕРКА РАБОТЫ НАПИСАННЫХ КЛАССОВ ===\n");

            System.out.println(">>> Часть 1: Sin и Cos, табулирование и сравнение");
            testTask8Part1();
            System.out.println("\n>>> Часть 2: Сумма квадратов sin и cos для разных точек");
            testTask8Part2();
            System.out.println("\n>>> Часть 3: Экспонента в текстовом формате, запись и чтение");
            TabulatedFunction textFunc = testTask8Part3(); // возвращаем прочитанную функцию

            System.out.println("\n>>> Часть 4: Логарифм в бинарном формате, запись и чтение");
            TabulatedFunction binaryFunc = testTask8Part4(); // возвращаем прочитанную функцию

            System.out.println("\n=== ЗАДАНИЕ 9: СЕРИАЛИЗАЦИЯ ===\n");

            System.out.println(">>> Serializable (ArrayTabulatedFunction)");
            ArrayTabulatedFunction tabSer = testTask9Serializable(); // возвращаем функцию после десериализации

            System.out.println(">>> Externalizable (LinkedListTabulatedFunction)");
            LinkedListTabulatedFunction tabExt = testTask9Externalizable(); // возвращаем функцию после десериализации

            System.out.println("\n=== СРАВНЕНИЕ ВСЕХ СПОСОБОВ ХРАНЕНИЯ ===");

            int points = Math.min(Math.min(textFunc.getPointsCount(), binaryFunc.getPointsCount()), Math.min(tabSer.getPointsCount(), tabExt.getPointsCount()));

            System.out.println("   x\t\t\tText\t\t\tBinary\t\t\tSerializable\t\t\tExternalizable");
            for (int i = 0; i < points; i++) {
                double vText = textFunc.getPointY(i);
                double vBin = binaryFunc.getPointY(i);
                double vSer = tabSer.getPointY(i);
                double vExt = tabExt.getPointY(i);

                System.out.printf("   %.1f\t\t%.6f\t\t\t%.6f\t\t%.6f\t\t\t\t%.6f%n", textFunc.getPointX(i), vText, vBin, vSer, vExt);
            }

            System.out.println("\n   Размер файлов:");
            File fText = new File("exp_function.txt");
            File fBin = new File("log_function.bin");
            File fSer = new File("ser.bin");
            File fExt = new File("ext.bin");
            System.out.println("      Text (exp_function.txt): " + fText.length() + " байт");
            System.out.println("      Binary (log_function.bin): " + fBin.length() + " байт");
            System.out.println("      Serializable (ser.bin): " + fSer.length() + " байт");
            System.out.println("      Externalizable (ext.bin): " + fExt.length() + " байт");

            System.out.println("\n=== ВСЕ ЗАДАНИЯ УСПЕШНО ВЫПОЛНЕНЫ ===");

        } catch (Exception e) {
            System.out.println("Ошибка при тестировании: " + e.getMessage());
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

    public static TabulatedFunction testTask8Part3() throws Exception {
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
        for (double x = 0; x <= 10; x += 1.0) {
            double original = tabulatedExp.getFunctionValue(x);
            double read = readExp.getFunctionValue(x);
            boolean matches = Math.abs(original - read) < 1e-10;
            System.out.printf("   %.1f: Исходная=%.6f, Прочитанная=%.6f, Совпадают=%s%n",
                    x, original, read, matches ? "Да" : "НЕТ!");
        }

        return readExp; // возвращаем для дальнейшего сравнения
    }

    public static TabulatedFunction testTask8Part4() throws Exception {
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
        for (double x = 1; x <= 10; x += 1.0) {
            double original = tabulatedLog.getFunctionValue(x);
            double read = readLog.getFunctionValue(x);
            boolean matches = Math.abs(original - read) < 1e-10;
            System.out.printf("   %.1f: Исходный=%.6f, Прочитанный=%.6f, Совпадают=%s%n",
                    x, original, read, matches ? "Да" : "НЕТ!");
        }

        return readLog; // возвращаем для дальнейшего сравнения
    }

    public static ArrayTabulatedFunction testTask9Serializable() throws Exception {
        System.out.println("\n7. СЕРИАЛИЗАЦИЯ ЧЕРЕЗ Serializable:");

        ArrayTabulatedFunction tab = (ArrayTabulatedFunction)
                TabulatedFunctions.tabulate(new Composition(new Log(Math.E), new Exp()), 0, 10, 11);

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("ser.bin"))) {
            out.writeObject(tab);
        }

        ArrayTabulatedFunction tab2;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("ser.bin"))) {
            tab2 = (ArrayTabulatedFunction) in.readObject();
        }

        System.out.println("   Serializable OK: первая точка: (" + tab2.getPointX(0)+ ", " + tab2.getPointY(0) + ")");

        return tab2; // возвращаем для сравнения
    }


    public static LinkedListTabulatedFunction testTask9Externalizable() throws Exception {
        System.out.println("\n8. СЕРИАЛИЗАЦИЯ ЧЕРЕЗ Externalizable:");

        LinkedListTabulatedFunction tab = new LinkedListTabulatedFunction ( 0, 10, 11);

        for (int i = 0; i < tab.getPointsCount(); i++){
            tab.setPointY(i,new Composition(new Log(Math.E), new Exp()).getFunctionValue(tab.getPointX(i)));
        }

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("ext.bin"))) {
            tab.writeExternal(out);
        }

        LinkedListTabulatedFunction tab2 = new LinkedListTabulatedFunction();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("ext.bin"))) {
            tab2.readExternal(in);
        }

        System.out.println("   Externalizable OK: первая точка: " + tab2.getPointX(0)+ ", " + tab2.getPointY(0) + ")");

        return tab2; // возвращаем для сравнения
    }
}