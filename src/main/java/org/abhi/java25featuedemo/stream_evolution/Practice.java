package org.abhi.java25featuedemo.stream_evolution;

import java.util.List;
import java.util.stream.Gatherers;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Practice {
    static void main() {
        java8();
        java9_TakeWhile();
        java9_DropWhile();
        java11_varInLambda();
        java16_toList();
        java21_enhanced_mapMulti();
        java22_gatherers();
        java23_stream_transform();
        java24_flatMapToPrimitive();
    }


    //Here’s a basic pipeline that filters, transforms, and consumes elements:
    public static void java8() {
        List<String> list = List.of("a", "b", "c");
        list.stream()
                .filter(x -> x != "b")
                .map(String::toUpperCase)
                .forEach(System.out::println);
    }

    //Java 9: Stream Slicing , Java 9 introduced two important additions to the Stream API – takeWhile() and dropWhile()

    public static void java9_TakeWhile() {
        //With takeWhile(), we can take elements from a stream as long as a condition holds true,
        IO.println("------ Java ( : TakeWhile :) -------");

        Stream<Integer> stream = Stream
                .iterate(0, i -> i + 1)
                .takeWhile(x -> x < 10);

        stream.forEach(System.out::println);
    }

    public static void java9_DropWhile() {
        //dropWhile() does the reverse – it skips elements from the stream as long as a condition holds true.
        IO.println("------ Java ( : dropWhile :) -------");
        Stream.of(1, 2, 3, 4, 1, 2)
                .dropWhile(x -> x < 3)
                .forEach(System.out::println);
    }


    //java 11 : ability to use var in lambda parameters, which can improve code readability and support annotations in lambda expressions
    public static void java11_varInLambda() {

        IO.println("------ Java ( : varInLambda :) -------");
        List<String> list = List.of("a", "b", "c");
        list.stream()
                .map((var s) -> s.toUpperCase())
                .forEach(System.out::println);

    }

    //Java 16 introduced a small but widely appreciated quality‑of‑life improvement: the addition of the.toList() method
    //directly on the Stream interface. This made it easier and more intuitive to collect stream elements into an immutable list
    //without the need for Collectors.toList().
    //Previously, converting a stream into a list required using collect(Collectors.toList()), which was a bit verbose. With this
    //new method, we can simply call .toList(), resulting in cleaner and more readable code.
    public static void java16_toList() {
        IO.println("------ Java ( : toList :) -------");
        List<String> list = List.of("a", "b", "c")
                .stream()
                .map((var s) -> s.toUpperCase())
                .toList();

        IO.println(list);
    }


    //Java 21 introduced a powerful new method, mapMulti(), offering a more controlled and efficient alternative to flatMap().
    // This method is particularly useful when mapping a single element to zero, one, or multiple outputs without the overhead
    // of creating intermediate streams.
    public static void java21_enhanced_mapMulti() {
        IO.println("------ Java ( : enhancedMapMulti :) -------");
        Stream.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)
                .mapMulti((n, c) -> {
                    c.accept(n);
                    c.accept(n * 10);
                }).forEach(System.out::println);
    }

    //Java 22: Gatherers (Preview)
    //java 22 introduced a preview feature called Stream Gatherers, which enables the use of the new gather() method to
    //collect elements from a Stream into more flexible and customizable data structures.
    //One of the key enhancements is the introduction of batch processing within Streams, allowing elements to be collected
    //into windows or chunks. For example, in the code below, a list of strings is divided into groups of three using Gatherers
    //.windowFixed(3), enabling more efficient and organized processing of data in batches.
    public static void java22_gatherers() {
        IO.println("------ Java ( : gatherers :) -------");
        List<List<String>> list = List.of("a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k")
                .stream().gather(Gatherers.windowFixed(3)).toList();

        IO.println(list);
    }

    //Java 23 : Stream Transform, Java 23 introduces several enhancements, including the new Stream.transform() method. This addition enables functional
    // transformation of stream elements in a more concise and readable manner, further improving the expressiveness of the Stream API.
    //In addition to the transform() method, Java 23 brings significant improvements to parallel stream processing.
    //The JVM can now distribute work more efficiently across multiple threads, reducing overhead during the processing of large data sets.
    //As a result, applications can handle larger collections with improved performance and scalability.
    public static void java23_stream_transform() {
        IO.println("------ Java ( : streamTransform :) -------");
        Stream.of("a", "b", "c")
                .map(String::toUpperCase) // TODO: I didn't find transform method as of now so need to check. mostly in place of map we should have used transform()
                .forEach(System.out::println);
    }


    //java 24 : Flatten to Primitive Streams
    //Java 24 is the introduction of Stream.flatMapToInt() and Stream.
    //flatMapToDouble() methods. These allow flattening streams of collections into primitive streams of int and double,
    //respectively. This enhancement is especially valuable when working with large datasets of primitive types, improving both
    //performance and code clarity.

    public static void java24_flatMapToPrimitive() {
        IO.println("------ Java ( : flatMapToPrimitive :) -------");
        List<List<Integer>> nested = List.of(List.of(1,2), List.of(3));
        IntStream flat = nested.stream().flatMapToInt(l -> l.stream().mapToInt(i -> i));
        flat.forEach(System.out::println);
    }
}
