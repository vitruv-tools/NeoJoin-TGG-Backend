package tools.vitruv.neojoin.tgg.operators.expressions;

/**
 * A variable expression
 *
 * <pre>
 * var variable = new VariableExpression("x");
 * </pre>
 */
public record VariableExpression(String name) implements ValueExpression {

    @Override
    public String toString() {
        return "<" + name + ">";
    }

    @Override
    public ValueExpression deepCopy() {
        return new VariableExpression(name);
    }
}
