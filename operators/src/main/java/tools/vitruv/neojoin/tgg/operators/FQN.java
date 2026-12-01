package tools.vitruv.neojoin.tgg.operators;

public record FQN(String metamodelName, String localName) {

    public FQN(String localName) {
        this("", localName);
    }

    public String fqn() {
        return metamodelName + "." + localName;
    }

    public FQN resolveInMetamodel(String metamodel) {
        return new FQN(metamodel, localName);
    }

    public FQN withLocalName(String localName) {
        return new FQN(metamodelName, localName);
    }
}
