
import java.text.MessageFormat;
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
                    "2. Play game \"Bot guess the number\"\n" +
                    "3. Play game \"You vs bot, guess the number\"\n" +
                    "4. Play game \"Multiplayer, guess the number\"\n" +
                    "5. Play game \"Tournament, guess the number\"\n" +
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
            if(userinput > 0 && userinput < 6) {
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
                    scores.updateMultiplayer(true, DifficultyLevel, results_duel);
                    break;
                case 4:
                    Map<String, Boolean> results_multi = new HashMap<>();
                    for (Player player : players) results_multi.put(player.ShowNickname(), false);
                    results_multi = games.MultiplayerGuessTheNumber(LowEnd, HighEnd, players, results_multi, random);
                    scores.updateMultiplayer(false, DifficultyLevel, results_multi);
                    break;
                case 5:
                    Map<String, Integer> results_tournament = new HashMap<>();
                    for (Player player : players) results_tournament.put(player.ShowNickname(), 0);
                    int tournamentSystem = 1;
                    System.out.println("\nChoose tournament system:");
                    System.out.println("1. Round-robin (everyone vs everyone)");
                    System.out.println("2. Knock-out (winner plays other winner, loser drops out)");
                    try {
                        tournamentSystem = scan.nextInt();
                    } catch (Exception e) {
                        System.out.println("Default system: Round-robin\n");
                    }
                    int matchSystem = 1;
                    System.out.println("\nChoose face oof system:");
                    System.out.println("1. BO1 (best of one match)");
                    System.out.println("2. BO3 (best of three matches)");
                    System.out.println("3. BO5 (best of five matches)");
                    try {
                        matchSystem = scan.nextInt();
                    } catch (Exception e) {
                        System.out.println("Default system: BO1\n");
                    }
                    Map<String, Boolean> winner = games.TournamentGuessTheNumber(tournamentSystem, matchSystem, LowEnd, HighEnd, players, results_tournament, random);
                    Map.Entry<String, Boolean> entry = winner.entrySet().iterator().next();
                    String champion = entry.getKey();
                    boolean victory = entry.getValue();
                    scores.updateTournament(champion, victory, players);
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

        System.out.println(MessageFormat.format("{0} has finished the game in {1} moves", player.ShowNickname(), counter));
        return counter;
    }




    public Map<String, Boolean> MultiplayerGuessTheNumber (int minNumber, int maxNumber, Player[] gamePlayers, Map<String, Boolean> players, Random random) {
        int systemnumber = gamePlayers[0].pickNumber(minNumber, maxNumber, random);

        List<Player> leaders = new ArrayList<>();
        for(Player player : gamePlayers) {
            if(player.specialTitle != 1) leaders.add(player);
        }
        int toss;
        if(leaders.size() > 0) {
            System.out.println("Randomly selecting first player among title holders...");
            toss = random.nextInt(leaders.size());
            int i=0;
            for(Player player : gamePlayers) {
                if(player.ShowNickname().equals(leaders.get(toss).ShowNickname())) {
                    toss = i;
                    break;
                }
                i++;
            }
            System.out.println(MessageFormat.format("Player {0} is first", gamePlayers[toss].ShowNickname()));
        } else {
            System.out.println("Randomly selecting first player...");
            toss = random.nextInt(gamePlayers.length-1);
            System.out.println(MessageFormat.format("Player {0} is first", gamePlayers[toss].ShowNickname()));
        }


        // guessing the number
        boolean finished = false;
        int[] bot_limits = {minNumber, maxNumber};
        int[] limits;
        int turns = -1;
        int winner = -1;
        int start = toss;
        do {
            for(int i=start; i<gamePlayers.length; i++) {
                if(i==toss) {
                    turns++;
                    start = 0;
                }
                System.out.println("\nPlayer " + gamePlayers[i].ShowNickname() + " turn:");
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

        System.out.println(MessageFormat.format("{0} has won the game in {1} moves", gamePlayers[winner].ShowNickname(), turns));
        for(String key : players.keySet()) {
            if(key.equals(gamePlayers[winner].ShowNickname())) {
                players.put(key, true);
                break;
            }
        }
        return players;
    }





    public Map<String,Boolean> TournamentGuessTheNumber (int tournamentSystem, int matchSystem, int minNumber, int maxNumber, Player[] gamePlayers, Map<String, Integer> results, Random random) {
        System.out.println("Tournament does not influence personal statistics (wins/loses)");
        Player champion = null;
        for (Player player : gamePlayers) {
            if (player.specialTitle == 2) {
                System.out.println("Champion title holder detected");
                System.out.println(MessageFormat.format("Player {0} is a Champion", player.ShowNickname()));
                System.out.println("Special privilege is in use: Tournament winner gets a chance to challenge the Champion");
                System.out.println("Winner of the challenge will become next Champion");
                System.out.println("Note: There can be only one Champion in the game");
                champion = player;
                break;
            }
        }

        Player[] activePlayers;

        if (champion != null) {
            List<Player> list = new ArrayList<>(Arrays.asList(gamePlayers));

            // Remove by identity (the same object instance), not by nickname
            boolean removed = list.remove(champion);

            if (!removed) {
                // Defensive: in case champion reference isn't actually in the array
                activePlayers = gamePlayers;
            } else {
                // Create an array of EXACT required size
                activePlayers = list.toArray(new Player[0]); // or new Player[list.size()]
            }

            System.out.println(MessageFormat.format(
                    "There are {0} players playing before the challenge", activePlayers.length));

            for (Player player : activePlayers) {
                System.out.println(MessageFormat.format(" - {0}", player.ShowNickname()));
            }
        } else {
            activePlayers = gamePlayers;
        }

        Map<String, Boolean> match_result;
        String winner = "";
        int highestScore = 0;
        int duelMatches = 1;
        switch (matchSystem) {
            case 2:
                duelMatches = 3;
                break;
            case 3:
                duelMatches = 5;
                break;
        }
        int totalRounds = activePlayers.length;
        int roundsCounter = 0;
        switch (tournamentSystem) {
            case 1:
                System.out.println("Round-robin system");
                totalRounds = 0;
                for(int l=activePlayers.length-1; l>0; l--) totalRounds+=l;
                System.out.println(MessageFormat.format("\nTotal of {0} matches will be played", totalRounds));
                for(int n=0; n<activePlayers.length; n++) {
                    Player playerA = activePlayers[n];
                    for(int m=n+1; m<activePlayers.length; m++) {
                        roundsCounter++;
                        Player playerB = activePlayers[m];
                        System.out.println(MessageFormat.format("\nMatch {0} of {1}:  {2} vs {3}", roundsCounter, totalRounds, playerA.ShowNickname(), playerB.ShowNickname()));
                        if(playerA.ShowNickname().equals(playerB.ShowNickname())) continue;
                        int Awins = 0, Bwins = 0;
                        match_result = new HashMap<>(Map.of(playerA.ShowNickname(), false, playerB.ShowNickname(), false));
                        for(int i=0; i<duelMatches; i++) {
                            Map<String, Boolean> temp_result = new HashMap<>(Map.of(playerA.ShowNickname(), false, playerB.ShowNickname(), false));
                            Player[] matchPlayers = {playerA, playerB};
                            temp_result = MultiplayerGuessTheNumber(minNumber, maxNumber, matchPlayers, temp_result, random);
                            if(temp_result.get(playerA.ShowNickname())) Awins++;
                            if(temp_result.get(playerB.ShowNickname())) Bwins++;
                            if(Awins >= Math.ceil((double) duelMatches /2)) match_result.replace(playerA.ShowNickname(), true);
                            if(Bwins >= Math.ceil((double) duelMatches /2)) match_result.replace(playerB.ShowNickname(), true);
                        }
                        for(String nick : match_result.keySet()) {
                            if(match_result.get(nick)) results.replace(nick, results.get(nick)+1);
                        }
                    }
                }
                for (String contestant : results.keySet()) {
                    if (results.get(contestant) > highestScore) {
                        winner = contestant;
                        highestScore = results.get(contestant);
                    }
                }
                System.out.println(MessageFormat.format("\nThe winner of this tournament is player {0}", winner));
                break;
//            case 2:
//                System.out.println("Knock-out system");
//                totalRounds = (int) Math.ceil(Math.log(2) / Math.log(activePlayers.length));
//                List<String> playersInGame = new ArrayList<>();
//                for (int n=activePlayers.length; n>0; n/=2) {
//                    for (String contestant : results.keySet()) if (results.get(contestant) == roundsCounter) playersInGame.add(contestant);
//                    roundsCounter++;
//                    System.out.println(MessageFormat.format("\nRound {0} of {1}", roundsCounter, totalRounds));
//                    for (int j=0; j<playersInGame.size(); j+=2) {
//                        System.out.println(MessageFormat.format("\nPlayer {0} vs Player {1}", playersInGame.get(j), playersInGame.get(j+1)));
//                        Player playerA = new Player("", "", "", true);
//                        for (Player tempPlayer : activePlayers) if(tempPlayer.ShowNickname().equals(playersInGame.get(j))) playerA = tempPlayer;
//                        Player playerB = new Player("", "", "", true);
//                        for (Player tempPlayer : activePlayers) if(tempPlayer.ShowNickname().equals(playersInGame.get(j+1))) playerB = tempPlayer;
//                        int Awins = 0, Bwins = 0;
//                        System.out.println(MessageFormat.format("\nMatch:  {0} vs {1}", playerA.ShowNickname(), playerB.ShowNickname()));
//                        match_result = new HashMap<>(Map.of(playerA.ShowNickname(), false, playerB.ShowNickname(), false));
//                        for(int i=0; i<duelMatches; i++) {
//                            Map<String, Boolean> temp_result = new HashMap<>(Map.of(playerA.ShowNickname(), false, playerB.ShowNickname(), false));
//                            Player[] matchPlayers = {playerA, playerB};
//                            temp_result = MultiplayerGuessTheNumber(minNumber, maxNumber, matchPlayers, temp_result, random);
//                            if(temp_result.get(playerA.ShowNickname())) Awins++;
//                            if(temp_result.get(playerB.ShowNickname())) Bwins++;
//                            if(Awins > Math.ceil((double) duelMatches /2)) match_result.replace(playerA.ShowNickname(), true);
//                            if(Bwins > Math.ceil((double) duelMatches /2)) match_result.replace(playerB.ShowNickname(), true);
//                        }
//                        for(String nick : match_result.keySet()) {
//                            if(match_result.get(nick)) results.replace(nick, results.get(nick)+1);
//                        }
//                    }
//                }
//                for (String contestant : results.keySet()) {
//                    if (results.get(contestant) > highestScore) {
//                        winner = contestant;
//                        highestScore = results.get(contestant);
//                    }
//                }
//                System.out.println(MessageFormat.format("\nThe winner of this tournament is player {0}", winner));
//                break;
            case 2:
                    System.out.println("Knock-out system");

                    // FIX #1: correct log2(n)
                    totalRounds = (int) Math.ceil(Math.log(activePlayers.length) / Math.log(2));

                    List<String> playersInGame = new ArrayList<>();

                    // FIX #4: run while more than 1 player remains in the bracket
                    for (int n = activePlayers.length; n > 1; n /= 2) {

                        // FIX #2: clear list each round, otherwise it keeps accumulating players
                        playersInGame.clear();

                        // Collect players who are still at the current round level
                        for (String contestant : results.keySet()) {
                            if (Objects.equals(results.get(contestant), roundsCounter)) {
                                playersInGame.add(contestant);
                            }
                        }

                        // FIX #3: print the round number you are playing now
                        System.out.println(MessageFormat.format("\nRound {0} of {1}", (roundsCounter + 1), totalRounds));

                        for (int j = 0; j < playersInGame.size(); j += 2) {
                            System.out.println(MessageFormat.format(
                                    "\nPlayer {0} vs Player {1}",
                                    playersInGame.get(j),
                                    playersInGame.get(j + 1)
                            ));

                            Player playerA = new Player("", "", "", true);
                            for (Player tempPlayer : activePlayers) {
                                if (tempPlayer.ShowNickname().equals(playersInGame.get(j))) {
                                    playerA = tempPlayer;
                                    break;
                                }
                            }

                            Player playerB = new Player("", "", "", true);
                            for (Player tempPlayer : activePlayers) {
                                if (tempPlayer.ShowNickname().equals(playersInGame.get(j + 1))) {
                                    playerB = tempPlayer;
                                    break;
                                }
                            }

                            int Awins = 0, Bwins = 0;
                            System.out.println(MessageFormat.format(
                                    "\nMatch:  {0} vs {1}",
                                    playerA.ShowNickname(),
                                    playerB.ShowNickname()
                            ));

                            match_result = new HashMap<>(Map.of(
                                    playerA.ShowNickname(), false,
                                    playerB.ShowNickname(), false
                            ));

                            for (int i = 0; i < duelMatches; i++) {
                                Map<String, Boolean> temp_result = new HashMap<>(Map.of(
                                        playerA.ShowNickname(), false,
                                        playerB.ShowNickname(), false
                                ));

                                Player[] matchPlayers = { playerA, playerB };
                                temp_result = MultiplayerGuessTheNumber(minNumber, maxNumber, matchPlayers, temp_result, random);

                                if (temp_result.get(playerA.ShowNickname())) Awins++;
                                if (temp_result.get(playerB.ShowNickname())) Bwins++;

                                // Decide match winner once majority reached
                                if (Awins > Math.ceil((double) duelMatches / 2)) match_result.replace(playerA.ShowNickname(), true);
                                if (Bwins > Math.ceil((double) duelMatches / 2)) match_result.replace(playerB.ShowNickname(), true);
                            }

                            // Advance winner to next round (increment the round reached counter)
                            for (String nick : match_result.keySet()) {
                                if (Boolean.TRUE.equals(match_result.get(nick))) {
                                    results.replace(nick, results.get(nick) + 1);
                                }
                            }
                        }

                        // Move to next round level
                        roundsCounter++;
                    }

                    // Determine winner by highest "round reached" score
                    for (String contestant : results.keySet()) {
                        if (results.get(contestant) > highestScore) {
                            winner = contestant;
                            highestScore = results.get(contestant);
                        }
                    }

                    System.out.println(MessageFormat.format("\nThe winner of this tournament is player {0}", winner));
                break;
            default:
                System.out.println("This tournament system does not exist");
                break;
        }

        if(champion != null) {
            Player challenger = null;
            for(Player player : activePlayers) if(player.ShowNickname().equals(winner)) challenger=player;
            // Challenge
            int challenge = 2;
            Scanner scan = new Scanner(System.in);
            System.out.println(MessageFormat.format("Player {0}: do you want to challenge Champion?", winner));
            System.out.println("1. Yes");
            System.out.println("2. No");
            try {
                challenge = scan.nextInt();
            } catch (Exception e) {
                System.out.println("Abort\n");
            }
            if (challenge == 1) {
                Map<String, Boolean> results_challenge = new HashMap<>();
                results_challenge.put(winner, false);
                results_challenge.put(champion.ShowNickname(), false);
                Player[] challengers = new Player[] {champion, challenger};
                System.out.println("Hard mode by default");
                results_challenge = MultiplayerGuessTheNumber(1, 1000000, challengers, results_challenge, random);
                for(String contestant : results_challenge.keySet()) if(results_challenge.get(contestant)) winner = contestant;
                return Map.of(winner, true);
            }
        }
        return Map.of(winner, false);
    }

}
