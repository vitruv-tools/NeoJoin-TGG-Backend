package tools.vitruv.neojoin.tgg.transpiler.operators.patterns;

import tools.vitruv.neojoin.tgg.operators.FQN;
import tools.vitruv.neojoin.tgg.operators.LogicOperator;
import tools.vitruv.neojoin.tgg.operators.Tuple;
import tools.vitruv.neojoin.tgg.transpiler.graph.Attribute;
import tools.vitruv.neojoin.tgg.transpiler.graph.tgg.TGGNode;
import tools.vitruv.neojoin.tgg.transpiler.graph.tgg.TGGSlice;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public record ResolvedJoin(FQN element, List<Tuple<String, String>> constrainedProperties)
        implements ResolvedPatternLink {

    public ResolvedJoin {
        constrainedProperties = List.copyOf(constrainedProperties);
    }

    public ResolvedJoin(FQN element, Collection<Tuple<String, String>> constrainedProperties) {
        this(element, List.copyOf(constrainedProperties));
    }

    @Override
    public TGGNode extendSlice(TGGSlice slice, TGGNode lastNode) {
        TGGNode node = slice.findByType(element).orElseGet(() -> slice.addNode(element));
        for (var property : constrainedProperties) {

            var variable = lastNode.addVariableAttribute(property.first(), LogicOperator.Equals);
            node.addAttribute(new Attribute(property.last(), LogicOperator.Equals, variable));
        }
        return node;
    }

    @Override
    public String toString() {
        var conditions = constrainedProperties.stream()
                .map(props -> props.first() + "==" + props.last())
                .collect(Collectors.joining(","));
        return " ⨝(" + conditions + ") " + element.fqn();
    }
}
