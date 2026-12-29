package org.abhi.java25featuedemo.alg_data_pattern_match;

import java.util.Map;

sealed interface Expression {
    record ConstExpr(int value) implements Expression {}
    record VarExpr(String name) implements Expression {}
    record AdditionalExpr(Expression left, Expression right) implements Expression {}
    record MultiplicationExpr(Expression left, Expression right) implements Expression {}

    default int evaluate(Map<String, Integer> values) {
        return switch (this){
            case ConstExpr(var value) -> value;
            case VarExpr(var name ) -> values.get(name) ;
            case AdditionalExpr(var left, var right) -> left.evaluate(values) + right.evaluate(values);
            case MultiplicationExpr(Expression left, Expression right) -> left.evaluate(values) * right.evaluate(values);
        };
    }

    static Expression constant(int value) {
        return new ConstExpr(value);
    }
    static Expression varExpr(String name) {
        return new VarExpr(name);
    }
    default Expression plus(Expression other) {
        return new AdditionalExpr(this, other);
    }
    default Expression time(Expression others) {
        return new MultiplicationExpr(this, others);
    }

    static void main() {

        // 4x+3y+2z+1 = 126
        var expr1 = constant(4).time(varExpr("x"))
                .plus(constant(3).time(varExpr("y")))
                .plus(constant(2).time(varExpr("z")))
                .plus(constant(1));
        var values = Map.of("x", 10, "y", 15, "z", 20);
        IO.println(expr1.evaluate(values));

        // 23ab+34bc+45ac

        var expr2 = constant(23).time(varExpr("a")).time(varExpr("b"))
                .plus(constant(34).time(varExpr("b")).time(varExpr("c")))
                .plus(constant(45).time(varExpr("a")).time(varExpr("c")));

        var values2 = Map.of("a", 10, "b", 15, "c", 20);
        IO.println(expr2.evaluate(values2));
    }
}
