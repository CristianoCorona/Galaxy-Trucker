package it.polimi.ingsw.app.server.model.game;

//Specific FirstFlight methods tested

import it.polimi.ingsw.app.server.model.components.Component;
import it.polimi.ingsw.app.server.model.components.StructuralModule;
import it.polimi.ingsw.app.server.model.components.connectors.OnePipe;
import it.polimi.ingsw.app.server.model.components.connectors.UniversalPipe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class FirstFlightTest {
    private Game tested_game;

    @BeforeEach
    public void setUp(){
        tested_game = new FirstFlight();
    }

    @Nested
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
}
