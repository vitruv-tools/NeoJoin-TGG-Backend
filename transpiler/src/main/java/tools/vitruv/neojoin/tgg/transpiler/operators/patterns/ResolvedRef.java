package tools.vitruv.neojoin.tgg.transpiler.operators.patterns;

import tools.vitruv.neojoin.tgg.operators.FQN;
import tools.vitruv.neojoin.tgg.transpiler.graph.tgg.TGGLink;
import tools.vitruv.neojoin.tgg.transpiler.graph.tgg.TGGNode;
import tools.vitruv.neojoin.tgg.transpiler.graph.tgg.TGGSlice;

public record ResolvedRef(FQN element, String reference) implements ResolvedPatternLink {

    @Override
    public TGGNode extendSlice(TGGSlice slice, TGGNode lastNode) {
        final TGGNode node = slice.findByType(element).orElseGet(() -> slice.addNode(element));
        lastNode.addLink(TGGLink.createBlack(reference, node));
        return node;
    }

    @Override
    public String toString() {
        return "-[" + reference + "]->" + element.fqn();
    }
}
