package it.polimi.ingsw.app.client.TUI.states;

import it.polimi.ingsw.app.client.LightModel.game.LightGame;
import it.polimi.ingsw.app.client.LightModel.player.LightPlayer;
import it.polimi.ingsw.app.client.TUI.core.TUIState;
import it.polimi.ingsw.app.client.TUI.utils.TerminalHelper;
import it.polimi.ingsw.app.client.View;
import it.polimi.ingsw.app.networking.Client;
import it.polimi.ingsw.app.networking.VirtualServer;
import it.polimi.ingsw.app.server.model.player.PlayerColor;

import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static java.lang.Integer.parseInt;

public class Login extends TUIState {
    private final Scanner scanner = new Scanner(System.in);
    private String nickname = "";
    private PlayerColor color = null;
    private boolean ready_to_start = false;
    private final Set<String> colors = Set.of("red,green,blue,yellow");
    private boolean createGame = false;
    private boolean first_flight ;
    private boolean done=false;
    private ExecutorService listening = Executors.newSingleThreadExecutor();

    public Login(Client client) {
        super(client);
    }

    private void listenHost (){
        listening.submit(()->{
            while (!Thread.currentThread().isInterrupted()) {
                if (scanner.next().equals("go")) {
                    try {
                        client.startGame();
                        return;
                    } catch (Exception e) {
                        e.printStackTrace(); //TODO capire come gestire
                    }
                } else System.err.println("Invalid input");
            }
        });
    }

    @Override
    public void render() {
        clearScreen();
        printBanner("GALAXY TRUCKER");
        System.out.println("                                       _,'/\n" +
                "                                  _.-''._:\n" +
                "                          ,-:`-.-'    .:.|\n" +
                "                         ;-.''       .::.|\n" +
                "          _..------.._  / (:.       .:::.|\n" +
                "       ,'.   .. . .  .`/  : :.     .::::.|\n" +
                "     ,'. .    .  .   ./    \\ ::. .::::::.|\n" +
                "   ,'. .  .    .   . /      `.,,::::::::.;\\\n" +
                "  /  .            . /       ,',';_::::::,:_:\n" +
                " / . .  .   .      /      ,',','::`--'':;._;\n" +
                ": .             . /     ,',',':::::::_:'_,'\n" +
                "|..  .   .   .   /    ,',','::::::_:'_,'\n" +
                "|.              /,-. /,',':::::_:'_,'\n" +
                "| ..    .    . /) /-:/,'::::_:',-'\n" +
                ": . .     .   // / ,'):::_:',' ;\n" +
                " \\ .   .     // /,' /,-.','  ./\n" +
                "  \\ . .  `::./,// ,'' ,'   . /\n" +
                "   `. .   . `;;;,/_.'' . . ,'\n" +
                "    ,`. .   :;;' `:.  .  ,'\n" +
                "   /   `-._,'  ..  ` _.-'\n" +
                "  (     _,'``------''     \n" +
                "   `--''");
        askNickname();
    }

    private void getInfo() {

        //color
        System.out.print(TerminalHelper.ANSI_CYAN + "2) Choose your color ((1) red, (2) green, (3) blue, (4) yellow):  ");
        do {
            System.out.print("> ");
            int colorIndex = parseInt(scanner.nextLine(),1,4);
            if (colorIndex > 0 && colorIndex <= 4) {
                color = PlayerColor.values()[colorIndex-1];
            } else
                System.err.println("Invalid color index");
        }
        while (color == null);

        //join or create
        System.out.print(TerminalHelper.ANSI_CYAN +
                "3) (1) Join game    (2) Create game : " +
                TerminalHelper.ANSI_RESET);
        int choice;
        do {
            System.out.print("> ");
            choice = parseInt(scanner.nextLine(), 1, 2);
        } while (choice < 1 || choice > 2);
        createGame = (choice == 2);

        //if create -> first or intermediate flight?
        if (createGame) {
            System.out.println(TerminalHelper.ANSI_CYAN +
                    "4) Mode: (1) FirstFlight   (2) IntermediateFlight : " +
                    TerminalHelper.ANSI_RESET);
            int mode;
            do {
                System.out.print("> ");
                mode = parseInt(scanner.nextLine(), 1, 2);
            } while (mode < 1 || mode > 2);
            first_flight = (mode == 1);

        }
        done = true;
        handleInput("");
        //instruction
        /*TerminalHelper.moveCursor(x0,y0+boxH-1);
        System.out.println("↑↓ Navigate   Enter Confirm   (colors: red,green,blue,yellow)");*/
    }

    private void askNickname(){
        System.out.print(TerminalHelper.ANSI_CYAN + "1) Enter your nickname: " + TerminalHelper.ANSI_RESET);
        try{
            System.out.print("> ");
            nickname = scanner.nextLine().trim();
            client.connect(client,nickname);
            getInfo();
        } catch(Exception e){
            System.err.println(e.getMessage());
            askNickname();
        }
    }

    //helper
    private boolean validate() {
        return !nickname.isEmpty()
                && nickname.length()<=15
                && colors.contains(color.toString());
    }

    //helper
    private int askNumber(int min, int max) {
        int value = -1;
        while (value < min || value > max) {
            System.out.print("> ");
            try {
                value = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException ignored) {}
        }
        return value;
    }

    //helper
    private int parseInt(String s, int min, int max) {
        try {
            int v = Integer.parseInt(s.trim());
            return (v >= min && v <= max) ? v : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @Override
    public void handleInput(String input) {
        if (!done) return;
       try {
            if (createGame) {
                if(first_flight)
                    client.createGame("FirstFlight",nickname, color);
                else client.createGame("IntermediateFlight",nickname,color);
            } else {
                client.joinGame(nickname, color);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public void display() {
        clearScreen();
        if (createGame) {
            System.out.println(TerminalHelper.ANSI_CYAN +
                    "Game successfully created by " + nickname + "!" +
                    TerminalHelper.ANSI_RESET);
            createGame = false;
            //Solo l'host può iniziare la partita
            System.out.println(TerminalHelper.ANSI_MAGENTA +
                    "Waiting for players to connect. Type 'go' and press enter when you are ready to start the game!" +
                    TerminalHelper.ANSI_RESET);
            System.out.print("> ");
            ready_to_start = true;
            listenHost();
        } else { //Stato della lobby
                System.out.println(TerminalHelper.ANSI_CYAN +
                        "GameType: " + model.getGameType() +
                        TerminalHelper.ANSI_RESET);
                System.out.println(TerminalHelper.ANSI_CYAN +
                        "Players:  " +
                        TerminalHelper.ANSI_RESET);
                for (LightPlayer p : model.getGame().getActive_players()) {
                    System.out.println(TerminalHelper.ANSI_CYAN +
                           "> " + p.getNickname() +
                            TerminalHelper.ANSI_RESET);
                }
            if (model.getHost().equals(nickname)) { //per l'host
                System.out.println(TerminalHelper.ANSI_MAGENTA +
                        "Waiting for players to connect. Type 'go' and press enter when you are ready to start the game!" +
                        TerminalHelper.ANSI_RESET);
            }
            else{ //per gli altri giocatori
                System.out.println(TerminalHelper.ANSI_MAGENTA +
                        model.getHost() + " will start the game as soon as everyone's ready!" +
                        TerminalHelper.ANSI_RESET);
            }
        }
    }

    @Override
    public void displayException(Exception e) {
        System.out.println(TerminalHelper.ANSI_RED +
                "Error: " + e.getMessage() +
                TerminalHelper.ANSI_RESET);
        if(!ready_to_start){
            System.out.println("Press Enter to retry...");
            scanner.nextLine();
            clearScreen();
            done = false;
            getInfo();
        }
        else{
            System.out.println(TerminalHelper.ANSI_MAGENTA +
                    "Waiting for players to connect. Type 'go' and press enter when you are ready to start the game\n" +
                    TerminalHelper.ANSI_RESET);
            System.out.print("> ");
            listenHost();
        }
    }

    @Override
    public TUIState getNextState() {
        return new Assembling(model,color,client);
    }
}
