package it.polimi.ingsw.app.client.LightModel.card;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.client.View;


@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "name"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = LightAbandonedShip.class, name = "AbandonedShip"),
        @JsonSubTypes.Type(value = LightAbandonedStation.class, name = "AbandonedStation"),
        @JsonSubTypes.Type(value = LightCombatZone.class, name = "CombatZone"),
        @JsonSubTypes.Type(value = LightEpidemic.class, name = "Epidemic"),
        @JsonSubTypes.Type(value = LightMeteorSwarm.class, name = "MeteorSwarm"),
        @JsonSubTypes.Type(value = LightOpenSpace.class, name = "OpenSpace"),
        @JsonSubTypes.Type(value = LightPirates.class, name = "Pirates"),
        @JsonSubTypes.Type(value = LightPlanets.class, name = "Planets"),
        @JsonSubTypes.Type(value = LightSabotage.class, name = "Sabotage"),
        @JsonSubTypes.Type(value = LightSlavers.class, name = "Slavers"),
        @JsonSubTypes.Type(value = LightSmugglers.class, name = "Smugglers"),
        @JsonSubTypes.Type(value = LightStardust.class, name = "Stardust"),
})

@JsonIgnoreProperties(ignoreUnknown = true)

public abstract class LightCard {
    final protected String name;
    final protected LightGame game;
    final protected LightContext context;
    final protected int level;
    final protected int lostDays;
    final protected int rewardCredits;
    final protected int lostThings;
    final protected String image;
    static protected View view;

    public static void setView(View setView) { view = setView;}

    public LightCard(String name, LightGame game, LightContext context, int level, int lostDays, int rewardCredits, int lostThings, String image) {
        this.name = name;
        this.game = game;
        this.context = context;
        this.level = level;
        this.lostDays = lostDays;
        this.rewardCredits = rewardCredits;
        this.lostThings = lostThings;
        this.image = image;
    }
    public String toString() {
        return "Card{" +
                "name='" + name + '\'' +
                ", level=" + level +
                ", lostDays=" + lostDays +
                ", rewardCredits=" + rewardCredits +
                '}';
    }

    public void display(){ //TODO ragionare sulla necessità del visitor o di overridare in ogni carta
        context.getCurrentContextType().display(context);
    }
    public void displayChoice() { context.getCurrChoice().displayChoice(this);}
    public void displayBatteryChoice(){}
    public void displayCrewChoice(){}
    public void displayGoodsChoice(){}
    public void displayLandingPlanetChoice(){}
    public void displayYesOrNoChoice(){}
    
    //TODO per debugging, poi astratti
    public void setUp(){
        System.out.println("setUp");
    }
    public void show(){
        System.out.println("\uD83D\uDE80YOUR TURN\uD83D\uDE80");
    }
    public void criterion(){
        System.out.println("criterion");
    }
    public void attack(){

    }
    public void choice(){
        System.out.println("choice");
    }
    public void penalty(){
        System.out.println("penalty");
    }
    public void reward(){
        System.out.println("reward");
    }
    public void end(){
        System.out.println("end");
    }
    
    public void handleChoice(String input){ context.getCurrChoice().handle(this, input);}
    public void handleBatteryChoice(String input){}
    public void handleCrewChoice(String input){}
    public void handleGoodsChoice(String input){}
    public void handleLandingPlanetChoice(String input){}
    public void handleYesOrNoChoice(String input){}

    public String getImage(){
        return image;
    }
}
