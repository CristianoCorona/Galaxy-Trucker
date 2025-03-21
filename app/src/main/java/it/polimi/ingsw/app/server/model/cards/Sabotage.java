package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;

public class Sabotage extends Card{

    public Sabotage(String name, int level, int lostDays, int rewardCredits, int lostThings) {
        super(name, level, lostDays, rewardCredits, lostThings);
    }

    @Override
    public void effect(Game game) {
        int column;
        int row;
        MyBox target;

        Shipboard looser=game.getActivePlayers().stream()
                                    .min((s1,s2)->{ //sort by number of crewmates
                                        if(s1.countCrewmates()>s2.countCrewmates()) return 1;
                                        if(s1.countCrewmates()<s2.countCrewmates()) return -1;
                                        if(s1.countCrewmates()==s2.countCrewmates()) { //if there's a tie
                                            if(s1.getPosition()>s2.getPosition()) return -1; //sort by position (from last to first)
                                            if(s1.getPosition()<s2.getPosition) return 1;
                                            else return 0; //it shouldn't happen
                                        }
                                    })
                                    .get();
        //looser is the shipboad with less crewmates on board
        boolean sent = true;
        int count = 3;
        while(count > 0){
            column=looser.rollDices(); //todo; maybe it's a controller task (do we want the user to click a roll button?)
            row=looser.rollDices();

            try {
                target = looser.getMyBox(row, column); //todo; reimplement without MyBox
            }
            catch(InvalidSquareException e){ //out of the board
                count--;
                continue;
            }
            try{
                looser.destroyComponent(target); //todo; I don't know how it's implemented. Should I check here if the player lost?
                return; //todo: problem. If there's a choice up to the player in destroyComponenr, the model should stop. Should this part be relegated to the controller?
            }
            catch(EmptyException e){ //miss
                count--;
                continue;
            }
        }
        //the player was lucky and avoided every hit.
        return;
    }
}
