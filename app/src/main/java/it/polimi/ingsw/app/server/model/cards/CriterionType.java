package it.polimi.ingsw.app.server.model.cards;

public enum CriterionType {
    CREW_NUMBER("Cabin"),
    ENGINE_POWER("Engine"),
    CANNON_POWER("Cannon"),
    EXPOSED_CONNECTORS("Connectors"); //not used

    private final String componentKey;

    CriterionType(String componentKey) {
        this.componentKey = componentKey;
    }

    public String getComponentKey() {
        return componentKey;
    }
}
