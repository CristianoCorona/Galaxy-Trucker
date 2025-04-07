package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.exceptions.EmptyExc;
import it.polimi.ingsw.app.server.exceptions.InvalidComponentExc;
import it.polimi.ingsw.app.server.model.Game;
import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AbandonedShip extends Card{
    private int count=0;
    private boolean anybodyLanded = false;
    private int currPlayerLostCrew=0;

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
            if(player.computeCriterion(CriterionType.CREW_NUMBER)<lostThings) { //player cannot get the reward; its choice is not valid
                player.setChoiceNeeded(false);
                count++;
                context.setCurrentContextType(ContextType.SETUP);
                throw new IllegalStateException("You are not allowed to land");
                return;
            }
            anybodyLanded = true;
            game.getFlightboard().moveBackward(player.getRocket(),lostDays);
            context.setCurrentPenalty(new Penalty(game,lostThings,null,PenaltyType.CREW_LOSS));
            context.applyPenalty();
        }
        else{ //next player
            player.setChoiceNeeded(false);
            count++;
            context.setCurrentContextType(ContextType.SETUP);
            effect();
        }
    }

    @Override
    public void handleCrewChoice(Game game, Player player, boolean choice, int row_battery, int col_battery, int row_target, int col_target, int num) {
        Optional<Component> cabin;

        cabin = player.getShip().getFromGrid(row_target,col_target);

        //Exceptions
        if(cabin.isEmpty()) throw new EmptyExc();

        if(!cabin.getComponentCode().equals("Cabin")){ //the player is trying to boost is power with a wrong component
            throw new InvalidComponentExc("Not a Cabin");
        }

        if(cabin.get().getPrimaryInfo()<num) {
            throw new InvalidComponentExc("Not enough Crewmates!");
        }

        context.solveChoice(game,player,choice,row_battery,col_battery,row_target,col_target,num);
        currPlayerLostCrew+=num;
        if(currPlayerLostCrew>=lostThings){ //player has paid is debt; time to reward
            player.addCredits(rewardCredits);
            player.setChoiceNeeded(false);
            context.setCurrentContextType(ContextType.END);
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
        context.reset();
        //todo: game-state logic
    }
}
