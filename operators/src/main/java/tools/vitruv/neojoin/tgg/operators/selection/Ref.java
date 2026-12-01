package tools.vitruv.neojoin.tgg.operators.selection;

import tools.vitruv.neojoin.tgg.operators.FQN;

public record Ref(FQN element, String reference) implements PatternLink {

    @Override
    public String toString() {
        return "-[" + reference + "]->" + element.fqn();
    }
}
