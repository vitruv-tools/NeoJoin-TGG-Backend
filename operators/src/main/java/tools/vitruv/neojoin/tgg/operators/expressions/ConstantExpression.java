package tools.vitruv.neojoin.tgg.operators.expressions;

/**
 * A constant expression
 *
 * <pre>
 * var constant = ConstantExpression.createPrimitive(5);
 * constant.value() == "5";
 * var constantString = ConstantExpression.createString("Text");
 * constantString.value() == "\"Text\"";
 * </pre>
 */
public record ConstantExpression(String value) implements ValueExpression {

    public static ConstantExpression createString(String value) {
        return new ConstantExpression("\"" + value + "\"");
    }

    public static <T> ConstantExpression createPrimitive(T value) {
        return new ConstantExpression(value.toString());
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public ValueExpression deepCopy() {
        return new ConstantExpression(value);
    }
}
