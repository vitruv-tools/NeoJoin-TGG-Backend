package tools.vitruv.neojoin.tgg.operators.selection;

import tools.vitruv.neojoin.tgg.operators.FQN;
import tools.vitruv.neojoin.tgg.operators.Tuple;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public record Join(FQN element, List<Tuple<String, String>> constrainedProperties) implements PatternLink {

    public Join {
        constrainedProperties = List.copyOf(constrainedProperties);
    }

    public Join(FQN element, Collection<Tuple<String, String>> constrainedProperties) {
        this(element, List.copyOf(constrainedProperties));
    }

    public Join(FQN element, String originProperty, String destinationProperty) {
        this(element, List.of(new Tuple<>(originProperty, destinationProperty)));
    }

    public Join(FQN element, String property) {
        this(element, List.of(new Tuple<>(property, property)));
    }

    @Override
    public String toString() {
        var conditions = constrainedProperties.stream()
                .map(props -> props.first() + "==" + props.last())
                .collect(Collectors.joining(","));
        return " ⨝(" + conditions + ") " + element.fqn();
    }
}
