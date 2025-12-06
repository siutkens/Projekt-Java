/**
 *
 * @author max
 */

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

public class Player extends Person{
    private String nickname;

    public Player(String name, String lastname, String nickname) {
        super(name, lastname);
        this.nickname = nickname;
    }

    public boolean gameMenu(GameScore scores) {
        boolean resetAndStartNewGame = false;
        Scanner scan = new Scanner(System.in);
        GameLibrary games = new GameLibrary();
        int userinput = -1;
        while (userinput != 0) {
            System.out.print("MENU:\n" +
                    "1. Play game \"Guess the number\"\n" +
                    "2. Play game \"Computer guess the number\"\n" +
                    "3. Play game \"You vs computer, guess the number\"\n" +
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
            if(userinput > 0 && userinput < 4) {
                DifficultyLevel = 1;
                System.out.print("Choose difficulty level:\n" +
                        "1. Easy\n" +
                        "2. Normal\n" +
                        "3. Hard\n");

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
                    int points = games.guessTheNumber(LowEnd, HighEnd, random);
                    scores.updateScore(this.nickname, points, DifficultyLevel);
                    break;
                case 2:
                    int BotPoints = games.pickTheNumber(LowEnd, HighEnd, random);
                    scores.updateScore("bot", BotPoints, DifficultyLevel);
                    break;
                case 3:
                    Map<String, Boolean> players = new HashMap<>(Map.of(nickname, false, "bot", false));
                    players = games.MultiplayerGuessTheNumber(LowEnd, HighEnd, players, random);
                    scores.updateTournament(DifficultyLevel, players);
                    break;
                case 7:
                    scores.showScores();
                    break;
                case 8:
                    // switch to other user
                    break;
                case 9:
                    scores.deletePlayer(this.nickname);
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

}
