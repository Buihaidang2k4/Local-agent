package com.localagent.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;

@Component
public class CalculatorTools {

    @Tool(description = "Calculate an arithmetic expression with + - * / % and parentheses. "
            + "Use it for any calculation with large or decimal numbers.")
    public String calculateExpression(@ToolParam(description = "For example (1200 + 350) * 8") String expression) {
        try {
            return new Calculator(expression).evaluateExpression().stripTrailingZeros().toPlainString();
        } catch (ArithmeticException | IllegalArgumentException e) {
            return "Cannot calculate: " + e.getMessage();
        }
    }

    private static final class Calculator {
        private final String text;
        private int position;
        private int depth;

        Calculator(String text) {
            this.text = text.replaceAll("\\s", "");
            if (this.text.length() > 200) {
                throw new IllegalArgumentException("expression is too long");
            }
        }

        BigDecimal evaluateExpression() {
            BigDecimal value = parseSum();
            if (position < text.length()) {
                throw new IllegalArgumentException("unexpected '" + text.charAt(position) + "'");
            }
            return value;
        }

        private BigDecimal parseSum() {
            BigDecimal value = parseProduct();
            while (true) {
                if (consumeIfNext('+')) {
                    value = value.add(parseProduct());
                } else if (consumeIfNext('-')) {
                    value = value.subtract(parseProduct());
                } else {
                    return value;
                }
            }
        }

        private BigDecimal parseProduct() {
            BigDecimal value = parseFactor();
            while (true) {
                if (consumeIfNext('*')) {
                    value = value.multiply(parseFactor(), MathContext.DECIMAL128);
                } else if (consumeIfNext('/')) {
                    value = value.divide(parseFactor(), MathContext.DECIMAL128);
                } else if (consumeIfNext('%')) {
                    value = value.remainder(parseFactor(), MathContext.DECIMAL128);
                } else {
                    return value;
                }
            }
        }

        private BigDecimal parseFactor() {
            if (++depth > 50) {
                throw new IllegalArgumentException("expression is nested too deeply");
            }
            try {
                if (consumeIfNext('-')) {
                    return parseFactor().negate();
                }
                if (consumeIfNext('(')) {
                    BigDecimal value = parseSum();
                    if (!consumeIfNext(')')) {
                        throw new IllegalArgumentException("missing )");
                    }
                    return value;
                }
                int start = position;
                while (position < text.length() && "0123456789.".indexOf(text.charAt(position)) >= 0) {
                    position++;
                }
                if (start == position) {
                    throw new IllegalArgumentException("a number is expected");
                }
                return new BigDecimal(text.substring(start, position));
            } finally {
                depth--;
            }
        }

        private boolean consumeIfNext(char expected) {
            if (position < text.length() && text.charAt(position) == expected) {
                position++;
                return true;
            }
            return false;
        }
    }
}
