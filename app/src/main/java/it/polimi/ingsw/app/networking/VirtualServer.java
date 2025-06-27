package it.polimi.ingsw.app.networking;

import it.polimi.ingsw.app.networking.rmi.client.RmiClient;
import it.polimi.ingsw.app.networking.rmi.server.VirtualClientRmi;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;

public interface VirtualServer {
    // Common Model functions RMI and Socket
    void connect(VirtualClient Client, String nickname) throws IOException;
    void createGame(String gameType, String nickname, PlayerColor color) throws IOException;
    void joinGame(String nickname, PlayerColor color) throws IOException;
    void startGame() throws IOException;
    //Assembling
    void pickSecretComponent(PlayerColor color) throws IOException;
    void pickSeenComponent(PlayerColor color, int idx) throws IOException;
    void weldComponent(PlayerColor color, int x, int y, Orientation orientation) throws IOException;
    void componentToSideboard(PlayerColor color) throws IOException;
    void componentFromSideboard(PlayerColor color, int index) throws IOException;
    void discartComponent(PlayerColor color) throws IOException;
    void flipHourglass(PlayerColor color) throws IOException;
    void scryDeck(PlayerColor color, int index) throws IOException;
    void stopScrying(PlayerColor color) throws IOException;
    void placeRocket(PlayerColor color, int position) throws IOException;
    //Validation
    void destroyComponent(PlayerColor color, int x, int y) throws IOException;
    //PreparingFlight
    void addCrewmates(PlayerColor color, int row, int col, int type) throws IOException;
    //Flight
    void drawCard(PlayerColor color) throws IOException;
    //ResolvingCard
    void effect(PlayerColor color) throws IOException;
    void improveCriterion(PlayerColor color, int row_bat, int col_bat, int row_comp, int col_comp) throws IOException;
    void handleCrewChoice(PlayerColor color, int row, int col, int num) throws IOException;
    void useBatteryForHit(PlayerColor color, boolean choice, int row, int col) throws IOException;
    void handleGoodsChoiceTake(PlayerColor color, int index, int row, int col) throws IOException;
    void handleGoodsChoiceLeave(PlayerColor color, int row, int col, int index) throws IOException;
    void handlePlanetChoice(PlayerColor color, int idx) throws IOException;
    void handleChoice(PlayerColor color, boolean choice, int row_bat, int col_bat, int row_comp, int col_comp, int num) throws IOException; //generic to leverage visitor
}
