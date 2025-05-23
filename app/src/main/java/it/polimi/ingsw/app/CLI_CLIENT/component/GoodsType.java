package it.polimi.ingsw.app.CLI_CLIENT.component;

public enum GoodsType {
    BLUE(1),GREEN(2), YELLOW(3) , RED(4);

    private final int creditValue;

    GoodsType(int creditValue) {
        this.creditValue = creditValue;
    }
    public int getCreditValue() {
        return creditValue;
    }
}
