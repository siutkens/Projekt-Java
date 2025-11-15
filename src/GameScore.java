import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Dictionary;
import java.util.Hashtable;
import java.util.Scanner;
import java.io.*;
import java.nio.file.*;

public class GameScore {
    public Hashtable<String, Integer> score;

    private Path pathname = Paths.get("./ScoreSave.txt");
    private File file = pathname.toFile();

    public void updateScore(String nickname, int points) {
        if(score.containsKey(nickname)) {
            int current = score.getOrDefault(nickname, 0);
            if (points < current) {
                System.out.println(java.text.MessageFormat.format("Congratulations {0}! Your new highscore is {1}!", nickname, points));
                score.put(nickname, points);
            }
        } else {
            System.out.println(java.text.MessageFormat.format("Congratulations {0}! Your first highscore is {1}!", nickname, points));
            score.put(nickname, points);
        }
        saveScores();
    }

    public void deletePlayer(String nickname) {
        if (score.containsKey(nickname)) {
            score.remove(nickname);
            System.out.println(java.text.MessageFormat.format("Player {0} progres has been removed", nickname));
            saveScores();
        } else {
            System.out.println(java.text.MessageFormat.format("Player {0} not found", nickname));
        }
    }

    public void loadScores() {
        score = new Hashtable<>();
        if (!file.exists())
        {
            try
            {
                // Create the empty file with default permissions, etc.
                Files.createFile(pathname);
            }
            catch (FileAlreadyExistsException x)
            {
                System.err.format("file named %s" + " already exists%n", pathname);
            }
            catch (IOException x)
            {
                // Some other sort of failure, such as permissions.
                System.err.format("createFile error: %s%n", x);
            }
        }

        try {
            Scanner filereader = new Scanner(file);
            String readline = null;
            while (filereader.hasNextLine()) {
                readline = filereader.nextLine();
                System.out.println(readline);

                if (readline.isEmpty()) continue;

                // separating nickname and score
                String[] parts = readline.split("\\s+");
                if (parts.length == 2) {
                    String nickname = parts[0];
                    try {
                        int value = Integer.parseInt(parts[1]);
                        score.put(nickname, value);
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid score format: " + readline);
                    }
                } else {
                    System.err.println("Invalid line format: " + readline);
                }
            }
            filereader.close();
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + file.getAbsolutePath());
        }

    }

    public void saveScores() {
        try (PrintWriter filewriter = new PrintWriter(file)) {
            for (String nickname : score.keySet()) {
                int value = score.get(nickname);
                String writeline = nickname + " " + value;
                filewriter.println(writeline);
            }
        } catch (IOException e) {
            System.err.println("Error saving scores: " + e.getMessage());
        }
    }

    public void showScores() {
        System.out.println(score + "\n");
    }
}
