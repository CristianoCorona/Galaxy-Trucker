package it.polimi.ingsw.app.networking.socket.server;

import it.polimi.ingsw.app.networking.socket.server.VirtualClientSocket;
import it.polimi.ingsw.app.server.controller.Controller;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;


public class SocketClientHandler implements VirtualClientSocket{
    final Controller controller;
    final SocketServer server;
    final BufferedReader input;
    final PrintWriter output;

    public SocketClientHandler(Controller controller, SocketServer server, BufferedReader input, PrintWriter output) {
        this.controller = controller;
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

             switch (method) {
                 case "set":
                     server.setNickName(this, params.get(0));
                     break;
                 case "create_game":
                     color = PlayerColor.values() [Integer.parseInt(params.get(2))];
                     server.createGame(params.get(0), params.get(1), color);
                     break;
                 case "join_game":
                     color = PlayerColor.values() [Integer.parseInt(params.get(1))];
                     server.joinGame(params.get(0), color);
                     break;
                 case "rejoin_game":
                     server.rejoinGame(params.get(0));
                     break;
                 case "start_game":
                     server.startGame();
                     break;

                 default : System.err.println("[INVALID MESSAGE]");
            }

        }
    }

    @Override
    public void askNickName() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "ask");
        map.put("param", new Object[]{});
        String json = mapper.writeValueAsString(map);
        output.println(json);
    }

    @Override
    public void reportSetNickNameSuccessfull(String nickname) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_nickname");
        map.put("param", new Object[]{nickname});
        String json = mapper.writeValueAsString(map);
        output.println(json);
    }

    @Override
    public void reportError(String error_message) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "error");
        map.put("param", new Object[]{error_message});
        String json = mapper.writeValueAsString(map);
        output.println(json);
    }

    @Override
    public void reportGameCreationSuccessfull(String gameType, String host, PlayerColor hostColor) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_gamecreation");
        map.put("param", new Object[]{gameType, host, hostColor});
        String json = mapper.writeValueAsString(map);
        output.println(json);
    }

    @Override
    public void reportJoinedLobby(String nickname, PlayerColor color) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_joinedlobby");
        map.put("param", new Object[]{nickname, color});
        String json = mapper.writeValueAsString(map);
        output.println(json);
    }

    @Override
    public void reportRejoinedLobby(String nickname) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_rejoin");
        map.put("param", new Object[]{nickname});
        String json = mapper.writeValueAsString(map);
        output.println(json);
    }

    @Override
    public void updateState(State newState) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        HashMap<String, Object> map = new HashMap<>();
        map.put("method", "report_updateState");
        map.put("param", new Object[]{newState.ordinal()});
        String json = mapper.writeValueAsString(map);
        output.println(json);
    } 
    
}
