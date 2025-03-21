package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

import java.util.LinkedList;
import java.util.stream.Collectors;

public class Stardust extends Card{

    public Stardust(String name, int level, int lostDays, int rewardCredits, int lostThings) {
        super(name, level, lostDays, rewardCredits, lostThings);
    }

    @Override
    public void effect(Game game) {
        int n;
        LinkedList<Shipboard> players= game.getActivePlayers().stream() //todo, might be implemented in a method
                                        .sorted((s1,s2)->{ //should create a list like (#4,#3,#2,#1)
                                            if(s1.getPosition()>s2.getPosition()) return -1;
                                            if(s1.getPosition()<s2.getPosition) return 1;
                                            else return 0; //it shouldn't happen
                                        })
                                        .collect(Collectors.toList());

        for(Shipboard s: players){
            n=p.countExposedConnectors();//todo;don't know where the method will be
            game.getFlightboard().moveBackwards(s.getRocket(),n); //todo
        }
    }
}
