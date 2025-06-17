package it.polimi.ingsw.app.client.LightModel.component;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.databind.JsonNode;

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
    public static LightConnector fromJson(JsonNode node) {
        // Se riceviamo direttamente una stringa (per altri contesti)
        if (node.isTextual()) {
            return fromString(node.asText());
        }

        // Se riceviamo un oggetto con campo "type"
        if (node.isObject() && node.has("type")) {
            JsonNode typeNode = node.get("type");
            if (typeNode.isTextual()) {
                return fromString(typeNode.asText());
            }
        }

        throw new IllegalArgumentException("Formato JSON non supportato per LightConnector: " + node);
    }

    private static LightConnector fromString(String jsonValue) {
        for (LightConnector connector : values()) {
            if (connector.jsonValue.equals(jsonValue)) {
                return connector;
            }
        }
        throw new IllegalArgumentException("Valore non riconosciuto per LightConnector: " + jsonValue);
    }
}
