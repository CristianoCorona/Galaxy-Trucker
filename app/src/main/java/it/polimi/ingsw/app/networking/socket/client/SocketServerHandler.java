package it.polimi.ingsw.app.networking.socket.client;

import it.polimi.ingsw.app.networking.DTOContext;
import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class SocketServerHandler implements VirtualServerSocket{
    final SocketClient client;
    final BufferedReader input;
    final PrintWriter output;

    public SocketServerHandler(SocketClient client, BufferedReader input, BufferedWriter output) {
        this.client = client;
        this.input = input;
        this.output = new PrintWriter(output);
    }

    // comunicazione dal server al client
    public void runVirtualServer() throws IOException {
        String line;
        ObjectMapper mapper = new ObjectMapper();
        while ((line = input.readLine()) != null) {
            JsonNode jsonNode = mapper.readTree(line);
            JsonNode methodNode = jsonNode.get("method");
            String method = methodNode.asText();

            JsonNode paramNode = jsonNode.get("params");
            ArrayList<String> params = new ArrayList<>();
            for (JsonNode param: paramNode) 
                params.add(param.asText());

            // common variables
            PlayerColor color;

            switch (method) {
                case "error":
                    client.reportError(params.get(0));
                    break;
                case "report_gamecreation":
                    color = PlayerColor.values()[Integer.parseInt(params.get(2))];
                    client.reportGameCreationSuccessfull(params.get(0), params.get(1), color);
                    break;
                case "report_joinedlobby":
                    Map<String, PlayerColor> players = mapper.convertValue(
                            paramNode.get(0),
                            new TypeReference<Map<String, PlayerColor>>() {}
                            );
                    client.reportJoinedLobby(players);
                    break;
                case "report_rejoin":
                    client.reportRejoinedLobby(params.get(0));
                    break;
                case "report_updateState":
                    client.updateState(State.values()[Integer.parseInt(params.get(0))]); 
                    break;
                case "init_scry":
                    List<List<String>> scrys = mapper.convertValue(
                            paramNode.get(0),
                            new TypeReference<List<List<String>>>() {}
                    );
                    client.initScryDecks(scrys);
                    break;
                case "report_pickedComponent":
                    client.reportPickedComponent(Integer.parseInt(params.get(0)), Orientation.values()[Integer.parseInt(params.get(1))]);
                    break;
                case "update_component":
                    color = PlayerColor.values()[Integer.parseInt(params.get(0))];
                    client.updateComponent(color, Integer.parseInt(params.get(1)), Integer.parseInt(params.get(2)), Integer.parseInt(params.get(3)), Orientation.values()[Integer.parseInt(params.get(4))]);
                    break;
                case "report_toSideboard":
                    client.reportInsertionToSideboard(Integer.parseInt(params.get(0)));
                    break;
                case "report_fromSideboard":
                    client.reportPickedFromSideboard(Integer.parseInt(params.get(0)), Integer.parseInt(params.get(1)));
                    break;
                case "report_discart":
                    color = PlayerColor.values()[Integer.parseInt(params.get(1))];
                    client.reportDiscart(Integer.parseInt(params.get(0)), color);
                    break;
                case "report_hourglass_flipped":
                    color = PlayerColor.values()[Integer.parseInt(params.get(0))];
                    client.reportHourglassFlipped(color, Integer.parseInt(params.get(1)));
                    break;
                case "report_deckTaken":
                    color = PlayerColor.values()[Integer.parseInt(params.get(0))];
                    client.reportDeckTaken(color, Integer.parseInt(params.get(1)));
                    break;
                case "report_deckAvailable":
                    color = PlayerColor.values()[Integer.parseInt(params.get(0))];
                    client.reportDeckAvailable(color, Integer.parseInt(params.get(1)));
                    break;
                case "report_placedRocket":
                    color = PlayerColor.values()[Integer.parseInt(params.get(0))];
                    client.reportPlayerPlacedRocket(color, Integer.parseInt(params.get(1)));
                    break;
                case "report_valid_ship":
                    Map<PlayerColor, Boolean> valid = mapper.convertValue(
                            paramNode.get(0),
                            new TypeReference<Map<PlayerColor, Boolean>>() {}
                            );
                    client.reportValidShips(valid);
                    break;
                case "fill_with_humans":
                    client.fillWithHumans();
                    break;
                case "update_primary_info":
                    color = PlayerColor.values()[Integer.parseInt(params.get(0))];
                    client.updatePrimaryInfo(color,Integer.parseInt(params.get(1)),Integer.parseInt(params.get(2)),Integer.parseInt(params.get(3)));
                    break;
                case "update_unit_removed":
                    color = PlayerColor.values()[Integer.parseInt(params.get(0))];
                    client.updateUnitRemoved(color,Integer.parseInt(params.get(1)),Integer.parseInt(params.get(2)),Integer.parseInt(params.get(3)));
                    break;
                case "update_context":
                    DTOContext dto = mapper.treeToValue(paramNode.get(0), DTOContext.class);
                    client.updateContext(dto);
                    break;
                case "report_basic_criterion":
                    HashMap<PlayerColor, Integer> criterionResult = mapper.convertValue(
                            paramNode.get(0),
                            new TypeReference<HashMap<PlayerColor, Integer>>() {}
                            );
                    client.reportBasicCriterion(criterionResult);
                    break;
                case "report_improvedCriterion":
                    color = PlayerColor.values()[Integer.parseInt(params.get(0))];
                    client.reportImprovedCriterion(color, Integer.parseInt(params.get(1)));
                    break;
                case "update_rocketPositions":
                    Map<PlayerColor,Integer[]> rocketPositions = mapper.convertValue(
                            paramNode.get(0),
                            new TypeReference<Map<PlayerColor,Integer[]>>() {}
                            );
                    client.updateRocketPositions(rocketPositions);
                    break;
                case "update_credits":
                    Map<PlayerColor,Integer> credits = mapper.convertValue(
                            paramNode.get(0),
                            new TypeReference<Map<PlayerColor,Integer>>() {}
                            );
                    client.updateCredits(credits);
                    break;
                case "update_players":
                    List<PlayerColor> playersColors = mapper.convertValue(
                            paramNode.get(0),
                            new TypeReference<List<PlayerColor>>() {}
                            );
                    client.updatePlayers(playersColors);
                    break;
                case "update_hit_components":
                    Map<PlayerColor,Integer[]> hitComponents = mapper.convertValue(
                            paramNode.get(0),
                            new TypeReference<Map<PlayerColor, Integer[]>>() {}
                            );
                    client.updateHitComponents(hitComponents);
                    break;
                case "report_ship_safes":
                    Map<PlayerColor,Boolean> shipSafes = mapper.convertValue(
                            paramNode.get(0),
                            new TypeReference<Map<PlayerColor, Boolean>>() {}
                            );
                    client.reportShipSafe(shipSafes);
                    break;
                default : System.err.println("[INVALID MESSAGE]");
            }
        }
    }

    @Override
    public void connect(VirtualClient client, String nickname) throws IOException, IllegalNicknameExc {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "connect");
        // NON FARE SET PER ALTRE COSE PER FAVORE PER FAVORE NON LO FARE, RICORDATI PLS :(
        map.put("params", new Object[]{nickname});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void createGame(String gameType, String nickname, PlayerColor color) throws IOException, IllegalArgumentException, GameAlreadyStartedExc {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "create_game");
        map.put("params", new Object[]{gameType, nickname, color.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void joinGame(String nickname, PlayerColor color) throws IOException, NoMoreSpaceExc, InvalidStateExc {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "join_game");
        map.put("params", new Object[]{nickname, color.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void startGame() throws IOException, InvalidStateExc {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "start_game");
        map.put("params", new Object[]{});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    } 

    @Override
    public void pickSecretComponent(PlayerColor color) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "pick_component");
        map.put("params", new Object[]{color.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void pickSeenComponent(PlayerColor color, int idx) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "pick_seen_component");
        map.put("params", new Object[]{color.ordinal(), idx});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void weldComponent(PlayerColor color, int x, int y, Orientation orientation) throws IOException, InvalidSpaceExc, HandEmptyExc, WrongItemExc {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "weld_component");
        map.put("params", new Object[]{color.ordinal(), x, y, orientation.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void componentToSideboard(PlayerColor color) throws IOException, HandEmptyExc, NoMoreSpaceExc, WrongItemExc, InvalidStateExc {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "to_sideboard");
        map.put("params", new Object[]{color.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void componentFromSideboard(PlayerColor color, int index) throws IOException, EmptyExc, HandFullExc, AlreadyFinishedExc {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "from_sideboard");
        map.put("params", new Object[]{color.ordinal(), index});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
        
    }

    @Override
    public void discartComponent(PlayerColor color) throws IOException, HandEmptyExc, WrongItemExc {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "discart_component");
        map.put("params", new Object[]{color.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void flipHourglass(PlayerColor color) throws IOException, CannotFlipHourglassExc {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "flip_hourglass");
        map.put("params", new Object[]{color.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void scryDeck(PlayerColor color, int index) throws IOException, HandFullExc, DeckAlreadyTakenExc, AlreadyFinishedExc {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "scry_deck");
        map.put("params", new Object[]{color.ordinal(), index});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void stopScrying(PlayerColor color) throws IOException, HandEmptyExc, WrongItemExc {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "stop_scrying");
        map.put("params", new Object[]{color.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void placeRocket(PlayerColor color, int position) throws IOException, HandFullExc, AlreadyFinishedExc, InvalidSpaceExc {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "place_rocket");
        map.put("params", new Object[]{color.ordinal(), position});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void destroyComponent(PlayerColor color, int x, int y) throws IOException, EmptyExc, InvalidSpaceExc, AlreadyFinishedExc {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "destroy_component");
        map.put("params", new Object[]{color.ordinal(), x, y});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void addCrewmates(PlayerColor color, int row, int col, int type) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "add_crewmates");
        map.put("params", new Object[]{color.ordinal(), row, col, type});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void drawCard(PlayerColor color) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "draw_card");
        map.put("params", new Object[]{color.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void effect(PlayerColor color) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "effect");
        map.put("params", new Object[]{color.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void improveCriterion(PlayerColor color, int row_bat, int col_bat, int row_comp, int col_comp) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "improve_criterion");
        map.put("params", new Object[]{color.ordinal(),row_bat,col_bat,row_comp,col_comp});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void handleCrewChoice(PlayerColor color, int row, int col, int num) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "handle_crew_choice");
        map.put("params", new Object[]{color.ordinal(),row,col,num});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void handleGoodsChoiceTake(PlayerColor color, int index, int row, int col) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "handle_goods_choice_take");
        map.put("params", new Object[]{color.ordinal(),index,row, col});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void handleGoodsChoiceLeave(PlayerColor color, int row, int col, int index) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "handle_goods_choice_leave");
        map.put("params", new Object[]{color.ordinal(),index,row, col});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void useBatteryForHit(PlayerColor color, boolean choice, int row, int col) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "use_battery_hit");
        map.put("params", new Object[]{color.ordinal(),choice,row,col});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void handlePlanetChoice(PlayerColor color, int idx) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "handle_planet_choice");
        map.put("params", new Object[]{color.ordinal(),idx});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void handleChoice(PlayerColor color, boolean choice, int row_bat, int col_bat, int row_comp, int col_comp, int num) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "handle_choice");
        map.put("params", new Object[]{color.ordinal(),choice,row_bat,col_bat,row_comp,col_comp,num});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }
}
