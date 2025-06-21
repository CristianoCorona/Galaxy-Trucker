package it.polimi.ingsw.app.server.model.cards;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonSubTypes;

import it.polimi.ingsw.app.networking.rmi.EffectUpdater;
import it.polimi.ingsw.app.server.model.game.*;
import it.polimi.ingsw.app.server.model.player.*;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "name"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = AbandonedShip.class, name = "AbandonedShip"),
    @JsonSubTypes.Type(value = AbandonedStation.class, name = "AbandonedStation"),
    @JsonSubTypes.Type(value = CombatZone.class, name = "CombatZone"),
    @JsonSubTypes.Type(value = Epidemic.class, name = "Epidemic"),
    @JsonSubTypes.Type(value = MeteorSwarm.class, name = "MeteorSwarm"),
    @JsonSubTypes.Type(value = OpenSpace.class, name = "OpenSpace"),
    @JsonSubTypes.Type(value = Pirates.class, name = "Pirates"),
    @JsonSubTypes.Type(value = Planets.class, name = "Planets"),
    @JsonSubTypes.Type(value = Sabotage.class, name = "Sabotage"),
    @JsonSubTypes.Type(value = Slavers.class, name = "Slavers"),
    @JsonSubTypes.Type(value = Smugglers.class, name = "Smugglers"),
    @JsonSubTypes.Type(value = Stardust.class, name = "Stardust"),
})

@JsonIgnoreProperties(ignoreUnknown = true) //we will use boolean FirstFlight just to filter the cards, but is not an actual field

public abstract class Card {
    final protected String name;
    final protected Game game;
    final protected Context context;
    final protected int level;
    final protected int lostDays;
    final protected int rewardCredits;
    final protected int lostThings;
    final protected String image; //used as key to build the same card in both Server and Client

    public Card(String name, Game game, Context context, int level, int lostDays, int rewardCredits, int lostThings, String image) {
        this.name = name;
        this.game = game;
        this.context = context; //context has to be created before cards
        this.level = level;
        this.lostDays = lostDays;
        this.rewardCredits = rewardCredits;
        this.lostThings = lostThings;
        this.image = image;
    }

    @Override
    public String toString() {
        return "Card{" +
                "name='" + name + '\'' +
                ", level=" + level +
                ", lostDays=" + lostDays +
                ", rewardCredits=" + rewardCredits +
                '}';
    }

    public void effect(){
        context.getCurrentContextType().action(context);
    }
    public void handleChoice(PlayerColor color, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num){
        Player player = game.getPlayerFromColor(color);
        context.getChoice().visit(game,player,choice,row_battery,row_target,col_battery,col_target, num);
    }
    public void setUp(){ //TODO super at the beginning of every method
        EffectUpdater.enqueueContextType(ContextType.SETUP);
    }
    public void show(){
        EffectUpdater.enqueueContextType(ContextType.SHOW);
    }
    public void criterion(){
        EffectUpdater.enqueueContextType(ContextType.CRITERION);

    }
    public void attack(){
        EffectUpdater.enqueueContextType(ContextType.ATTACK);

    }
    public void choice(){
        EffectUpdater.enqueueContextType(ContextType.CHOICE);
    }
    public void penalty(){
        EffectUpdater.enqueueContextType(ContextType.PENALTY);
    }
    public void reward(){
        EffectUpdater.enqueueContextType(ContextType.REWARD);
    }
    public void end(){
        EffectUpdater.enqueueContextType(ContextType.END);
    }

    public void handleBatteryChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num){
    }
    public void handleCrewChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num){
    }
    public void handleGoodsChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num){
    }
    public void handleLandingPlanetChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num){
    }
    public void handleYesOrNoChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num){
    }

    public String getImage(){return image;}
}
