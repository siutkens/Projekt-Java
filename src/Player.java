/**
 *
 * @author max
 */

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
        int userinput = -1;
        while (userinput != 0) {
            System.out.print("MENU:\n" +
                    "1. Play game \"Guess the number\"\n" +
                    "2. Show score table\n" +
                    "9. Remove your account\n" +
                    "0. Exit\n");

            // nextLine() is Scanner method reading any what you write
            try {
                userinput = scan.nextInt();
            } catch (Exception e) {
                //throw new RuntimeException(e);
                System.out.println("Please pick from available options");
            }

            switch (userinput) {
                case 1:
                    int points = guessTheNumber();
                    scores.updateScore(this.nickname, points);
                    break;
                case 2:
                    scores.showScores();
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

    /* player has to guess random system generated number,
       program will answer whether user number is lower or higher than
       system number, if user is correct program will attempt to save new score
    */
    public int guessTheNumber() {
        // generating random number from range
        final int minNumber = 0;
        final int maxNumber = 100;
        Random random = new Random();
        int systemnumber = random.nextInt((maxNumber - minNumber) + 1) + minNumber;

        Scanner scan = new Scanner(System.in);
        int playerguess = -1;                   // number initialized to avoid problem with loop

        int counter = 0;

        do {
            // getting user input number
            System.out.print("Write your number & press Enter: ");
            try {
                playerguess = scan.nextInt();
            } catch (Exception e) {
                //throw new RuntimeException(e);
                System.out.println(java.text.MessageFormat.format("Please write numbers only within {0} to {1}", minNumber, maxNumber));
                continue;
            }

            if(playerguess < minNumber || playerguess > maxNumber) System.out.println(java.text.MessageFormat.format("System number is {0}", systemnumber));
            // comparing and displaying result
            if (playerguess == systemnumber) {
                System.out.println("Your guess is correct!");
            } else if (playerguess > systemnumber) {
                System.out.println("You guessed too high");
            } else {
                System.out.println("You guessed too low");
            }
            counter++;
        } while (playerguess != systemnumber);

        return counter;
    }
}
