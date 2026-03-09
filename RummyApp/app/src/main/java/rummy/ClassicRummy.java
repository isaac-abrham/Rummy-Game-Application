package rummy;

import ch.aplu.jcardgame.Card;
import ch.aplu.jcardgame.Hand;
import ch.aplu.jgamegrid.Actor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

public class ClassicRummy extends GameMode {

    public ClassicRummy(Properties properties) {
        super(properties);
    }

    public String runApp() {

        setTitle("Pinochle (V" + version + ") Constructed for UofM SWEN30006 with JGameGrid (www.aplu.ch)");
        setStatusText("Initializing...");
        initScores();
        initScore();
        setupButtons();

        currentRound = 0;
        boolean isContinue = true;

        while (isContinue) {
            initRound();
            isContinue = playARound(); // play a round

            // Update scores for this round using deadwood points
            if (roundWinner != -1) {
                // Someone went RUMMY or knocked
                for (int i = 0; i < nbPlayers; i++) {
                    if (i != roundWinner) {
                        int roundScore = calculateDeadwoodPoints(hands[i]);
                        scores[roundWinner] += roundScore; // add losers' deadwood to winner
                    }
                    updateScore(i);
                    System.out.println("Round " + currentRound + " - Player " + i +
                            " deadwood: " + (i != roundWinner ? calculateDeadwoodPoints(hands[i]) : 0) +
                            " | Total score: " + scores[i]);
                }
            } else {
                // No one went RUMMY, normal deadwood scoring
                for (int i = 0; i < nbPlayers; i++) {
                    int roundScore = calculateDeadwoodPoints(hands[i]);
                    scores[i] += roundScore;
                    updateScore(i);
                    System.out.println("Round " + currentRound + " - Player " + i +
                            " deadwood: " + roundScore +
                            " | Total score: " + scores[i]);
                }
            }

            addRoundEndToLog(currentRound, scores[0], scores[1]);

            currentRound++;
        }

        // --- Determine winners ---
        int maxScore = Arrays.stream(scores).max().orElse(0);
        List<Integer> winners = new ArrayList<>();
        for (int i = 0; i < nbPlayers; i++) {
            if (scores[i] == maxScore) winners.add(i);
        }

        String winText;
        if (winners.size() == 1) {
            winText = "Game over. Winner is player: " + winners.get(0);
        } else {
            winText = "Game Over. Drawn winners are players: " +
                    winners.stream().map(String::valueOf).collect(Collectors.joining(", "));
        }

        addActor(new Actor("sprites/gameover.gif"), textLocation);
        setStatusText(winText);
        refresh();
        addEndOfGameToLog(winners);

        System.out.println("\n======= DEBUG LOG RESULT =======");
        System.out.println(logResult.toString());
        System.out.println("======= END DEBUG LOG RESULT =======\n");

        return logResult.toString();
    }

    @Override
    public boolean playARound() {
        return false;
    }

    private int calculateDeadwoodPoints(Hand hand) {
        int deadwood = 0;

        // Ideally, you would first remove cards that are part of melds
        // For simplicity, let's assume hand.getCardList() only contains deadwood
        for (Card card : hand.getCardList()) {
            Rank rank = (Rank) card.getRank(); // assuming Rank enum or class
            switch (rank) {
                case ACE:
                    deadwood += 1;
                    break;
                case TWO:   deadwood += 2; break;
                case THREE: deadwood += 3; break;
                case FOUR:  deadwood += 4; break;
                case FIVE:  deadwood += 5; break;
                case SIX:   deadwood += 6; break;
                case SEVEN: deadwood += 7; break;
                case EIGHT: deadwood += 8; break;
                case NINE:  deadwood += 9; break;
                case TEN:
                case JACK:
                case QUEEN:
                case KING:
                    deadwood += 10;
                    break;
            }
        }

        return deadwood;
    }
}
