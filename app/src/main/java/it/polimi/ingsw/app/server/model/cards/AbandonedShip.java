package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;
import it.polimi.ingsw.app.server.model.player.Player;

import java.util.ArrayList;
import java.util.List;

public class AbandonedShip extends Card{
    private int count=0;
    private boolean anybodyLanded = false;

    public AbandonedShip(String name, Game game, Context context, int level, int lostDays, int rewardCredits, int lostThings) {
        super(name, game, context, level, lostDays, rewardCredits, lostThings);
    }

    @Override
    public String toString() {
        return "Card{" +
                "name='" + name + '\'' +
                ", level=" + level +
                ", lostDays=" + lostDays +
                ", rewardCredits=" + rewardCredits +
                ", lostCrewmates=" + lostThings +
                '}';
    }

    @Override
    public void handleYesOrNoChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        if(choice){ //player wants to land
            anybodyLanded = true;
            game.getFlightboard().moveBackward(player.getRocket(),lostDays);
            player.addCredits(rewardCredits);
            player.setChoiceNeeded(false);
            context.setCurrentContextType(ContextType.END);
            effect();
        }
        else{ //next player
            player.setChoiceNeeded(false);
            count++;
            context.setCurrentContextType(ContextType.SETUP);
            effect();
        }
    }

    @Override
    public void setUp() {
        try {
            List<Player> involvedPlayers = new ArrayList<>();
            involvedPlayers.add(game.getActivePlayers().get(count));
            context.setPlayersInvolved(involvedPlayers); //players have to choose if they want to land
            player.setChoiceNeeded(true);
            context.setCurrentContextType(ContextType.CHOICE);
            context.setChoice(Choice.YESORNO_CHOICE);
        }
        catch(IndexOutOfBoundsException e){
            context.setCurrentContextType(ContextType.END);//nobody landed
            effect();
        }
    }

    @Override
    public void end() {
        if(anybodyLanded){
            Player explorer = context.getPlayersInvolved().getFirst(); //the player who landed is the active one
            if(explorer.isDubbed()) game.endFlight(explorer);
        }
        //todo: game-state logic
    }
}
