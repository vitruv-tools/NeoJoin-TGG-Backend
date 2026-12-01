package tools.vitruv.neojoin.tgg.operators.selection;

import tools.vitruv.neojoin.tgg.operators.FQN;

public sealed interface PatternLink permits From, Join, Ref, ThetaJoin {
    FQN element();
}
