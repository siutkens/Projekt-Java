
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

public class GameLibrary {

    public int computerPicksNumber (int minNumber, int maxNumber, Random random) {
        int systemnumber = random.nextInt((maxNumber - minNumber) + 1) + minNumber;
        return systemnumber;
    }



    public int playerPicksNumber(int minNumber, int maxNumber) {
        int playerPick = 0;
        Scanner scan = new Scanner(System.in);
        boolean incorrectValidation = true;
        do {
            System.out.print("Write your number & press Enter: ");
            try {
                playerPick = scan.nextInt();
            } catch (Exception e) {
                System.out.println(java.text.MessageFormat.format("Please write numbers only within {0} to {1}", minNumber, maxNumber));
                continue;
            }
            if(playerPick < minNumber || playerPick > maxNumber) {
                System.out.println(java.text.MessageFormat.format("Please write numbers only within {0} to {1}", minNumber, maxNumber));
                continue;
            }
            incorrectValidation = false;
        } while (incorrectValidation);
        return playerPick;
    }



    public int[] botGuessNumber(int systemnumber, int minNumber, int maxNumber, Random random) {
        int topLimit = maxNumber;
        int bottomLimit = minNumber;
        int botguess = random.nextInt((topLimit - bottomLimit) + 1) + bottomLimit;
        System.out.println(java.text.MessageFormat.format("Bot guess is {0}", botguess));

        if(botguess == systemnumber) {
            System.out.println(java.text.MessageFormat.format("Bot guessed correct number: {0}", botguess));
            bottomLimit = systemnumber;
            topLimit = systemnumber;
        } else {
            if(botguess < systemnumber) {
                System.out.println("Bot guessed too low");
                bottomLimit = botguess + 1;
            } else {
                System.out.println("Bot guessed too high");
                topLimit = botguess - 1;
            }
        }

        return new int[] {bottomLimit, topLimit};
    }



    public int[] playerGuessNumber(int systemnumber, int minNumber, int maxNumber) {
        int playerguess = -1;
        int[] limits = new int[] {minNumber, maxNumber};
        boolean validation = false;
        Scanner scan = new Scanner(System.in);
        do {
            // getting user input number
            System.out.print("Write your number & press Enter: ");
            try {
                playerguess = scan.nextInt();
            } catch (Exception e) {
                System.out.println(java.text.MessageFormat.format("Please write numbers only within {0} to {1}", limits[0], limits[1]));
                continue;
            }
            if(playerguess < minNumber || playerguess > maxNumber) {
                System.out.println(java.text.MessageFormat.format("Please write numbers only within {0} to {1}", limits[0], limits[1]));
                continue;
            }


            // comparing and displaying result
            if (playerguess == systemnumber) {
                System.out.println(java.text.MessageFormat.format("You guessed correct number: {0}", playerguess));
                limits[0] = playerguess;
                limits[1] = playerguess;
                validation = true;
            } else if (playerguess > systemnumber) {
                System.out.println("You guessed too high");
                limits[1] = playerguess - 1;
                validation = true;
            } else {
                System.out.println("You guessed too low");
                limits[0] = playerguess + 1;
                validation = true;
            }
        } while (!validation);

        return limits;
    }



    public int guessTheNumber(int minNumber, int maxNumber, Random random) {
        int systemnumber = computerPicksNumber(minNumber, maxNumber, random);               // computer chooses number
        int[] limits;
        int playerguess;
        int counter = 0;
        boolean finished = false;
        Scanner scan = new Scanner(System.in);

        do {
            limits = new int[] {minNumber, maxNumber};
            limits = playerGuessNumber(systemnumber, minNumber, maxNumber);    // player guess
            if(limits[0] == limits[1] && limits[0] == systemnumber) finished = true;
            counter++;
        } while (!finished);

        System.out.println(java.text.MessageFormat.format("You have finished the game in {0} moves", counter));
        return counter;
    }



    public int pickTheNumber(int minNumber, int maxNumber, Random random) {
        int systemnumber = playerPicksNumber(minNumber, maxNumber);                 // player picks number for bot to guess

        int[] limits = new int[] {minNumber, maxNumber};
        int counter = 0;
        boolean playing = true;
        do {
            limits = botGuessNumber(systemnumber, limits[0], limits[1], random);       // bot guess
            if(limits[0] == limits[1] && limits[0] == systemnumber) playing = false;
            counter++;
        } while(playing);

        System.out.println(java.text.MessageFormat.format("Bot has finished the game in {0} moves", counter));
        return counter;
    }



    public Map<String, Boolean> MultiplayerGuessTheNumber (int minNumber, int maxNumber, Map<String, Boolean> players, Random random) {
        int systemnumber = computerPicksNumber(minNumber, maxNumber, random);

        // toss a coin - 50/50 chance
        System.out.println("Tossing a coin...");
        boolean toss = random.nextBoolean();

        if(toss) {
            System.out.println("Bot is first");
        } else {
            System.out.println("You start, please pick the number");
        }

        // guessing the number
        int bot_counter = 0;
        int player_counter = 0;
        boolean finished = false;
        boolean bot_won = false;
        int guess = 0;
        int bot_limits[] = new int[] {minNumber, maxNumber};
        int[] limits = bot_limits;
        do {
            if(!toss) {
                // player turn
                player_counter++;
                limits = playerGuessNumber(systemnumber, minNumber, maxNumber);
                if(limits[0] == limits[1] && limits[0] == systemnumber) {
                    finished = true;
                    bot_won = false;
                } else {
                    if(limits[0] > bot_limits[0]) bot_limits[0] = limits[0];
                    if(limits[1] < bot_limits[1]) bot_limits[1] = limits[1];
                }
                toss = true;
            } else {
                // computer turn
                bot_counter++;
                bot_limits = botGuessNumber(systemnumber, bot_limits[0], bot_limits[1], random);
                if(bot_limits[0] == bot_limits[1] && bot_limits[0] == systemnumber) {
                    finished = true;
                    bot_won = true;
                }
                toss = false;
            }
        } while (!finished);

        if(bot_won) {
            System.out.println(java.text.MessageFormat.format("Bot has won the game in {0} moves", bot_counter));
            players.put("bot", true);
        }
        else {
            System.out.println(java.text.MessageFormat.format("You have won the game in {0} moves", bot_counter));
            for(String key : players.keySet()) {
                if(key != "bot") {
                    players.put(key, true);
                    break;
                }
            }
        }
        return players;
    }
}
