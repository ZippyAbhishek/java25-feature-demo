package org.abhi.java25featuedemo.compact;


import javax.print.DocFlavor;
import java.util.stream.Collectors;

public class StringPractice {

    static void main(String[] args) {
        IO.println(revers("ABHISHEK"));
    }

    public static String revers(String name) {


        return name.chars()
                .mapToObj(x-> String.valueOf((char)x))
                .collect(Collectors.collectingAndThen(Collectors.joining(), s-> new StringBuilder(s).reverse().toString()));

    }
}
