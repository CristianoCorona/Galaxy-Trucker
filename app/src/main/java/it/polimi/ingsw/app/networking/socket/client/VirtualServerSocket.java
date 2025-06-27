package it.polimi.ingsw.app.networking.socket.client;

import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.networking.VirtualServer;
import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;

public interface VirtualServerSocket extends VirtualServer {
    @Override
    void connect(VirtualClient Client, String nickname) throws IOException,IllegalNicknameExc;
    // Specification of the interface
    @Override
    void createGame(String gameType, String nickname, PlayerColor color) throws IOException, IllegalArgumentException, GameAlreadyStartedExc;

    @Override
    void joinGame(String nickname, PlayerColor color) throws IOException, NoMoreSpaceExc, InvalidStateExc;

    @Override
    void startGame() throws IOException, InvalidStateExc;

    //Assembling
    @Override
    void pickSecretComponent(PlayerColor color) throws IOException;
    @Override
    void pickSeenComponent(PlayerColor color, int idx) throws IOException;
    @Override
    void weldComponent(PlayerColor color, int x, int y, Orientation orientation) throws IOException, InvalidSpaceExc, HandEmptyExc, WrongItemExc;
    @Override
    void componentToSideboard(PlayerColor color) throws IOException,HandEmptyExc, NoMoreSpaceExc, WrongItemExc, InvalidStateExc;
    @Override
    void componentFromSideboard(PlayerColor color, int index) throws IOException, EmptyExc, HandFullExc, AlreadyFinishedExc;
    @Override
    void discartComponent(PlayerColor color) throws IOException, HandEmptyExc, WrongItemExc;
    @Override
    void flipHourglass(PlayerColor color) throws IOException, CannotFlipHourglassExc;
    @Override
    void scryDeck(PlayerColor color, int index) throws IOException, HandFullExc, DeckAlreadyTakenExc, AlreadyFinishedExc;
    @Override
    void stopScrying(PlayerColor color) throws IOException, HandEmptyExc, WrongItemExc;
    @Override
    void placeRocket(PlayerColor color, int position) throws IOException, HandFullExc, AlreadyFinishedExc, InvalidSpaceExc;
    @Override
    void destroyComponent(PlayerColor color, int x, int y) throws IOException, EmptyExc, InvalidSpaceExc, AlreadyFinishedExc;
    @Override
    void addCrewmates(PlayerColor color, int row, int col, int type) throws IOException;
    @Override
    void drawCard(PlayerColor color) throws IOException;
    @Override
    void effect(PlayerColor color) throws IOException;
    @Override
    void improveCriterion(PlayerColor color, int row_bat, int col_bat, int row_comp, int col_comp) throws IOException;
    @Override
    void handleCrewChoice(PlayerColor color, int row, int col, int num) throws IOException;
    @Override
    void useBatteryForHit(PlayerColor color, boolean choice, int row, int col) throws IOException;
    @Override
    void handleGoodsChoiceTake(PlayerColor color, int index, int row, int col) throws IOException;
    @Override
    void handleGoodsChoiceLeave(PlayerColor color, int row, int col, int index) throws IOException;
    @Override
    void handlePlanetChoice(PlayerColor color, int idx) throws IOException;
    @Override
    void handleChoice(PlayerColor color, boolean choice, int row_bat, int col_bat, int row_comp, int col_comp, int num) throws IOException;
}
