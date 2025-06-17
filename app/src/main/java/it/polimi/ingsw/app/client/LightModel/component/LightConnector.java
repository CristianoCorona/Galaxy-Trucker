package it.polimi.ingsw.app.client.LightModel.component;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum LightConnector {
    SMOOTH_SIDE("SmoothSide"),
    ONE_PIPE("OnePipe"),
    TWO_PIPE("TwoPipe"),
    UNIVERSAL_PIPE("UniversalPipe");

    private final String jsonValue;

    LightConnector(String jsonValue) {
        this.jsonValue = jsonValue;
    }

    @JsonCreator
    public static LightConnector fromJson(String jsonValue) {
        for (LightConnector connector : LightConnector.values()) {
            if (connector.jsonValue.equals(jsonValue)) {
                return connector;
            }
        }
        return null;
    }
}
