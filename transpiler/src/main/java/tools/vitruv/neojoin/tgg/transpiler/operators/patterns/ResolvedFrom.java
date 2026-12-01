package tools.vitruv.neojoin.tgg.transpiler.operators.patterns;

import tools.vitruv.neojoin.tgg.operators.FQN;
import tools.vitruv.neojoin.tgg.transpiler.graph.tgg.TGGSlice;
import tools.vitruv.neojoin.tgg.transpiler.graph.tgg.TGGNode;

public record ResolvedFrom(FQN element) implements ResolvedPatternLink {

    @Override
    public TGGNode extendSlice(TGGSlice slice, TGGNode lastNode) {
        var node = slice.findByType(element);
        return node.orElseGet(() -> slice.addNode(element));
    }

    @Override
    public String toString() {
        return element.fqn();
    }
}
