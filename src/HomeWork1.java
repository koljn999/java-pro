import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Collectors;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;
import static java.lang.reflect.Modifier.isStatic;
import static java.util.Comparator.comparing;
import static java.util.Objects.isNull;

public class HomeWork1 {

    @Retention(RUNTIME)
    @Target(METHOD)
    @interface Test {
        int priority() default 5;
    }

    @Retention(RUNTIME)
    @Target(METHOD)
    @interface BeforeSuite {
    }

    @Retention(RUNTIME)
    @Target(METHOD)
    @interface AfterSuite {
    }

    public static class InnerClass {

        @BeforeSuite
         static void init() {
            System.out.println("Init method");
        }

        @AfterSuite
        static void destroy() {
            System.out.println("@AfterSuite method");
        }

        @Test(priority = 2)
        void method1() {
            System.out.println("method1");
        }

        @Test(priority = 8)
        void method2() {
            System.out.println("method2");
        }

        @Test
        void method3() {
            System.out.println("method3");
        }
    }

    public static class TestRunner {

        public static void main(String[] args) throws InvocationTargetException, IllegalAccessException {
            runTests(InnerClass.class);
        }

        public static void runTests(Class<?> clazz) throws InvocationTargetException, IllegalAccessException {
            if (isNull(clazz)) {
                throw new IllegalArgumentException("Class mast not be null");
            }
            final var classMethods = clazz.getDeclaredMethods();
            final var beforeMethods = Arrays.stream(classMethods)
                    .filter(method -> method.isAnnotationPresent(BeforeSuite.class))
                    .collect(Collectors.toList());
            if (beforeMethods.size() != 1 || !isStatic(beforeMethods.get(0).getModifiers())) {
                throw new IllegalStateException("Class contains more than one @BeforeSuite method or method with @BeforeSuite is not static");
            }
            final var afterMethods = Arrays.stream(classMethods)
                    .filter(method -> method.isAnnotationPresent(AfterSuite.class))
                    .collect(Collectors.toList());
            if (afterMethods.size() != 1 || !isStatic(afterMethods.get(0).getModifiers())) {
                throw new IllegalStateException("Class contains more than one @BeforeSuite method or method with @BeforeSuite is not static");
            }
            Comparator<Method> priorityComparator = comparing(method -> method.getAnnotation(Test.class).priority());
            final var testMethodsOrderByPriorityDesc = Arrays.stream(classMethods)
                    .filter(method -> method.isAnnotationPresent(Test.class))
                    .sorted(priorityComparator.reversed())
                    .collect(Collectors.toList());
            beforeMethods.get(0).invoke(clazz);
            final var innerClass = new InnerClass();
            testMethodsOrderByPriorityDesc.forEach(method -> {
                try {
                    method.invoke(innerClass);
                } catch (IllegalAccessException | InvocationTargetException e) {
                    throw new RuntimeException(e);
                }
            });
            afterMethods.get(0).invoke(clazz);
        }
    }
}