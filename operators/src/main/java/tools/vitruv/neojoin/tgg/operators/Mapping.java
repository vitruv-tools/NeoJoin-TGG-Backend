package tools.vitruv.neojoin.tgg.operators;

import java.util.Comparator;
import java.util.Objects;

/**
 * Mapping between a source and target element
 * <br/>
 * Example:
 * This query
 * <pre>
 * σ(A => A')
 * </pre>
 * has the mapping
 * <pre>
 * (A,A')
 * </pre>
 * However, more complex queries can have multiple mappings:
 * <pre>
 * σ(A ⨝(id) B => A')
 * </pre>
 * has the mappings
 * <pre>
 * { (A,A'), (B,A') }
 * </pre>
 * Mappings are ordered by their source and then by their target, so that sets of mappings have a defined iteration
 * order.
 */
public record Mapping(FQN source, FQN target) implements Comparable<Mapping> {

    private static final Comparator<Mapping> ORDER = Comparator
            .comparing((Mapping mapping) -> mapping.source().metamodelName())
            .thenComparing(mapping -> mapping.source().localName())
            .thenComparing(mapping -> mapping.target().metamodelName())
            .thenComparing(mapping -> mapping.target().localName());

    @Override
    public int compareTo(Mapping other) {
        return ORDER.compare(this, other);
    }

    @Override
    public String toString() {
        return source.fqn() + " => " + target.fqn();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Mapping(var source1, var target1)
                && Objects.equals(source, source1) && Objects.equals(target, target1);
    }
}
