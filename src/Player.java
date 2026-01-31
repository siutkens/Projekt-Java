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
    public boolean IAmBot = false;
    public int specialTitle = 0;

    public String ShowNickname() {
        return this.nickname;
    }

    public Player(String name, String lastname, String nickname, boolean isBot) {
        super(name, lastname);
        this.nickname = nickname;
        this.IAmBot = isBot;
    }


    public int pickNumber (int minNumber, int maxNumber, Random random) {
        if(IAmBot) return playerPicksNumber(minNumber, maxNumber);
        else return computerPicksNumber (minNumber, maxNumber, random);
    }


    public int[] guessNumber (int systemnumber, int minNumber, int maxNumber, Random random) {
        if(!IAmBot) return playerGuessNumber(systemnumber, minNumber, maxNumber);
        else return botGuessNumber(systemnumber, minNumber, maxNumber, random);
    }


    private int computerPicksNumber (int minNumber, int maxNumber, Random random) {
        int systemnumber = random.nextInt((maxNumber - minNumber) + 1) + minNumber;
        return systemnumber;
    }



    private int playerPicksNumber(int minNumber, int maxNumber) {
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



    private int[] botGuessNumber (int systemnumber, int minNumber, int maxNumber, Random random) {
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



    private int[] playerGuessNumber(int systemnumber, int minNumber, int maxNumber) {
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





}
