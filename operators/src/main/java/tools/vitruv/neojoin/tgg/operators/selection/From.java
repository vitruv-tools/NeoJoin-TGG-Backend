package tools.vitruv.neojoin.tgg.operators.selection;

import tools.vitruv.neojoin.tgg.operators.FQN;

public record From(FQN element) implements PatternLink {

    @Override
    public String toString() {
        return element.fqn();
    }
}
