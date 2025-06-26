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
import it.polimi.ingsw.app.client.TUI.components.FlightBoardTUI;
import it.polimi.ingsw.app.client.TUI.components.ShipTUI;
import it.polimi.ingsw.app.client.TUI.states.ResolvingCard;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.server.model.cards.Context;
import it.polimi.ingsw.app.server.model.cards.Planet;
import it.polimi.ingsw.app.server.model.cards.Planets;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.player.Player;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LightPlanets extends LightCard {
    final private List<LightPlanet> planets;


    @JsonCreator
    public LightPlanets(
            @JacksonInject LightGame game,
            @JacksonInject LightContext context,
            @JsonProperty("level") int level,
            @JsonProperty("lostDays") int lostDays,
            @JsonProperty("rewardCredits") int rewardCredits,
            @JsonProperty("lostThings") int lostThings,
            @JsonProperty("planets") List<LightPlanet> planets,
            @JsonProperty("image") String image
    ) {

        super("Planets", game, context, level, lostDays, rewardCredits, lostThings, image);
        this.planets = planets;
    }

    @Override
    public void displayLandingPlanetChoice() {
        ResolvingCard.setReady();
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        CardTUI.drawCard(this);
        FlightBoardTUI.draw(game.getFlightboard());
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

        System.out.println("Here are the Planets:");
        List<LightPlanet> contPlanets = context.getAvailablePlanets();
        count = 0;
        for (LightPlanet p : contPlanets) {
            System.out.print(TerminalHelper.ANSI_BLUE+(count++) + ") "+TerminalHelper.ANSI_RESET);
            if(p.isOccupied()){
                System.out.println(TerminalHelper.ANSI_YELLOW +"* "+ p.getColor() + " player landed here."+TerminalHelper.ANSI_RESET);
            } else{
                System.out.println(TerminalHelper.ANSI_GREEN+ "* (empty)" + TerminalHelper.ANSI_RESET);
            }
            System.out.println(TerminalHelper.ANSI_MAGENTA + "* Goods:"+ TerminalHelper.ANSI_RESET);
            int goodIdx = 0;
            for (LightGoodsType g: p.getGoods()) {
                System.out.print((goodIdx++)+") "+g.toString());
            }
            System.out.println();
        }
        System.out.println("Would you like to land? Keep in mind that you will loose "+ lostDays + " days of flight (flightboard above): ");
        System.out.println("* Yes -> type \"Y "+TerminalHelper.ANSI_BLUE+"idx"+ TerminalHelper.ANSI_RESET+"\"" );
        System.out.println("* No -> type \"next\"");

    }

    @Override
    public void handleLandingPlanetChoice(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        if (parts[0].toUpperCase().equals("Y") && parts.length == 2) {
            int planet_index = Integer.parseInt(parts[1]);
            try{
                view.getClient().handlePlanetChoice(view.getClient().getMyColor(),planet_index);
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
        System.out.println(TerminalHelper.ANSI_CYAN + "On this planet you can find: "+ TerminalHelper.ANSI_RESET);
        for (LightGoodsType g: context.getCurrentReward()) {
            System.out.println("|"+(count++)+") ");
            System.out.println(g.toString()+"  ");
        }

        System.out.println("Would you like to take/leave some goods?");
        // display what you can find!
        System.out.println("* Take -> type \" T <index> <row> <col> \" to put good in #index in cargo (row, col)");
        System.out.println("* Leave -> type \" L <row> <col> <Index>\" to leave #index (starting from 0) good from cargo (row,col)");
        System.out.println("* Finish ->  type \"next\" ");
        ResolvingCard.setReady();
    }

    @Override
    public void handleGoodsChoice(String input) {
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
    public void penalty() {
        LightPlayer target = game.getPlayerFromColor(view.getClient().getMyColor());
        System.out.println("This is new situation of the flightboard:");
        FlightBoardTUI.draw(game.getFlightboard());
        if(target.getPosition()==1){
            System.out.println("Type \"next\" to see if anyone fell to far behind:");
            ResolvingCard.setReady();
        }
        else{
            System.out.println("Wait for the leader to keep going.");
        }
    }
}
