package org.abhi.java25featuedemo.alg_data_pattern_match;

sealed interface Shape {
    record Triangle (Point p1, Point p2, Point p3) implements Shape {}
    record Quadrilateral (Point p1, Point p2, Point p3, Point p4) implements Shape {}
    record Circle (Point p1, int radius) implements Shape {}
}
