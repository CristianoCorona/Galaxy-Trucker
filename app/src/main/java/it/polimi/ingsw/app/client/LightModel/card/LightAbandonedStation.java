package it.polimi.ingsw.app.client.LightModel.card;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import it.polimi.ingsw.app.client.LightModel.component.LightComponent;
import it.polimi.ingsw.app.client.LightModel.component.LightGoodsType;
import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.TUI.components.CardTUI;
import it.polimi.ingsw.app.client.TUI.components.ComponentTUI;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.states.ResolvingCard;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.client.TUI.components.FlightBoardTUI;
import it.polimi.ingsw.app.server.model.player.Player;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

public class LightAbandonedStation extends  LightCard {
    private final List<LightGoodsType> goods; 
    private List<LightGoodsType> taken; 
    private List<LightGoodsType> left; 
    int prevCrew; 
    int currCrew; //to determine how many i have already lost
    boolean isFirstChoice = true;

    @JsonCreator
    public LightAbandonedStation(
            @JacksonInject LightGame game,
            @JacksonInject LightContext context,
            @JsonProperty("level") int level,
            @JsonProperty("lostDays") int lostDays,
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int crewRequired,
            @JsonProperty("goods") List <LightGoodsType> goods,
            @JsonProperty("image") String image
    ){
        super("AbandonedStation", game, context, level, lostDays, rewardCredits, crewRequired, image);
        this.goods = goods;
    }

    @Override
    public void displayCrewChoice() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        ShipTUI.drawShip(target.getShip());
        currCrew = target.getValueFromCriterion(LightCriterionType.CREW_NUMBER);
        if(isFirstChoice){
            isFirstChoice=false;
            prevCrew = currCrew;
        }
        System.out.println("Your cabins are: ");
        List<LightComponent> cabs = target.getShip().getComponents_map().get("Cab");
        int count = 1;
        for (LightComponent c: cabs){
            System.out.println((count++)+") ");
            ComponentTUI.drawComponent(c);
            System.out.println();
            System.out.println(TerminalHelper.ANSI_MAGENTA + "position: " + TerminalHelper.ANSI_RESET + "("+c.getRow()+","+c.getCol()+")\n");
        }
        System.out.println("Would you like to explore the abandoned station? You need to loose "+ (lostThings - (prevCrew - currCrew)) +" crewmates.");
        prevCrew = currCrew;
        System.out.println("Keep in mind you will also loose "+ lostDays + " day"+(lostDays>1?"s":""));
        System.out.println("* Yes -> type \"R row col num\" to kick #num crewmates out of cabin (row,col)");
        System.out.println("*  No ->  type \"next\" ");
        ResolvingCard.setReady();
    }

    @Override
    public void handleCrewChoice(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        if (parts[0].toUpperCase().equals("R") && parts.length == 4) {
            int row_cab = Integer.parseInt(parts[1]);
            int col_cab = Integer.parseInt(parts[2]);
            int numCrew = Integer.parseInt(parts[3]);
            try{
                view.getClient().handleCrewChoice(view.getClient().getMyColor(),row_cab,col_cab,numCrew);            
            } 
            catch (IOException e){
                    view.getClient().displayException(e);
            }
        } else {
            System.out.println(TerminalHelper.ANSI_RED + "Invalid command" + TerminalHelper.ANSI_RESET);
            ResolvingCard.setChoiceNeeded();
        }
    }

    @Override
    public void displayGoodsChoice() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        ShipTUI.drawShip(target.getShip());

        int count = 1;
        if(target.getShip().getComponents_map().containsKey("Carg")) {
            System.out.println("Your " + TerminalHelper.ANSI_YELLOW + "cargo holds " + TerminalHelper.ANSI_RESET + "are: ");
            List<LightComponent> cargoHolds = target.getShip().getComponents_map().get("Carg");
            for (LightComponent c : cargoHolds) {
                System.out.println((count++) + ") ");
                ComponentTUI.drawComponent(c);
                System.out.println();
                System.out.println(TerminalHelper.ANSI_MAGENTA + "position: " + TerminalHelper.ANSI_RESET + "(" + c.getRow() + "," + c.getCol() + ")\n");
            }
        }
        if(target.getShip().getComponents_map().containsKey("SpCa")) {
            List<LightComponent> specialCargoHolds = target.getShip().getComponents_map().get("SpCa");
            System.out.println("Your " + TerminalHelper.ANSI_YELLOW + "special cargo " + TerminalHelper.ANSI_RESET + "holds are: ");
            for (LightComponent c : specialCargoHolds) {
                System.out.println((count++) + ") ");
                ComponentTUI.drawComponent(c);
                System.out.println();
                System.out.println(TerminalHelper.ANSI_MAGENTA + "position: " + TerminalHelper.ANSI_RESET + "(" + c.getRow() + "," + c.getCol() + ")\n");
            }
        }

        count = 1;
        System.out.println(TerminalHelper.ANSI_CYAN + "In this abandoned station you can find: "+ TerminalHelper.ANSI_RESET);
        for (LightGoodsType g: context.getCurrentReward()) {
            System.out.println((count++)+") ");
            System.out.println(g.toString()+" ");
        }

        System.out.println("Would you like to take/leave some goods?");
        // display what you can find!
        System.out.println("* Take -> type \" T <index> <row> <col> \" to put good in #index in cargo (row, col)");
        System.out.println("* Leave -> type \" L <row> <col> <Index>\" to leave #index good from cargo (row,col)");
        System.out.println("* Finish ->  type \"next\" ");
        ResolvingCard.setReady();
    }

    @Override
    public void handleGoodsChoice(String input) { // todo execute commands
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        if (parts[0].toUpperCase().equals("T") && parts.length == 4) {
            int goodIndex = Integer.parseInt(parts[1])-1;
            int rowCar = Integer.parseInt(parts[2]);
            int ColCar = Integer.parseInt(parts[3]);
            try{
                view.getClient().handleGoodsChoiceTake(view.getClient().getMyColor(),goodIndex, rowCar, ColCar);            
            } 
            catch (IOException e){
                    view.getClient().displayException(e);
            }
        } 
        else if (parts[0].toUpperCase().equals("L") && parts.length == 4) {
            int rowCar = Integer.parseInt(parts[1]);
            int ColCar = Integer.parseInt(parts[2]);
            int goodIndex = Integer.parseInt(parts[3]);
            try{
                view.getClient().handleGoodsChoiceLeave(view.getClient().getMyColor(), rowCar, ColCar, goodIndex);            
            } 
            catch (IOException e){
                    view.getClient().displayException(e);
            }
        }
        else {
            System.out.println(TerminalHelper.ANSI_RED + "Invalid command" + TerminalHelper.ANSI_RESET);
            ResolvingCard.setChoiceNeeded();
        }
    }

    @Override
    public void setUp() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        ShipTUI.drawShip(target.getShip());
        Set<String> comps = target.getShip().getComponents_map().keySet();
        if(!(comps.contains("Carg")||comps.contains("SpCa"))) {
            System.out.println(TerminalHelper.ANSI_RED + "You don't have any Cargo...nothing interesting here"+ TerminalHelper.ANSI_RESET);
        }else
            System.out.println(TerminalHelper.ANSI_RED + "You don't have enough crewmates to explore the ship...keep moving"+ TerminalHelper.ANSI_RESET);
        System.out.println("Type \"next\" to continue:");
        ResolvingCard.setReady();
    }

    //TODO not sure is needed
    @Override
    public void reward() { // TODO fix there is a goods choice in between
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        ShipTUI.drawShip(target.getShip());
        FlightBoardTUI.draw(game.getFlightboard());
        System.out.println(TerminalHelper.ANSI_GREEN + "you took this goods: " +TerminalHelper.ANSI_RESET);
        for (LightGoodsType lightGoodsType : taken) {
            System.out.println(taken.toString());
        }
        System.out.println(TerminalHelper.ANSI_GREEN + "you left behind this goods: " +TerminalHelper.ANSI_RESET);
        for (LightGoodsType lightGoodsType : taken) {
            System.out.println(taken.toString());
        }
        System.out.println("Type \"next\" to continue:");
        ResolvingCard.setReady();
    }
}
