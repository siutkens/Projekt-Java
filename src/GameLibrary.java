
import java.util.*;

public class GameLibrary {

    public boolean gameMenu(GameScore scores, Player[] players, int activePlayer) {
        boolean resetAndStartNewGame = false;
        Scanner scan = new Scanner(System.in);
        GameLibrary games = new GameLibrary();
        int userinput = -1;
        while (userinput != 0) {
            System.out.print("MENU (active player: " + players[activePlayer].ShowNickname() + "):\n" +
                    "1. Play game \"Guess the number\"\n" +
                    "2. Play game \"Computer guess the number\"\n" +
                    "3. Play game \"You vs computer, guess the number\"\n" +
                    "4. Play game \"Multiplayer, guess the number\"\n" +
                    "7. Show score table\n" +
                    "8. Switch user\n" +
                    "9. Remove your account\n" +
                    "0. Exit\n");

            try {
                userinput = scan.nextInt();
            } catch (Exception e) {
                System.out.println("Please pick from available options\n");
                continue;
            }

            // choose difficulty level
            int LowEnd = 0;
            int HighEnd = 100;
            boolean validation = true;
            int DifficultyLevel = 1;
            if(userinput > 0 && userinput < 5) {
                System.out.print("Choose difficulty level:\n" +
                        "1. Easy\n" +
                        "2. Normal\n" +
                        "3. Hard\n" +
                        "4. Advanced\n");

                try {
                    DifficultyLevel = scan.nextInt();
                } catch (Exception e) {
                    System.out.println("Default level: Easy\n");
                    validation = false;
                }
                if(validation) {
                    switch (DifficultyLevel) {
                        case 1:
                            break;
                        case 2:
                            HighEnd = 10000;
                            break;
                        case 3:
                            HighEnd = 1000000;
                            break;
                        case 4:
                            boolean success = false;
                            while(!success) {
                                System.out.println("Type lower limit:");
                                try {
                                    LowEnd = scan.nextInt();
                                } catch (Exception e) {
                                    System.out.println("Please type a number\n");
                                    continue;
                                }
                                System.out.println("Type higher limit:");
                                try {
                                    HighEnd = scan.nextInt();
                                } catch (Exception e) {
                                    System.out.println("Please type a number\n");
                                    continue;
                                }
                                success = true;
                            }
                            break;
                        default:
                            System.out.println("Default level: Easy\n");
                            break;
                    }
                }
            }
            Random random = new Random();

            // menu switch
            switch (userinput) {
                case 1:
                    int points = GameSinglePlayer(LowEnd, HighEnd, random, players[activePlayer]);
                    scores.updateScore(players[activePlayer].ShowNickname(), points, DifficultyLevel);
                    break;
                case 2:
                    int BotPoints = GameSinglePlayer(LowEnd, HighEnd, random, players[players.length-1]);
                    scores.updateScore("bot", BotPoints, DifficultyLevel);
                    break;
                case 3:
                    Map<String, Boolean> results_duel = new HashMap<>(Map.of(players[activePlayer].ShowNickname(), false, "bot", false));
                    Player[] gamePlayers = {players[activePlayer], players[players.length-1]};
                    results_duel = games.MultiplayerGuessTheNumber(LowEnd, HighEnd, gamePlayers, results_duel, random);
                    scores.updateTournament(true, DifficultyLevel, results_duel);
                    break;
                case 4:
                    Map<String, Boolean> results_multi = new HashMap<>();
                    for (Player player : players) results_multi.put(player.ShowNickname(), false);
                    results_multi = games.MultiplayerGuessTheNumber(LowEnd, HighEnd, players, results_multi, random);
                    scores.updateTournament(false, DifficultyLevel, results_multi);
                    break;
                case 7:
                    scores.showScores();
                    break;
                case 8:
                    // switch to other user
                    int playerSwitch;
                    boolean switchCompleted = false;
                    while (!switchCompleted) {
                        System.out.println("Pick another player: ");
                        for(int i=0; i<players.length; i++) {
                            System.out.println(i + ". " + players[i].ShowNickname());
                        }
                        try {
                            playerSwitch = scan.nextInt();
                        } catch (Exception e) {
                            System.out.println("Please pick from available options\n");
                            continue;
                        }
                        if(playerSwitch >= 0 && playerSwitch < players.length) {
                            activePlayer = playerSwitch;
                            System.out.println("Switched to player " + players[activePlayer].ShowNickname());
                            switchCompleted = true;
                        } else System.out.println("Please try again");
                    }
                    break;
                case 9:
                    scores.deletePlayer(players[activePlayer].ShowNickname());
                    players = new Player[0];
                    resetAndStartNewGame = true;
                    userinput = 0;
                    break;
                case 0:
                    System.out.print("See you soon! :)");
                    break;
                default:
                    break;
            }
        }
        return resetAndStartNewGame;
    }





    public int GameSinglePlayer (int minNumber, int maxNumber, Random random, Player player) {
        //
        int systemnumber = player.pickNumber(minNumber, maxNumber, random);
        int[] limits;
        int counter = 0;
        boolean finished = false;

        do {
            limits = player.guessNumber(systemnumber, minNumber, maxNumber, random);
            if(limits[0] == limits[1] && limits[0] == systemnumber) finished = true;
            counter++;
        } while (!finished);

        System.out.println(java.text.MessageFormat.format("{0} has finished the game in {1} moves", player.ShowNickname(), counter));
        return counter;
    }




    public Map<String, Boolean> MultiplayerGuessTheNumber (int minNumber, int maxNumber, Player[] gamePlayers, Map<String, Boolean> players, Random random) {
        int systemnumber = gamePlayers[0].pickNumber(minNumber, maxNumber, random);

        // toss a coin - 50/50 chance
        System.out.println("Tossing a coin...");
        int toss = random.nextInt(gamePlayers.length-1);
        System.out.println(java.text.MessageFormat.format("Player {0} is first", gamePlayers[toss].ShowNickname()));

        // guessing the number
        boolean finished = false;
        int[] bot_limits = {minNumber, maxNumber};
        int[] limits;
        int turns = -1;
        int winner = -1;
        do {
            for(int i=toss; i<gamePlayers.length; i++) {
                if(i==toss) turns++;
                System.out.println("\nPlayer " + gamePlayers[i].ShowNickname() + "turn:");
                if(gamePlayers[i].IAmBot) limits = gamePlayers[i].guessNumber(systemnumber, bot_limits[0], bot_limits[1], random);
                else limits = gamePlayers[i].guessNumber(systemnumber, minNumber, maxNumber, random);
                if(limits[0] == limits[1] && limits[0] == systemnumber) {
                    finished = true;
                    winner = i;
                    break;
                } else {
                    if(limits[0] > bot_limits[0]) bot_limits[0] = limits[0];
                    if(limits[1] < bot_limits[1]) bot_limits[1] = limits[1];
                }
            }
        } while (!finished);

        System.out.println(java.text.MessageFormat.format("{0} has won the game in {1} moves", gamePlayers[winner].ShowNickname(), turns));
        for(String key : players.keySet()) {
            if(key.equals(gamePlayers[winner].ShowNickname())) {
                players.put(key, true);
                break;
            }
        }
        return players;
    }
}
