package it.polimi.ingsw.app.networking.rmi;

import it.polimi.ingsw.app.networking.VirtualClient;

import java.util.ArrayList;
import java.util.List;

public class EffectUpdater {
    List<VirtualClient> clients = new ArrayList<>(); //TODO devono essere i client sia RMI che Socket

    public EffectUpdater(List<VirtualClient> clients) {
        this.clients = clients;
    }
}
