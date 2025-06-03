package it.polimi.ingsw.app.networking.socket;

import it.polimi.ingsw.app.client.ModelUpdater;
import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.networking.VirtualServer;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

public abstract class Client implements VirtualClient, VirtualServer {
    protected String nickname;
    protected PlayerColor myColor;
    protected ModelUpdater modelUpdater = new ModelUpdater();
    //protected View view = GUI/TUI (settata a costruttore chiamato nella classe Start leggendo da terminale) TODO
}
