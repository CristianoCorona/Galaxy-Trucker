package it.polimi.ingsw.app.server.model.cards;

import it.polimi.ingsw.app.server.model.Game;


import java.util.List;

public class AbandonedStation extends Card {
   private final int requiredCrewmates;
   private final List <Good> goods;

   public AbandonedStation(String name, int level, int lostDays, int rewardCredits, int requiredCrewmates, List<Good> goods) {
       super(name, level, lostDays, rewardCredits);
       this.requiredCrewmates = requiredCrewmates;
       this.goods = goods;
   }



   public void effect(Game game) {
       game.getFlightBoard().setCurrCard();
       if(shipBoard.countCrew >= requiredCrewmates){
               shipBoard.addGood(goods);
               game.getFlightBoard().moveBackwards(shipBoard.getMyRocket(),getLostDays());
           }

       }

   }


}
