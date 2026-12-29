package org.abhi.java25featuedemo.alg_data_pattern_match;

public class TesFunction {

    static void main() {
        IO.println("Implementation successfully started");

        // Demonstrate pattern matching with instanceof (Java 16+)
        Object obj = new Point(3, 4);
        demonstrateInstanceofPattern(obj);


        // Demonstrate pattern matching with switch
        Shape trangle = new Shape.Triangle(new Point(3, 4), new Point(5, 6), new Point(7, 8));
        Shape quad = new Shape.Quadrilateral(new Point(3, 4), new Point(5, 6), new Point(7, 8), new Point(3, 4));
        Shape circle = new Shape.Circle(new Point(1, 2), 3);


        IO.println("number of side in given shape is "+demonstratePatternMatchingForSwitch(trangle));
        IO.println("number of side in given shape is "+demonstratePatternMatchingForSwitch(quad));
        IO.println("number of side in given shape is "+demonstratePatternMatchingForSwitch(circle));

        // Demonstrate pattern matching with switch V2 (scripting style)
        IO.println("-------scripting style demo-------");
        IO.println("number of side in given shape is "+demonstratePatternMatchingForSwitchV2(trangle));
        IO.println("number of side in given shape is "+demonstratePatternMatchingForSwitchV2(quad));
        IO.println("number of side in given shape is "+demonstratePatternMatchingForSwitchV2(circle));

        // Demonstrate algebraic data types - Product and Sum types
        demonstrateAlgebraicTypes();

    }

    /**
     * Demonstrates Java instanceof pattern matching with records (Product Types).
     * Product types: groups related fields together (like Point, Address records).
     * Java records provide built-in accessor methods: p.x() and p.y()
     */
    static void demonstrateInstanceofPattern(Object object) {
        if (object instanceof Point(int x, int y)) {
            // Record components accessed via built-in accessor methods: p.x() and p.y()
            double dist = Math.sqrt(x * x + y * y);
            IO.println("Point at (%d, %d) has distance from origin: %.2f".formatted(x, y, dist));
        } else {
            IO.println("Not a Point instance");
        }
    }

    /**
     * Demonstrates algebraic data types concept using Java 16+ pattern matching:
     * - Product Types: Point(x, y) groups coordinates together
     * - Sum Types: Shape is a sealed interface with Triangle, Quadrilateral, Circle variants
     * Java records + sealed interfaces = Algebraic Data Types (ADTs)
     * Components accessed via: p.x() , p.y() , radius() etc.
     */
    static void demonstrateAlgebraicTypes() {
        IO.println("\n--- Algebraic Data Types Demo ---");

        // Product type: Point groups x and y coordinates into a single type
        Point p = new Point(1, 2);
        IO.println("Product Type - Point: groups x and y coordinates");
        IO.println("  Point coordinates: (" + p.x() + ", " + p.y() + ")");

        // Sum type: Shape is a sealed interface with discrete variants
        // A Shape value can be ONE of: Triangle, Quadrilateral, or Circle (not all at once)
        Shape s1 = new Shape.Triangle(new Point(0, 0), new Point(1, 0), new Point(0, 1));
        Shape s2 = new Shape.Circle(new Point(0, 0), 5);

        IO.println("Sum Type - Shape: is one of Triangle, Quadrilateral, or Circle");
        IO.println("  Shape 1: Triangle variant");
        IO.println("  Shape 2: Circle variant");

        // Pattern matching extracts the correct variant - this is the ADT power
        if (s1 instanceof Shape.Triangle(Point a, Point b, Point c)) {
            IO.println("Extracted triangle: points A=(%d,%d), B=(%d,%d), C=(%d,%d)%n".formatted(a.x(), a.y(), b.x(), b.y(), c.x(), c.y()));
        }

        // Pattern match on Circle variant
        if (s2 instanceof Shape.Circle(Point center, int radius)) {
            double area = Math.PI * radius * radius;
            IO.println(" Extracted circle: center=(%d,%d), radius=%d, area=%.2f%n".formatted(center.x(), center.y(), radius, area));
        }

        IO.println("\n--- Key ADT Concepts Demonstrated ---");
        IO.println("• Product Type: Point groups related data (x, y) together");
        IO.println("• Sum Type: Shape discriminates between multiple variants");
        IO.println("• Pattern Matching: Extracts values based on the variant tag");
        IO.println("• Combined: Java records + sealed interfaces = Algebraic Data Types");
        IO.println("• Component access: p.x() , p.y() , Shape.variant().field()");
    }

    static int demonstratePatternMatchingForSwitch(Shape shape) {

        return switch (shape) {
            case Shape.Triangle(Point p1, Point p2, Point p3) -> 3;
            case Shape.Quadrilateral(Point p1, Point p2, Point p3, Point p4) -> 4;
            case Shape.Circle(Point p1, int radius) -> 0;
        };
    }

    static int demonstratePatternMatchingForSwitchV2(Shape shape) {

        return switch (shape) {
            case Shape.Triangle _  -> 3;
            case Shape.Quadrilateral _ -> 4;
            case Shape.Circle _ -> 0;
        };
    }

}