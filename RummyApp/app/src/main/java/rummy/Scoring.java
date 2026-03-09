package rummy;

import ch.aplu.jcardgame.*;
import java.util.*;

/**
 * Handles scoring and winner determination for Rummy.
 * This version does not depend on RummyUtil.
 */
public class Scoring {

    /**
     * Entry point to evaluate a completed round.
     *
     * @param deck             The active deck
     * @param hands            Array of player hands (0 = computer, 1 = human)
     * @param scores           Player score array to update
     * @param rummyDeclared    True if a player declared Rummy
     * @param declaringPlayer  Index of the player who declared Rummy (if applicable)
     */
    public static void evaluateRound(Deck deck, Hand[] hands, int[] scores, boolean rummyDeclared, int declaringPlayer) {
        int nbPlayers = hands.length;

        // Step 1: Analyze each hand (find melds + deadwood)
        List<PlayerResult> results = new ArrayList<>();
        for (int i = 0; i < nbPlayers; i++) {
            results.add(analyzeHand(deck, hands[i]));
        }

        // Step 2: Compute deadwood totals
        int[] deadwoodPoints = results.stream().mapToInt(r -> r.deadwoodPoints).toArray();

        // Step 3: Determine round winner
        int winner = determineWinner(deadwoodPoints, rummyDeclared, declaringPlayer);

        // Step 4: Apply scoring
        if (winner != -1) {
            int opponent = (winner == 0) ? 1 : 0;
            int gainedPoints = deadwoodPoints[opponent];
            scores[winner] += gainedPoints;

            System.out.println("Round Winner: Player " + winner + " (+"
                    + gainedPoints + " points)");
        } else {
            System.out.println("Round tied - no points awarded.");
        }

        // Step 5: Print round summary
        printRoundSummary(results, deadwoodPoints, scores);

        // Step 6: Optional - check for overall game end
        checkForGameEnd(scores);
    }

    /**
     * Analyzes one player's hand to find their best meld set and deadwood cards.
     */
    private static PlayerResult analyzeHand(Deck deck, Hand hand) {
        ArrayList<Card> cards = new ArrayList<>(hand.getCardList());
        ArrayList<ArrayList<Card>> allMelds = MeldUtil.cardsToAllMelds(cards, deck);

        ArrayList<ArrayList<ArrayList<Card>>> bestSets = findBestMeldSets(cards, allMelds);
        ArrayList<ArrayList<Card>> bestMeldSet = bestSets.get(0);

        List<Card> deadwood = getDeadwood(cards, bestMeldSet);
        int deadwoodPoints = calculatePoints(deadwood);

        return new PlayerResult(bestMeldSet, deadwood, deadwoodPoints);
    }

    /**
     * Finds the best meld set (max cards used, then lowest deadwood).
     */
    private static ArrayList<ArrayList<ArrayList<Card>>> findBestMeldSets(
            ArrayList<Card> handCards,
            ArrayList<ArrayList<Card>> allMelds) {

        ArrayList<ArrayList<ArrayList<Card>>> bestSets = new ArrayList<>();
        int maxMeldCards = 0;
        int minDeadwood = Integer.MAX_VALUE;

        int n = allMelds.size();

        for (int mask = 0; mask < (1 << n); mask++) {
            ArrayList<ArrayList<Card>> candidate = new ArrayList<>();
            Set<Card> used = new HashSet<>();
            boolean valid = true;

            for (int j = 0; j < n; j++) {
                if ((mask & (1 << j)) != 0) {
                    ArrayList<Card> meld = allMelds.get(j);
                    for (Card c : meld) {
                        if (!used.add(c)) { // duplicate usage
                            valid = false;
                            break;
                        }
                    }
                    if (!valid) break;
                    candidate.add(meld);
                }
            }
            if (!valid) continue;

            List<Card> deadwood = getDeadwood(handCards, candidate);
            int deadwoodPoints = calculatePoints(deadwood);
            int cardsUsed = handCards.size() - deadwood.size();

            if (cardsUsed > maxMeldCards ||
                    (cardsUsed == maxMeldCards && deadwoodPoints < minDeadwood)) {
                maxMeldCards = cardsUsed;
                minDeadwood = deadwoodPoints;
                bestSets.clear();
                bestSets.add(candidate);
            } else if (cardsUsed == maxMeldCards && deadwoodPoints == minDeadwood) {
                bestSets.add(candidate);
            }
        }

        return bestSets;
    }

    /**
     * Returns list of deadwood cards (not in any meld).
     */
    private static List<Card> getDeadwood(List<Card> hand, List<ArrayList<Card>> melds) {
        Set<Card> meldCards = new HashSet<>();
        for (List<Card> m : melds) meldCards.addAll(m);
        List<Card> deadwood = new ArrayList<>();
        for (Card c : hand)
            if (!meldCards.contains(c)) deadwood.add(c);
        return deadwood;
    }

    /**
     * Calculates point value of a list of cards.
     */
    private static int calculatePoints(List<Card> cards) {
        int points = 0;
        for (Card c : cards) {
            Rank r = (Rank) c.getRank();
            int v = r.getShortHandValue();
            points += Math.min(v, 10); // cap at 10 for J/Q/K
        }
        return points;
    }

    /**
     * Winner selection: Rummy -> declared player, else lowest deadwood.
     */
    private static int determineWinner(int[] deadwoodPoints, boolean rummyDeclared, int declaringPlayer) {
        if (rummyDeclared) return declaringPlayer;

        if (deadwoodPoints[0] < deadwoodPoints[1]) return 0;
        if (deadwoodPoints[1] < deadwoodPoints[0]) return 1;
        return -1; // tie
    }

    /**
     * Prints melds, deadwood, and total scores.
     */
    private static void printRoundSummary(List<PlayerResult> results, int[] deadwoodPoints, int[] scores) {
        for (int i = 0; i < results.size(); i++) {
            System.out.println("\n===== Player " + i + " =====");
            System.out.println("Melds:");
            for (List<Card> meld : results.get(i).melds) {
                System.out.print("  ");
                for (Card c : meld) System.out.print(c.getRank() + " of " + c.getSuit() + ", ");
                System.out.println();
            }
            System.out.print("Deadwood: ");
            for (Card c : results.get(i).deadwood)
                System.out.print(c.getRank() + " of " + c.getSuit() + ", ");
            System.out.println("\nDeadwood Points: " + deadwoodPoints[i]);
            System.out.println("Total Score: " + scores[i]);
        }
    }

    /**
     * Optional: Check if a player reached 100 points.
     */
    private static void checkForGameEnd(int[] scores) {
        int winningThreshold = 100;
        for (int i = 0; i < scores.length; i++) {
            if (scores[i] >= winningThreshold) {
                System.out.println("\n Player " + i + " wins the game with " + scores[i] + " points!");
            }
        }
    }

    /**
     * Simple record to hold a player's round result.
     */
    private static class PlayerResult {
        List<ArrayList<Card>> melds;
        List<Card> deadwood;
        int deadwoodPoints;

        PlayerResult(List<ArrayList<Card>> melds, List<Card> deadwood, int deadwoodPoints) {
            this.melds = melds;
            this.deadwood = deadwood;
            this.deadwoodPoints = deadwoodPoints;
        }
    }



}
