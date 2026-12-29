---
title: Algebraic Data Types (ADTs) in Java Guide
description: Comprehensive guide to ADTs using Java records, sealed interfaces, and pattern matching
---
# Algebraic Data Types (ADTs) in Java

This guide explains Algebraic Data Types in Java using records, sealed interfaces, and pattern matching, with examples from this project.

## Table of Contents

1. [What Are ADTs?](#what-are-adts)
2. [Product Types (Records)](#product-types-records)
3. [Sum Types (Sealed Interfaces)](#sum-types-sealed-interfaces)
4. [Pattern Matching](#pattern-matching)
5. [ADT vs Simple Methods](#adt-vs-simple-methods)
6. [Project Examples](#project-examples)
7. [When to Use Each Approach](#when-to-use-each-approach)

---

## What Are ADTs?

**Algebraic Data Types** are a core functional programming concept that combines:

- **Product Types**: Group related values together
- **Sum Types**: Select one of several variants
- **Pattern Matching**: Extract and deconstruct values based on their type

In Java, ADTs are formed by combining:
- **Records** = Product Types
- **Sealed Interfaces** = Sum Types (Java 17+)
- **Pattern Matching** = instanceof + switch expressions (Java 16+)

---

## Product Types (Records)

### Concept
Product types group multiple values together into a single type. The name "product" comes from the fact that a type with `n` fields has `product of n sets` of values.

### Java Records
```java
// A Point is a product of two integers: (x, y)
public record Point(int x, int y) {
}

// Access components via built-in accessors
Point p = new Point(3, 4);
int x = p.x();    // Accessor method
int y = p.y();    // Accessor method
```

### Examples from this project

| Type | Fields | Usage |
|------|--------|-------|
| `Point` | `x`, `y` | Coordinates in 2D space |
| `Address` | `houseNumber`, `street`, `city`, `country` | Full mailing address |

### Key Characteristics
- **Immutable**: Components are `public final`
- **Auto-generated**: `toString()`, `equals()`, `hashCode()`
- **Accessor methods**: `p.x()`, `p.y()` (not `p.x`)
- **Can be used in pattern matching**: `instanceof Point p`

### Product Type Example
```java
// Calculate rectangle area from two Points
public int rectangleArea(Point p1, Point p2) {
    int width = Math.abs(p2.x() - p1.x());
    int height = Math.abs(p2.y() - p1.y());
    return width * height;
}
```

---

## Sum Types (Sealed Interfaces)

### Concept
Sum types (also called "tagged unions" or "discriminated unions") represent a value that could be **one of several variants**. The name "sum" comes from the fact that a sum type with `n` variants has `sum of n sets` of values.

### Java Sealed Interfaces
```java
// Shape can be Triangle, Quadrilateral, or Circle - but NOT all at once
sealed interface Shape permits Triangle, Quadrilateral, Circle {}

// Variants (records inside the interface)
public record Triangle(Point p1, Point p2, Point p3) implements Shape {}
public record Quadrilateral(Point p1, Point p2, Point p3, Point p4) implements Shape {}
public record Circle(Point center, int radius) implements Shape {}
```

### Examples from this project

```java
sealed interface Shape {
    record Triangle(Point p1, Point p2, Point p3) implements Shape {}
    record Quadrilateral(Point p1, Point p2, Point p3, Point p4) implements Shape {}
    record Circle(Point center, int radius) implements Shape {}
}
```

### Key Characteristics
- **Exhaustive**: All known variants must be handled
- **Type-safe**: Can't accidentally create "invalid" states
- **Discriminated**: The "tag" (variant name) distinguishes between cases
- **Closed hierarchy**: `permits` clause restricts which classes/interfaces can implement

### Sum Type Example - Area Calculation
```java
// Calculate area for any Shape type
public int shapeArea(Shape shape) {
    return switch (shape) {
        case Shape.Triangle(Point p1, Point p2, Point p3) -> {
            // Heron's formula or base*height/2
            int a = distance(p1, p2);
            int b = distance(p2, p3);
            int c = distance(p3, p1);
            int s = (a + b + c) / 2;
            (int) Math.sqrt(s * (s - a) * (s - b) * (s - c));
        }
        case Shape.Quadrilateral(Point p1, Point p2, Point p3, Point p4) -> {
            // Approximate as two triangles
            int area1 = triangleArea(p1, p2, p3);
            int area2 = triangleArea(p1, p3, p4);
            area1 + area2;
        }
        case Shape.Circle(Point center, int radius) -> {
            (int) (Math.PI * radius * radius);
        }
    };
}
```

---

## Pattern Matching

### `instanceof` Pattern (Java 16+)
```java
// Old way (Java 15 and earlier):
if (obj instanceof Point) {
    Point p = (Point) obj;
    // use p.x, p.y
}

// New way (Java 16+):
if (object instanceof Point p) {
    // p is automatically declared and cast
    double dist = Math.sqrt(p.x() * p.x() + p.y() * p.y());
}
```

### Switch Patterns (Java 17+)
```java
// Switch expression with pattern matching
int sides = switch (shape) {
    case Shape.Triangle(p1, p2, p3) -> 3;
    case Shape.Quadrilateral(p1, p2, p3, p4) -> 4;
    case Shape.Circle(_, radius) -> 0; // _ = don't care
};
```

### Pattern Composition
```java
// Nested patterns
if (shape instanceof Shape.Triangle(Point p1, Point p2, Point p3) 
    && distance(p1, p2) == distance(p2, p3)) {
    // Isosceles triangle
}
```

---

## ADT vs Simple Methods

### Simple Method Approach

```java
// Limited to one specific formula
public int expression(int x, int y, int z) {
    return 2*x + 2*y + 2*z;
}

// Can't handle: 23ab + 34bc + 45ac
// Can't inspect or transform the expression
// Can't pretty-print or generate code
```

### ADT Approach

```java
// Handles arbitrary expressions
sealed interface Expression permits ConstExpr, VarExpr, AdditionalExpr, MultiplicationExpr {}

// Build: 4x + 3y + 2z + 1
var expr = constant(4).time(varExpr("x"))
        .plus(constant(3).time(varExpr("y")))
        .plus(constant(2).time(varExpr("z")))
        .plus(constant(1));

// Evaluate with different values
Map<String, Integer> values = Map.of("x", 10, "y", 15, "z", 20);
int result = expr.evaluate(values); // 126

// Also handles: 23ab + 34bc + 45ac
var expr2 = constant(23).time(varExpr("a")).time(varExpr("b"))
        .plus(constant(34).time(varExpr("b")).time(varExpr("c")))
        .plus(constant(45).time(varExpr("a")).time(varExpr("c")));
// result: 23·10·15 + 34·15·20 + 45·10·20 = 3450 + 10200 + 9000 = 22650
```

### Comparison Table

| Feature | Simple Method | ADT Approach |
|---|---|---|
| **Formula flexibility** | One fixed formula | Arbitrary expressions |
| **Structure inspection** | No - opaque | Yes - pattern match |
| **Expression transformation** | Impossible | Possible (simplify, differentiate) |
| **Pretty-printing** | Not applicable | Generate string representation |
| **Code generation** | Not applicable | Generate other languages |
| **Extensibility** | Modify method signature | Add new variant (closed hierarchy) |
| **Memoization** | Hard to implement | Natural with pattern matching |
| **Reusability** | Low - rewrite each time | High - build once, evaluate many ways |
| **Multiple representations** | One | Tree structure, string, code, etc. |

---

## Project Examples

### Example 1: `TesFunction.java` - Shape Analysis

```java
// Sum type: Shape is a sealed interface with variants
sealed interface Shape {
    record Triangle(Point p1, Point p2, Point p3) implements Shape {}
    record Quadrilateral(Point p1, Point p2, Point p3, Point p4) implements Shape {}
    record Circle(Point center, int radius) implements Shape {}
}

// Product type: Point records coordinates
public record Point(int x, int y) {}

// Pattern matching extracts variant data
static int demonstratePatternMatchingForSwitch(Shape shape) {
    return switch (shape) {
        case Shape.Triangle(Point p1, Point p2, Point p3) -> 3;
        case Shape.Quadrilateral(Point p1, Point p2, Point p3, Point p4) -> 4;
        case Shape.Circle(Point p1, int radius) -> 0;
    };
}
```

**Output:** Triangle → 3 sides, Quadrilateral → 4 sides, Circle → 0 (curved)

### Example 2: `Expression.java` - Algebraic Expressions

```java
// ADT for algebraic expressions
sealed interface Expression permits ConstExpr, VarExpr, AdditionalExpr, MultiplicationExpr {}

// Product: coefficient × variable
public record ConstExpr(int value) implements Expression {}
public record VarExpr(String name) implements Expression {}

// Sum: left + right
public record AdditionalExpr(Expression left, Expression right) implements Expression {}

// Product of expressions: left × right
public record MultiplicationExpr(Expression left, Expression right) implements Expression {}

// Build: 4x + 3y + 2z + 1
var expr1 = constant(4).time(varExpr("x"))
        .plus(constant(3).time(varExpr("y")))
        .plus(constant(2).time(varExpr("z")))
        .plus(constant(1));

// Evaluate: with x=10, y=15, z=20
int result = expr1.evaluate(Map.of("x", 10, "y", 15, "z", 20)); // 126

// Also: 23ab + 34bc + 45ac
var expr2 = constant(23).time(varExpr("a")).time(varExpr("b"))
        .plus(constant(34).time(varExpr("b")).time(varExpr("c")))
        .plus(constant(45).time(varExpr("a")).time(varExpr("c")));
// result: 23·10·15 + 34·15·20 + 45·10·20 = 22650
```

### Example 3: `Distance Calculation` - Product + Sum Combined

```java
// Point is a product type (x, y)
// Shape is a sum type (Triangle | Quadrilateral | Circle)

// Calculate distance from origin for a Point
double distanceFromOrigin(Point p) {
    return Math.sqrt(p.x() * p.x() + p.y() * p.y());
}

// Calculate area for any Shape (sum type)
int area(Shape shape) {
    return switch (shape) {
        case Shape.Triangle(Point p1, Point p2, Point p3) -> {
            // Use coordinates (product types) to calculate
            int base = distance(p1, p2);
            int height = /* calculate */;
            base * height / 2;
        }
        case Shape.Quadrilateral(Point p1, Point p2, Point p3, Point p4) -> {
            // Split into two triangles
        }
        case Shape.Circle(Point center, int radius) -> {
            // Use product components: center.x(), center.y(), radius
            (int)(Math.PI * radius * radius);
        }
    };
}
```

---

## When to Use Each Approach

### Use Simple Methods When:
- ✅ One fixed formula with no need for variation
- ✅ Performance is critical and overhead matters
- ✅ No need to inspect or transform the expression
- ✅ The expression is simple and unlikely to change
- ✅ You're computing a value and discarding the structure

### Use ADTs When:
- ✅ You need to handle multiple formula variants
- ✅ You need to analyze, transform, or simplify expressions
- ✅ You want to pretty-print or generate code in other languages
- ✅ The expression structure might grow over time
- ✅ You need to combine expressions (addition, multiplication, etc.)
- ✅ You want to support multiple representations (tree, string, code)
- ✅ You're building a domain-specific language or calculator
- ✅ You want the Open/Closed Principle (extend without modifying)

### Hybrid Approach
Many projects use both:
- **Simple methods** for UI events, straightforward calculations
- **ADTs** for core logic, expression trees, compilers, transformations

```java
// Simple method for a specific UI action
int calculateTotal(int quantity, double price) {
    return (int) (quantity * price);
}

// ADT for the ordering system's expression language
sealed interface PricingExpression permits ...
```

---

## Key Takeaways

1. **ADTs = Records + Sealed Interfaces + Pattern Matching**
2. **Product Types** (`Point(x, y)`) group related data
3. **Sum Types** (`Shape` = Triangle | Quadrilateral | Circle) discriminate variants
4. **Pattern Matching** extracts data based on the variant tag
5. **ADT vs Simple Method**: ADTs offer flexibility, extensibility, and structure inspection at the cost of more upfront code
6. **This project demonstrates**: Shape analysis (TesFunction), algebraic expressions (Expression), and the power of combining product and sum types

---
*Guide generated for the java25-featue-demo project. Covers Java 16+ pattern matching, Java 17+ sealed interfaces, and Java 16+ records.*