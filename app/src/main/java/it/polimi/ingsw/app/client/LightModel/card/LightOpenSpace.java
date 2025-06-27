package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.TUI.components.CardTUI;
import it.polimi.ingsw.app.client.TUI.components.FlightBoardTUI;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.states.ResolvingCard;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;

import java.io.IOException;


public class LightOpenSpace extends LightCard{
    @JsonCreator
    public LightOpenSpace(
            @JacksonInject LightGame game,
            @JacksonInject LightContext context,
            @JsonProperty("level") int level,
            @JsonProperty("lostDays") int lostDays,
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("image") String image
    ){
        super("OpenSpace", game,context, level, lostDays, rewardCredits, lostThings, image);
    }

    @Override
    public void displayBatteryChoice() {
        ResolvingCard.setReady();
        //Stampa della potenza corrente
        ShipTUI.drawShip(game.getPlayerFromColor(view.getClient().getMyColor()).getShip()); //Draw yous ship, eventually we could print a list or something better
        System.out.println("Your current power: "+ game.getPlayerFromColor(view.getClient().getMyColor()).getValueFromCriterion(game.getContext().getCurrentCriterion()));
        System.out.println(TerminalHelper.ANSI_MAGENTA + "You could improve your Engine Power by using batteries" + TerminalHelper.ANSI_RESET);
        System.out.println("  I r_bat col_bat r_doubleEng c_doubleEng       -> improve");
        System.out.println("               next                             -> I'm satisfied");
    }

    @Override
    public void handleBatteryChoice(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        if (parts[0].toUpperCase().equals("I") && parts.length == 5) {
            int row_bat = Integer.parseInt(parts[1]);
            int col_bat = Integer.parseInt(parts[2]);
            int row_doubleEng = Integer.parseInt(parts[3]);
            int col_doubleEng = Integer.parseInt(parts[4]);
            try{
                view.getClient().improveCriterion(view.getClient().getMyColor(),row_bat,col_bat,row_doubleEng,col_doubleEng); //TODO logic to force effect (maybe?). We surely need to handle the callback notification
            } catch (IOException e){
                view.getClient().displayException(e);
            }
        } else {
            System.out.println(TerminalHelper.ANSI_RED + "Invalid command" + TerminalHelper.ANSI_RESET);
            ResolvingCard.setChoiceNeeded();
        }
    }

    @Override
    public void show() {
        super.show();
        CardTUI.drawCard(this);
        FlightBoardTUI.draw(game.getFlightboard());
        System.out.println("Type \"next\" to move forward: ");
        ResolvingCard.setReady();
    }

    @Override
    public void reward() { //we are in the phase that will be crossed with the next effect -> reward hasn't been assigned yet
        super.reward();
        LightPlayer player = game.getContext().getPlayersInvolved().getFirst();//it will be just the one who is being processed
        FlightBoardTUI.draw(game.getFlightboard());
        System.out.println(TerminalHelper.ANSI_GREEN + "Your engine power is:  " + TerminalHelper.ANSI_RESET + player.getValueFromCriterion(LightCriterionType.ENGINE_POWER));
        System.out.println("Type \"next\" to travel at the speed of light: ");
        ResolvingCard.setReady();
    }
}
