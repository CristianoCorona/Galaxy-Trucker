package it.polimi.ingsw.app.client.LightModel.card;

public enum LightCriterionType {
    CREW_NUMBER("Cabin"),
    ENGINE_POWER("Engine"),
    CANNON_POWER("Cannon"),
    EXPOSED_CONNECTORS("Connectors"),
    NO_CRITERION("No criterion"),;

    private final String componentKey;

    LightCriterionType(String componentKey) {
        this.componentKey = componentKey;
    }

    public String getComponentKey() {
        return componentKey;
    }
}
