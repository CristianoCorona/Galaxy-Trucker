package it.polimi.ingsw.app.networking.socket.server;

import it.polimi.ingsw.app.networking.DTOContext;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;


public class SocketClientHandler implements VirtualClientSocket{
    final SocketServer server;
    final BufferedReader input;
    final PrintWriter output;

    public SocketClientHandler(SocketServer server, BufferedReader input, PrintWriter output) {
        this.server = server;
        this.input = input;
        this.output = output;
    }

    public void runVirtualClient() throws IOException {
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
            Orientation orientation;

             switch (method) {
                 case "connect":
                     server.connect(this, params.get(0));
                     break;
                 case "create_game":
                     color = PlayerColor.values() [Integer.parseInt(params.get(2))];
                     server.createGame(params.get(0), params.get(1), color);
                     break;
                 case "join_game":
                     color = PlayerColor.values() [Integer.parseInt(params.get(1))];
                     server.joinGame(params.get(0), color);
                     break;
                 case "start_game":
                     server.startGame();
                     break;
                 case "pick_component":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.pickSecretComponent(color);
                     break;
                 case "pick_seen_component":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.pickSeenComponent(color, Integer.parseInt(params.get(1)));
                     break;
                 case "weld_component":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     orientation = Orientation.values()[Integer.parseInt(params.get(3))];
                     server.weldComponent(color, Integer.parseInt(params.get(1)), Integer.parseInt(params.get(2)), orientation);
                     break;
                 case "to_sideboard":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.componentToSideboard(color);
                     break;
                 case "from_sideboard":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.componentFromSideboard(color, Integer.parseInt(params.get(1)));
                     break;
                 case "discart_component":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.discartComponent(color);
                     break;
                 case "flip_hourglass":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.flipHourglass(color);
                     break;
                 case "scry_deck":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.scryDeck(color, Integer.parseInt(params.get(1)));
                     break;
                 case "stop_scrying":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.stopScrying(color);
                     break;
                 case "place_rocket":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.placeRocket(color, Integer.parseInt(params.get(1)));
                     break;
                 case "destroy_component":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.destroyComponent(color, Integer.parseInt(params.get(1)), Integer.parseInt(params.get(2)));
                     break;
                 case "add_crewmates":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.addCrewmates(color,Integer.parseInt(params.get(1)),Integer.parseInt(params.get(2)),Integer.parseInt(params.get(3)));
                     break;
                 case "draw_card":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.drawCard(color);
                     break;
                 case "effect":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.effect(color);
                     break;
                 case "improve_criterion":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     int row_bat = Integer.parseInt(params.get(1));
                     int col_bat = Integer.parseInt(params.get(2));
                     int row_comp = Integer.parseInt(params.get(3));
                     int col_comp = Integer.parseInt(params.get(4));
                     server.improveCriterion(color,row_bat,col_bat,row_comp,col_comp);
                     break;
                 case "handle_crew_choice":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     int row_cab = Integer.parseInt(params.get(1));
                     int col_cab = Integer.parseInt(params.get(2));
                     int num = Integer.parseInt(params.get(3));
                     server.handleCrewChoice(color,row_cab,col_cab,num);
                     break;
                 case "handle_goods_choice_take":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     int index = Integer.parseInt(params.get(1));
                     int row = Integer.parseInt(params.get(2));
                     int col = Integer.parseInt(params.get(3));
                     server.handleGoodsChoiceTake(color, index, row, col);
                     break;
                 case "handle_goods_choice_leave":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     index = Integer.parseInt(params.get(1));
                     row = Integer.parseInt(params.get(2));
                     col = Integer.parseInt(params.get(3));
                     server.handleGoodsChoiceLeave(color, index, row, col);
                     break;
                 case "use_battery_hit":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.useBatteryForHit(color,Boolean.parseBoolean(params.get(1)),Integer.parseInt(params.get(2)),Integer.parseInt(params.get(3)));
                     break;
                 case "handle_planet_choice":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.handlePlanetChoice(color,Integer.parseInt(params.get(1)));
                 case "handle_choice":
                     color = PlayerColor.values() [Integer.parseInt(params.get(0))];
                     server.handleChoice(color,Boolean.parseBoolean(params.get(1)),Integer.parseInt(params.get(2)),Integer.parseInt(params.get(3)),Integer.parseInt(params.get(4)),Integer.parseInt(params.get(5)),Integer.parseInt(params.get(6)));
                     break;
                 default : System.err.println("[INVALID MESSAGE]");
            }

        }
    }

    @Override
    public void reportError(String error_message) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "error");
        map.put("params", new Object[]{error_message});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void reportGameCreationSuccessfull(String gameType, String host, PlayerColor hostColor) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_gamecreation");
        map.put("params", new Object[]{gameType, host, hostColor.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void reportJoinedLobby(Map<String, PlayerColor> players) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_joinedlobby");
        map.put("params", new Object[]{players});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void reportRejoinedLobby(String nickname) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_rejoin");
        map.put("params", new Object[]{nickname});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void initScryDecks(List<List<String>> scryDecks) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "init_scry");
        map.put("params", new Object[]{scryDecks});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void updateState(State newState) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_updateState");
        map.put("params", new Object[]{newState.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    } 

    @Override
    public void reportPickedComponent(int component_id, Orientation orientation) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_pickedComponent");
        map.put("params", new Object[]{component_id, orientation.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }
    
    @Override
    public void updateComponent(PlayerColor color, int componentID, int x, int y, Orientation orientation) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "update_component");
        map.put("params", new Object[]{color.ordinal(), componentID, x, y, orientation.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void reportInsertionToSideboard(int index) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_toSideboard");
        map.put("params", new Object[]{index});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void reportPickedFromSideboard(int component_id, int index) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_fromSideboard");
        map.put("params", new Object[]{component_id, index});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void reportDiscart(int component_id, PlayerColor color) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_discart");
        map.put("params", new Object[]{component_id, color.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void reportHourglassFlipped(PlayerColor color, int remainingFlips) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_hourglass_flipped");
        map.put("params", new Object[]{color.ordinal(), remainingFlips});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    } 

    @Override
    public void reportDeckTaken(PlayerColor color, int index) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_deckTaken");
        map.put("params", new Object[]{color.ordinal(), index});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void reportDeckAvailable(PlayerColor color, int index) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_deckAvailable");
        map.put("params", new Object[]{color.ordinal(), index});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void reportPlayerPlacedRocket(PlayerColor color, int position) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_placedRocket");
        map.put("params", new Object[]{color.ordinal(), position});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void reportValidShips(Map<PlayerColor, Boolean> valid) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_valid_ship");
        map.put("params", new Object[]{valid});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void fillWithHumans() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "fill_with_humans");
        map.put("params", new Object[]{});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void updatePrimaryInfo(PlayerColor color, int row, int col, int type) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "update_primary_info");
        map.put("params", new Object[]{color.ordinal(), row, col, type});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void updateUnitRemoved(PlayerColor color, int row, int col, int num) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "update_unit_removed");
        map.put("params", new Object[]{color.ordinal(), row, col, num});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void updateContext(DTOContext dtoContext) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "update_context");
        map.put("params", new Object[]{dtoContext});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void reportBasicCriterion(Map<PlayerColor, Integer> criterionResult) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_basic_criterion");
        map.put("params", new Object[]{criterionResult});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void reportImprovedCriterion(PlayerColor color, int result) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_improvedCriterion");
        map.put("params", new Object[]{color.ordinal(), result});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void updateRocketPositions(Map<PlayerColor, Integer[]> rocketPositions) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "update_rocketPositions");
        map.put("params", new Object[]{rocketPositions});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void updateCredits(Map<PlayerColor, Integer> credits) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "update_credits");
        map.put("params", new Object[]{credits});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void updatePlayers(List<PlayerColor> players) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "update_players");
        map.put("params", new Object[]{players});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void updateHitComponents(Map<PlayerColor, Integer[]> hitComponents) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "update_hit_components");
        map.put("params", new Object[]{hitComponents});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }

    @Override
    public void reportShipSafe(Map<PlayerColor, Boolean> shipSafes) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_ship_safes");
        map.put("params", new Object[]{shipSafes});
        String json = mapper.writeValueAsString(map);
        output.println(json);
        output.flush();
    }
}
