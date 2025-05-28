package it.polimi.ingsw.app.client.LightModel.component;

public enum LightGoodsType {
    BLUE(1),GREEN(2), YELLOW(3) , RED(4);

    private final int creditValue;

    LightGoodsType(int creditValue) {
        this.creditValue = creditValue;
    }
    public int getCreditValue() {
        return creditValue;
    }
}
