package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface VirtualClient {
    // Common View functions RMI and Socket
    void reportGameCreationSuccessfull(String gameType,  String host, PlayerColor hostColor)throws IOException;
    void reportJoinedLobby(Map<String,PlayerColor> players)throws IOException;
    void reportError(String error_message) throws IOException;
    void reportRejoinedLobby(String nickname) throws IOException;


    void updateState(State newState) throws IOException;
    void initScryDecks(List<List<String>> scryDecks) throws IOException;
    //assembling
    void reportPickedComponent(int component_id, Orientation orientation) throws IOException;
    void updateComponent(PlayerColor color, int componentID, int x, int y, Orientation orientation) throws IOException;
    void reportInsertionToSideboard(int index) throws IOException; 
    void reportPickedFromSideboard(int component_id, int index) throws IOException;
    void reportDiscart(int component_id, PlayerColor color) throws IOException;
    void reportHourglassFlipped(PlayerColor color, int remainingFlips) throws IOException;
    void reportDeckTaken(PlayerColor color, int index) throws IOException;
    void reportDeckAvailable(PlayerColor color, int index) throws IOException;
    void reportPlayerPlacedRocket(PlayerColor color, int position) throws IOException;

    //Validation
    void reportValidShips(Map<PlayerColor,Boolean> valid) throws IOException;
    void fillWithHumans() throws IOException;

    //PreparingFlight
    void updatePrimaryInfo(PlayerColor color, int row, int col, int type) throws IOException;
    void updateUnitRemoved(PlayerColor color, int row, int col, int num) throws IOException;

    //Flight
    void updateContext(DTOContext context) throws IOException;

    //Cards
    void reportBasicCriterion(Map<PlayerColor, Integer> criterionResult) throws IOException;
    void reportImprovedCriterion(PlayerColor color, int result) throws IOException;
    void updateRocketPositions(Map<PlayerColor,Integer[]> rocketPositions) throws IOException; //[rocket_pos, player_pos]
    void updateCredits(Map<PlayerColor,Integer> credits) throws IOException;
    void updatePlayers(List<PlayerColor> players) throws IOException;
    void updateHitComponents(Map<PlayerColor,Integer[]> hitComponents) throws IOException;
    void reportShipSafe(Map<PlayerColor,Boolean> shipSafes) throws IOException;
}
