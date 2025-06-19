package it.polimi.ingsw.app.server.model.player;

import java.io.Serializable;

public enum PlayerColor implements Serializable {
    RED{
        @Override
        public String toString(){
            return "red";
        }
    }, GREEN{
        @Override
        public String toString(){
            return "green";
        }
    }, BLUE{
        @Override
        public String toString(){
            return "blue";
        }
    }, YELLOW{
        @Override
        public String toString(){
            return "yellow";
        }
    };
}
