package it.polimi.ingsw.app.server.model.components;

public enum GoodsType {
    BLUE(1), GREEN(2), YELLOW(3), RED(4);

    private final int creditValue;

    //method to assign a value to goods each time one is added
    GoodsType(int creditValue) {
        this.creditValue = creditValue;
    }

    public int getCreditValue() {
        return creditValue;
    }
}

