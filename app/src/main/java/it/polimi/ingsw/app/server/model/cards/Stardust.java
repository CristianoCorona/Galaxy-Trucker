package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;
import it.polimi.ingsw.app.server.model.player.Player;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.LinkedList;
import java.util.stream.Collectors;

public class Stardust extends Card{

    private int count;
    private Player currentPlayer;

    public Stardust(String name, Game game, Context context, int level, int lostDays, int rewardCredits, int lostThings) {
        super(name, game, context, level, lostDays, rewardCredits, lostThings);
        count=0;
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

        for(Ship s: players){
            n=s.countExposedConnectors();//todo;don't know where the method will be
            game.getFlightboard().moveBackwards(s.getRocket(),n); //todo
        }
    }

    @Override
    public void handleDecision(PlayerColor color, boolean choice, int row_battery, int col_battery, int row_target, int col_target) {

    }

    @Override
    public void setUp() {
        try{
            currentPlayer=game.getActivePlayers(count);
        }
        catch (IndexOutOfBoundsException e){ //active players are finished
            context.setCurrentContextType(ContextType.END);
            effect();
        }
    }
}
