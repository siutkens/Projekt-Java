import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.io.*;

public class GameScore {
    public Hashtable<String, List<Integer>> score;

    private Path pathname = Paths.get("./ScoreSave.txt");
    private File file = pathname.toFile();

    public int isTitleHolder(String playerNickname) {
        if(!score.containsKey(playerNickname)) {
            List<Integer> default_scores = new ArrayList<>(Arrays.asList(0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0));
            score.put(playerNickname, default_scores);
            saveScores();
        }
        if(score.get(playerNickname).get(20) == 1) return 1;
        if(score.get(playerNickname).get(20) == 2) return 2;
        return 0;
    }

    public void updateScore(String nickname, int points, int level) {
        if(score.containsKey(nickname)) {
            List<Integer> all_scores = score.get(nickname);
            int current = all_scores.get(level-1);
            if (points < current) {
                System.out.println(java.text.MessageFormat.format("Congratulations {0}! Your new highscore is {1}!", nickname, points));
                all_scores.set(level-1, points);
                score.put(nickname, all_scores);
            }
        } else {
            System.out.println(java.text.MessageFormat.format("Congratulations {0}! Your first highscore is {1}!", nickname, points));
            List<Integer> all_scores = new ArrayList<>(Arrays.asList(0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0));
            all_scores.set(level-1, points);
            score.put(nickname, all_scores);
        }
        saveScores();
    }

    public void updateMultiplayer(boolean dual, int level, Map<String, Boolean> results) {
        for(String key : results.keySet()) {
            List<Integer> all_scores;
            if(score.containsKey(key)) all_scores = score.get(key);
            else all_scores = new ArrayList<>(Arrays.asList(0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0));
            int position;
            int val;
            if(dual) {
                if (results.get(key)) {
                    position = 2 + level * 2;
                } else {
                    position = 3 + level * 2;
                }
            } else {
                if (results.get(key)) {
                    position = 10 + level * 2;
                } else {
                    position = 11 + level * 2;
                }
            }
            val = all_scores.get(position);
            if(results.get(key) && all_scores.get(20) == 2) {
                System.out.println(java.text.MessageFormat.format("{0} holds special title: Champion. This win counts as two", key));
                all_scores.set(position, val + 2);
            } else {
                all_scores.set(position, val + 1);
            }
            if(!dual && results.get(key)) all_scores.set(20, 1);
            if(!dual && !results.get(key)) all_scores.set(20, 0);
            score.put(key, all_scores);
        }
        System.out.println("Scores have been updated");
        saveScores();
    }

    public void updateTournament(String winner, boolean victory, Player[] players) {
        List<Integer> all_scores;
        if(score.containsKey(winner)) all_scores = score.get(winner);
        else all_scores = new ArrayList<>(Arrays.asList(0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0));
        if(victory) all_scores.set(20, 2);
        score.put(winner, all_scores);
        for(Player player : players) {
            if(!player.ShowNickname().equals(winner)) {
                if(score.containsKey(player.ShowNickname())) all_scores = score.get(player.ShowNickname());
                else all_scores = new ArrayList<>(Arrays.asList(0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0));
                if(all_scores.get(20) == 2) all_scores.set(20, 0);
                score.put(player.ShowNickname(), all_scores);
            }
        }
        System.out.println("Scores have been updated");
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
        saveScores();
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

                // separating nickname and scores
                String[] parts = readline.split("\\s+");
                if (parts.length == 22) {
                    List<Integer> temp = new ArrayList<>(Arrays.asList(0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0));
                    String nickname = parts[0];
                    temp = new ArrayList<>();
                    for(int i=1; i<=21; i++) {
                        try {
                            int value = Integer.parseInt(parts[i]);
                            temp.add(value);
                        } catch (NumberFormatException e) {
                            System.err.println("Invalid score format: " + readline);
                        }
                    }
                    score.put(nickname, temp);
                } else {
                    System.err.println("Invalid line format: " + readline + " element count " + parts.length);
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
                String writeline = java.text.MessageFormat.format("{0} {1} {2} {3} {4} {5} {6} {7} {8} {9} {10} {11} {12} {13} {14} {15} {16} {17} {18} {19} {20} {21}",
                        nickname, score.get(nickname).get(0), score.get(nickname).get(1), score.get(nickname).get(2), score.get(nickname).get(3),
                        score.get(nickname).get(4), score.get(nickname).get(5), score.get(nickname).get(6), score.get(nickname).get(7), score.get(nickname).get(8),
                        score.get(nickname).get(9), score.get(nickname).get(10), score.get(nickname).get(11), score.get(nickname).get(12), score.get(nickname).get(13),
                        score.get(nickname).get(14), score.get(nickname).get(15), score.get(nickname).get(16), score.get(nickname).get(17), score.get(nickname).get(18),
                        score.get(nickname).get(19), score.get(nickname).get(20));
                filewriter.println(writeline);
            }
        } catch (IOException e) {
            System.err.println("Error saving scores: " + e.getMessage());
        }
    }

    public void showScores() {
        for(String key : score.keySet()) {
            List<Integer> row = score.get(key);
            System.out.println(java.text.MessageFormat.format("Player {0}:", key));
            System.out.println(java.text.MessageFormat.format("Single player - Easy {0} turns - Medium {1} turns - Hard {2} turns - Advanced {3} turns", row.get(0), row.get(1), row.get(2), row.get(3)));
            System.out.println(java.text.MessageFormat.format("Dual player - Easy {0} wins {1} loses - Medium {2} wins {3} loses - Hard {4} wins {5} loses - Advanced {6} wins {7} loses", row.get(4), row.get(5), row.get(6), row.get(7), row.get(8), row.get(9), row.get(10), row.get(11)));
            System.out.println(java.text.MessageFormat.format("Multi player - Easy {0} wins {1} loses - Medium {2} wins {3} loses - Hard {4} wins {5} loses - Advanced {6} wins {7} loses", row.get(12), row.get(13), row.get(14), row.get(15), row.get(16), row.get(17), row.get(18), row.get(19)));
            if(row.get(20) == 1) System.out.println("Special title: Leader");
            if(row.get(20) == 2) System.out.println("Special title: Champion");
        }
    }
}
