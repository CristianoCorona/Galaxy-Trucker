package it.polimi.ingsw.app.server.model.game;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ArrayDeque;

import com.fasterxml.jackson.databind.InjectableValues;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.File;

import it.polimi.ingsw.app.server.model.cards.*;
import it.polimi.ingsw.app.server.model.flightboard.FlightBoard;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import it.polimi.ingsw.app.server.model.game.Game;
import it.polimi.ingsw.app.server.model.game.HourGlass;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;
import it.polimi.ingsw.app.server.exceptions.*;
import java.io.IOException;
import java.util.Deque;

public class FirstFlight extends Game {
    private final int hourglass_flips = 1;
    private final int tracksize = 18;
    private final int[] starting_positions = {0, 1, 2, 4};

    public FirstFlight(){
        super();
        this.type = "FirstFlight";
        hourglass = new HourGlass(hourglass_flips);
        flightboard = new FlightBoard(tracksize, starting_positions);
   }

   @Override
   public void addPlayer(String nickname, PlayerColor color) throws NoMoreSpaceExc, InvalidStateExc{
       if(curr_state != State.SET_UP)
           throw new InvalidStateExc();
       if(starting_player.containsKey(color) || starting_player.size()>4)
           throw new NoMoreSpaceExc();

       boolean[][] constraints = {
           {false, false, false, true, false, false, false},
           {false, false, true, true, true, false, false},
           {false, true, true, true, true, true, false},
           {false, true, true, true, true, true, false},
           {false, true, true, false, true, true, false}
       };
       Player player = new Player(color,nickname, constraints);
       active_players.add(player);
       starting_player.put(color, player);
   }

   @Override
   public void setSecretPile(InputStream jsonfile) throws IOException{
       ObjectMapper mapper = new ObjectMapper();
       mapper.registerSubtypes(
               StructuralModule.class,
               LifeSupportSystem.class,
               Cabin.class
               );
       mapper.registerSubtypes(
               OnePipe.class,
               TwoPipe.class,
               UniversalPipe.class,
               SmoothSide.class
               );


       ArrayList<Component> components = new ArrayList<>();
       try {
           JsonNode root = mapper.readTree(jsonfile);

           for (JsonNode node : root) {
               String type = node.get("type").asText();

               if (type.equals("LifeSupportSystem")) {
                   // Override: forza il tipo a StructuralModule TODO da debuggare/riconsiderare
                   //((ObjectNode) node).put("type", "StructuralModule");
               }
               Component component = mapper.treeToValue(node, Component.class);
               components.add(component);
           }
       } catch (IOException e) {
           throw new RuntimeException("Error serializing JSON file", e);
       }

       Collections.shuffle(components);
       ArrayDeque<Component> secret_pile = new ArrayDeque<>();
       for (Component component : components){
           int iter = (int) (Math.random() * 4);
           for ( ; iter > 0; iter--)
               component.rightRotate();
           secret_pile.add(component);
       }
       this.secret_components.clear();
       this.secret_components.addAll(secret_pile);
   }

   @Override
   public void setDecks(InputStream jsonfile) throws IOException{
       ObjectMapper mapper = new ObjectMapper();

       mapper.registerSubtypes(
               AbandonedShip.class,
               AbandonedStation.class,
               CombatZone.class,
               Epidemic.class,
               MeteorSwarm.class,
               OpenSpace.class,
               Pirates.class,
               Planets.class,
               Sabotage.class,
               Slavers.class,
               Smugglers.class,
               Stardust.class
       );

       mapper.setInjectableValues(new InjectableValues.Std()
               .addValue(Game.class, this)
               .addValue(Context.class, context) // Assicurati che sia disponibile
       );

       ArrayList<Card> firstFlightCards = new ArrayList<>();

       try {
           JsonNode aux = mapper.readTree(jsonfile);
           if (aux.isArray()){
               for (JsonNode node : aux){
                   JsonNode firstFlightNode = node.get("firstFlight");

                   if (firstFlightNode.asBoolean()){
                       try {
                           Card card = mapper.treeToValue(node, Card.class);
                           firstFlightCards.add(card);
                       }
                       catch (Exception e) {
                           System.err.println("Errore deserializzando nodo: " + node.toPrettyString());
                           throw e;
                       }
                   }
               }
           }
       }
       catch (Exception e) {
           throw new RuntimeException("Error serializing JSON file", e);
       }

       ArrayDeque<Card> playdeck = new ArrayDeque<>(firstFlightCards);
       this.flightboard.setPlayDeck(playdeck);
   }

   @Override
   public void componentToSideBoard(PlayerColor color) throws HandEmptyExc, NoMoreSpaceExc, WrongItemExc, InvalidStateExc{
        throw new InvalidStateExc("Sideboard not available in FirstFlight");
   } //there's no sideboard
   @Override
   public void componentFromSideBoard(PlayerColor color, int index) throws InvalidSpaceExc, HandFullExc{} //there's no sideboard

   @Override
   public void scryPrepDeck(PlayerColor color, int index) throws HandFullExc, DeckAlreadyTakenExc, AlreadyFinishedExc {}
   @Override
   public void stopScrying(PlayerColor color) throws HandEmptyExc, WrongItemExc {}

   @Override
   public void shufflePlayDeck() throws IllegalStateException{
       if(curr_state != State.PREPARING_FLIGHT)
           throw new IllegalStateException();
       ArrayList<Card> aux = new ArrayList<>(flightboard.getPlayDeck());
       Collections.shuffle(aux);
       Deque<Card> playdeck = new ArrayDeque<>(aux);
       flightboard.setPlayDeck(playdeck);
   }

   @Override
   public void assignPodiumBonus() throws IllegalStateException {
       if(curr_state != State.ENDGAME)
           throw new IllegalStateException();
       for (Player player : active_players) {
           int position = player.getPosition();
           if(position > 0)
               player.addCredits(5 - position);
       }
   }

   @Override
   public void assignBestShipBonus() throws IllegalStateException {
       if(curr_state != State.ENDGAME)
           throw new IllegalStateException();
       Player winner = null;
       int exposed;
       int currmin = 5000;
       for (Player player : active_players) {
           if(player.getPosition() > 0){
               exposed = player.countExposedConnectors();
               if(exposed < currmin){
                   currmin = exposed;
                   winner = player;
               }
           }
       }
       if(winner != null)
           winner.addCredits(2);
   }

    @Override
    public boolean isFirstFlight() {
        return true;
    }

    //alien cannot be placed in this game
    @Override
    public void addCrewmate(PlayerColor color, int row, int col, int type) throws InvalidStateExc, InvalidComponentExc, InvalidSpaceExc, AlreadyFinishedExc {
        if(type!=0){ //assuming 0 is human
            throw new InvalidStateExc("You cannot add an alien in a FirstFlight");
        }
        else
            super.addCrewmate(color,row,col,type);
    }

    @Override
    public boolean isFirstFlight() {
        return true;
    }
}
