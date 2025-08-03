import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static java.util.Comparator.reverseOrder;
import static java.util.stream.Collectors.groupingBy;

public class HomeWork2 {
    private static final Random RANDOM = new Random();

    public static void main(String[] args) {
        System.out.println("Step 1");
        System.out.println(IntStream.range(0, 100)
                .map(i -> RANDOM.nextInt(100))
                .boxed()
                .sorted(reverseOrder())
                .skip(2)
                .limit(1)
                .findFirst()
                .orElse(0));
        System.out.println("Step 2");
        System.out.println(IntStream.range(0, 100)
                .map(i -> RANDOM.nextInt(100))
                .boxed()
                .distinct()
                .sorted(reverseOrder())
                .skip(2)
                .limit(1)
                .findFirst()
                .orElse(0));
        System.out.println("Step 3");
        List<String> positions = List.of("Инженер", "Мастер", "Начальник участка", "Руководитель", "Директор");
        List<Worker> workers = IntStream.range(0, 100)
                .mapToObj(i -> new Worker(generateRandomString(10), RANDOM.nextInt(100), positions.get(RANDOM.nextInt(0, 4))))
                .toList();
        System.out.println("3 самых старых инженера: " + workers.stream()
                .filter(worker -> "Инженер".equals(worker.position))
                .sorted(Comparator.comparing(Worker::age).reversed())
                .limit(3)
                .map(Worker::toString)
                .collect(Collectors.joining(",")));
        System.out.println("Step 4");
        System.out.println("Средний возраст инженера: " + workers.stream()
                .filter(worker -> "Инженер".equals(worker.position))
                .mapToInt(Worker::age)
                .summaryStatistics()
                .getAverage());
        System.out.println("Step 5");
        System.out.println("Самое длинное слово: " + IntStream.range(0, 100)
                .mapToObj(i -> generateRandomString(RANDOM.nextInt(1, 20)))
                .sorted(Comparator.comparing(String::length).reversed())
                .limit(1)
                .findFirst()
                .orElse("not"));
        System.out.println("Step 6");
        String string = IntStream.range(0, 20)
                .mapToObj(i -> generateRandomString(RANDOM.nextInt(1, 20)))
                .collect(Collectors.joining(" "));
        System.out.println("Исходная строка: " + string);
        Set<String> words = Arrays.stream(string.split(" ")).collect(Collectors.toSet());
        System.out.println("Мапа слово - количество раз слова в строке: " +
                words.stream()
                        .collect(groupingBy(Function.identity(), Collectors.counting())));

        System.out.println("Step 7");
        System.out.println("Слова в порядке возрастания длины: " + IntStream.range(0, 100)
                .mapToObj(i -> generateRandomString(RANDOM.nextInt(1, 20)))
                .sorted(Comparator.comparing(String::length))
                .collect(Collectors.joining(", ")));
        System.out.println("Step 8");
        Object[] array = IntStream.range(0, 20)
                .mapToObj(i -> IntStream.range(0, 20)
                        .mapToObj(j -> generateRandomString(RANDOM.nextInt(1, 20)))
                        .collect(Collectors.joining(" ")))
                .toArray();
        System.out.println("Исходный массив строк: " + Arrays.stream(array).map(Object::toString).collect(Collectors.joining("\n")));
        System.out.println("Самое длинное слово в массиве строк: " + Arrays.stream(array)
                .map(Object::toString)
                .flatMap(str -> Arrays.stream(str.split(" ")))
                .max(Comparator.comparing(String::length))
                .orElse("not"));
    }

    private static String generateRandomString(int length) {
        int leftLimit = 48; // numeral '0'
        int rightLimit = 122; // letter 'z'
        return RANDOM.ints(leftLimit, rightLimit + 1)
                .filter(i -> (i <= 57 || i >= 65) && (i <= 90 || i >= 97))
                .limit(length)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();
    }

    public record Worker(String name, int age, String position) {

        @Override
        public String toString() {
            return "Worker{" +
                    "name='" + name + '\'' +
                    ", age=" + age +
                    ", position='" + position + '\'' +
                    '}';
        }
    }
}

