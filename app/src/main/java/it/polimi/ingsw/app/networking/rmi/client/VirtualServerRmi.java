package it.polimi.ingsw.app.networking.rmi.client;

import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.networking.VirtualServer;
import it.polimi.ingsw.app.server.exceptions.*;
import it.polimi.ingsw.app.server.model.components.Orientation;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.io.IOException;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualServerRmi extends Remote, VirtualServer {
    // Specification of the interface
    @Override
    void connect(VirtualClient client, String nickname) throws RemoteException,IllegalNicknameExc;

    @Override
    void createGame(String gameType, String nickname, PlayerColor color) throws RemoteException,IllegalArgumentException, GameAlreadyStartedExc;

    @Override
    void joinGame(String nickname, PlayerColor color) throws IOException, NoMoreSpaceExc, InvalidStateExc;

    @Override
    void startGame() throws RemoteException, InvalidStateExc;

    //Assembling
    @Override
    void pickSecretComponent(PlayerColor color) throws RemoteException;
    @Override
    void pickSeenComponent(PlayerColor color, int idx) throws RemoteException;
    @Override
    void weldComponent(PlayerColor color, int x, int y, Orientation orientation) throws RemoteException, InvalidSpaceExc, HandEmptyExc, WrongItemExc;
    @Override
    void componentToSideboard(PlayerColor color) throws RemoteException,HandEmptyExc, NoMoreSpaceExc, WrongItemExc, InvalidStateExc;
    @Override
    void componentFromSideboard(PlayerColor color, int index) throws RemoteException, EmptyExc, HandFullExc, AlreadyFinishedExc;
    @Override
    void discartComponent(PlayerColor color) throws RemoteException, HandEmptyExc, WrongItemExc;
    @Override
    void flipHourglass(PlayerColor color) throws RemoteException, CannotFlipHourglassExc;
    @Override
    void scryDeck(PlayerColor color, int index) throws RemoteException, HandFullExc, DeckAlreadyTakenExc, AlreadyFinishedExc;
    @Override
    void stopScrying(PlayerColor color) throws RemoteException, HandEmptyExc, WrongItemExc;
    @Override
    void placeRocket(PlayerColor color, int position) throws RemoteException, HandFullExc, AlreadyFinishedExc, InvalidSpaceExc;
    //Validation
    @Override
    void destroyComponent(PlayerColor color, int x, int y) throws RemoteException,EmptyExc, InvalidSpaceExc, AlreadyFinishedExc;
    //PreparingFlight
    @Override
    void addCrewmates(PlayerColor color, int row, int col, int type) throws RemoteException;
    //Flight
    @Override
    void drawCard(PlayerColor color) throws RemoteException;
    @Override
    void effect(PlayerColor color) throws RemoteException;
    @Override
    void improveCriterion(PlayerColor color, int row_bat, int col_bat, int row_comp, int col_comp) throws RemoteException;
    @Override
    void handleCrewChoice(PlayerColor color, int row, int col, int num) throws RemoteException;
    @Override
    void useBatteryForHit(PlayerColor color, boolean choice, int row, int col) throws RemoteException;
    @Override
    void handleGoodsChoiceTake(PlayerColor color, int index, int row, int col) throws RemoteException;
    @Override
    void handleGoodsChoiceLeave(PlayerColor color, int row, int col, int index) throws RemoteException;
    @Override
    void handlePlanetChoice(PlayerColor color, int idx) throws RemoteException;
    @Override
    void handleChoice(PlayerColor color, boolean choice, int row_bat, int col_bat, int row_comp, int col_comp, int num) throws RemoteException;
}
