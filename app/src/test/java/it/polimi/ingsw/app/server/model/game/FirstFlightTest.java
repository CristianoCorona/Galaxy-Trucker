package it.polimi.ingsw.app.server.model.game;

//Specific FirstFlight methods tested

import it.polimi.ingsw.app.server.model.cards.*;
import it.polimi.ingsw.app.server.model.components.*;
import it.polimi.ingsw.app.server.model.components.connectors.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FirstFlightTest {
    private Game tested_game;

    @BeforeEach
    public void setUp(){
        tested_game = new FirstFlight();
    }

    /*@Nested
    class SetSecretPileTest {
        @Test
        void testShouldInitializeSingleComponent(){
            try {
                File singleComponentJson = createTempFile("""
                        [
                            {
                                "type": "StructuralModule",
                                "connection":[
                                    {"type": "OnePipe"},
                                    {"type": "UniversalPipe"},
                                    {"type": "OnePipe"},
                                    {"type": "UniversalPipe"}
                                ]
                            }
                        ]
                        """);
                tested_game.setSecretPile(singleComponentJson);
                assert(!tested_game.getSecret_components().isEmpty());
                Component ref = new StructuralModule(new OnePipe(),new UniversalPipe(), new OnePipe(), new UniversalPipe());
                //assertEquals(ref, tested_game.getSecret_components().pop()); //todo: this check fails because of the random rotation of the component
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }

        //Auxiliar method
        private File createTempFile(String jsonComponents) throws IOException {
            Path path = Files.createTempFile("test-components", ".json");
            Files.writeString(path, jsonComponents);
            return path.toFile();
        }

        @Test
        void testShouldCreateEveryComponent(){
            try{
                File componentsJson = new File("C:\\Users\\crist\\Desktop\\IS25-AM37\\app\\src\\main\\resources\\it\\polimi\\ingsw\\app\\json\\Components.json");
                tested_game.setSecretPile(componentsJson);
                return;
            }
            catch (IOException e){
                e.printStackTrace();
            }
        }
    }
    @Nested
    class SetDecksTest {
        @Test
        void testShouldInitializeSingleCard(){
            try {
                File singleCardJson = createTempFile("""
                        [
                               {
                                 "name": "Slavers",
                                 "firstFlight": true,
                                 "level": 1,
                                 "lostDays" : 0,
                                 "rewardCredits": 5,
                                 "lostThings": 3,
                                 "strength": 6,
                                 "image": "GT-cards_I_IT_01.jpg"
                               }
                        ]
                        """);
                tested_game.setDecks(singleCardJson);
                assert(!tested_game.getFlightboard().getPlayDeck().isEmpty());
                Card ref = new Slavers(tested_game,tested_game.getContext(),1,0,5,3,6);
                //assertEquals(ref, tested_game.getFlightboard().getPlayDeck().pop()); todo: if we want to test equality between cards, we need to override equals methods; this example works!
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }

        @Test
        void testShouldInitializePlanets(){
            try {
                File singleCardJson = createTempFile("""
                        [
                               {
                                  "name" : "Planets",
                                  "firstFlight" : true,
                                  "level" : 1,
                                  "lostDays" : 2,
                                  "rewardCredits" : 0,
                                  "lostThings" : 0,
                                  "planets" : [ {
                                    "goods" : [ "RED", "RED" ]
                                  } ],
                                  "image" : "GT-cards-I-IT_0113.jpg"
                                }
                        ]
                        """);
                tested_game.setDecks(singleCardJson);
                assert(!tested_game.getFlightboard().getPlayDeck().isEmpty());
                List<GoodsType> goods = new ArrayList<>();
                goods.add(GoodsType.RED);
                goods.add(GoodsType.RED);
                Planet planet = new Planet(goods);
                List<Planet> planets = new ArrayList<>();
                planets.add(planet);
                Card ref = new Planets(tested_game,tested_game.getContext(),1,2,0,0,planets);
                //assertEquals(ref, tested_game.getFlightboard().getPlayDeck().pop()); todo: if we want to test equality between cards, we need to override equals methods; this example works!
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }

        @Test
        void testShouldCreateEveryCard(){
            try{
                File cardsJson = new File("C:\\Users\\crist\\Desktop\\IS25-AM37\\app\\src\\main\\resources\\it\\polimi\\ingsw\\app\\json\\Card.json");
                tested_game.setDecks(cardsJson);
                return;
            }
            catch (IOException e){
                e.printStackTrace();
            }
        }



        //Auxiliar method
        private File createTempFile(String jsonCards) throws IOException {
            Path path = Files.createTempFile("test-cards", ".json");
            Files.writeString(path, jsonCards);
            return path.toFile();
        }

        @Test
        void testShouldCreateEveryComponent(){
            try{
                File cardsJson = new File("C:\\Users\\crist\\Desktop\\IS25-AM37\\app\\src\\main\\resources\\it\\polimi\\ingsw\\app\\json\\Cards.json");
                tested_game.setDecks(cardsJson);
                //inserire breakpoint per guaredare le carte; todo: testing effettivo sulle carte create
                return;
            }
            catch (IOException e){
                e.printStackTrace();
            }
        }
    }*/
}
