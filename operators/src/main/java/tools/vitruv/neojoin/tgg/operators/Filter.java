package tools.vitruv.neojoin.tgg.operators;

import tools.vitruv.neojoin.tgg.operators.expressions.ConstantExpression;

public sealed interface Filter {

    record ConstantFilter(
        FQN element,
        String property,
        LogicOperator operator,
        ConstantExpression value
    ) implements Filter {

        @Override
        public String toString() {
            return "φ(" + element.fqn() + "::" + property + operator.print() + value.value() + ")";
        }
    }

    record FunctionFilter(FunctionInvocation function) implements Filter {

        public FunctionFilter(String function) {
            this(new FunctionInvocation(function));
        }

        public void setConstantArgument(String parameter, ConstantExpression value) {
            function.setConstantArgument(parameter, value.value());
        }

        public void setConstrainedArgument(String parameter, FQN element, String property) {
            function.setConstrainedArgument(parameter, element, property);
        }

        @Override
        public String toString() {
            return "φ(" + function + ")";
        }
    }

}
