package it.polimi.ingsw.app.networking.socket.server;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import it.polimi.ingsw.app.networking.DTOContext;
import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.game.State;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

public interface VirtualClientSocket extends VirtualClient{
    @Override
    void reportGameCreationSuccessfull(String gameType,  String host, PlayerColor hostColor)throws IOException;
    @Override
    void reportJoinedLobby(Map<String,PlayerColor> players)throws IOException;
    @Override
    void reportError(String error_message) throws IOException;
    @Override
    void reportRejoinedLobby(String nickname) throws IOException;
    @Override
    void updateState(State newState) throws IOException;
    @Override
    void initScryDecks(List<List<String>> scryDecks) throws IOException;

    //assembling
    @Override
    void reportPickedComponent(int component_id, Orientation orientation) throws IOException;
    @Override
    void updateComponent(PlayerColor color, int componentID, int x, int y, Orientation orientation) throws IOException;
    @Override
    void reportInsertionToSideboard(int index) throws IOException;
    @Override
    void reportPickedFromSideboard(int component_id, int index) throws IOException;
    @Override
    void reportDiscart(int component_id, PlayerColor color) throws IOException;
    @Override
    void reportHourglassFlipped(PlayerColor color, int remainingFlips) throws IOException;
    @Override
    void reportDeckTaken(PlayerColor color, int index) throws IOException;
    @Override
    void reportDeckAvailable(PlayerColor color, int index) throws IOException;
    @Override
    void reportPlayerPlacedRocket(PlayerColor color, int position) throws IOException;
    // Validation
    @Override
    void reportValidShips(Map<PlayerColor, Boolean> valid) throws IOException;
    @Override
    void fillWithHumans() throws IOException;
    //PreparingFlight
    @Override
    void updatePrimaryInfo(PlayerColor color, int row, int col, int type) throws IOException;
    @Override
    void updateUnitRemoved(PlayerColor color, int row, int col, int num) throws IOException;
    // Flight
    @Override
    void updateContext(DTOContext context) throws IOException;
    // Cards
    @Override
    void reportBasicCriterion(Map<PlayerColor, Integer> criterionResult) throws IOException;
    @Override
    void reportImprovedCriterion(PlayerColor color, int result) throws IOException;
    @Override
    void updateRocketPositions(Map<PlayerColor, Integer[]> rocketPositions) throws IOException;
    @Override
    void updateCredits(Map<PlayerColor, Integer> credits) throws IOException;
    @Override
    void updatePlayers(List<PlayerColor> players) throws IOException;
    @Override
    void updateHitComponents(Map<PlayerColor, Integer[]> hitComponents) throws IOException;
    @Override
    void reportShipSafe(Map<PlayerColor, Boolean> shipSafes) throws IOException;
}
