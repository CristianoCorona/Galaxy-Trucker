package it.polimi.ingsw.app.networking.rmi;

import it.polimi.ingsw.app.networking.VirtualClient;
import it.polimi.ingsw.app.server.model.cards.ContextType;
import it.polimi.ingsw.app.server.model.game.Game;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

public class EffectUpdater {
    private final List<VirtualClient> clients; //TODO devono essere i client sia RMI che Socket
    private final Game game;
    private static final Queue<ContextType> happened = new ArrayDeque<>();


    public EffectUpdater(List<VirtualClient> clients,Game game) {
        this.clients = clients;
        this.game = game;
    }

    public static void enqueueContextType(ContextType contextType){
        happened.add(contextType);
    }

    public void updateEffect(){
        while(!happened.isEmpty()) {
            happened.poll().updateEffect(this);
        }
    }

    public void updateSetup(){ //TODO in teoria lavora solo sul context, già aggiornato di suo

    }
    public void updateShow(){

    }

    public void updateCriterion(){

    }

    public void updateAttack(){
        //aggiorna situazione delle shipSafe
    }

    public void updateChoice(){ //TODO aggiorna applicando l'effetto della scelta

    }

    public void updatePenalty(){ //TODO aggiorna applicando la penalità

    }

    public void updateReward(){ //TODO aggiorna dando la ricompensa

    }

    public void updateEnd(){ //TODO aggiorna con i giocatori che hanno perso

    }
}
