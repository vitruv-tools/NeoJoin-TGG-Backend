package tools.vitruv.neojoin.tgg.operators;

import tools.vitruv.neojoin.tgg.operators.selection.Pattern;

import java.util.Collection;

public sealed interface Projection {

    record SimpleProjection(
        Pattern source,
        FQN target,
        String sourceProperty,
        String targetProperty
    ) implements Projection {

        public boolean isContained(Collection<Containment> containments, Pattern pattern) {
            return containments.stream().anyMatch(containment -> containment.sources().anyStartWith(pattern));
        }

        @Override
        public String toString() {
            return "π(" + source + "::" + sourceProperty + " => " + target.fqn() + "::" + targetProperty + ")";
        }
    }

    record DerivedProjection(FunctionInvocation function) implements Projection {

        @Override
        public String toString() {
            return "π(" + function + ")";
        }
    }

}
