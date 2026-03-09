package rummy;

import ch.aplu.jcardgame.*;
import java.util.*;

/**
 * Handles Gin Rummy scoring and winner determination.
 */
public class GinScoring implements ScoringStrategy {

    @Override
    public void evaluateRound(Deck deck, Hand[] hands, int[] scores, boolean declared, int declaringPlayer) {
        int nbPlayers = hands.length;

        List<PlayerResult> results = new ArrayList<>();
        for (int i = 0; i < nbPlayers; i++) {
            results.add(analyzeHand(deck, hands[i]));
        }

        int[] deadwoodPoints = results.stream().mapToInt(r -> r.deadwoodPoints).toArray();
        int winner = determineWinner(deadwoodPoints, declared, declaringPlayer);

        if (winner != -1) {
            int opponent = (winner == 0) ? 1 : 0;
            int gainedPoints;

            if (declared) {
                // Gin: full opponent deadwood
                gainedPoints = deadwoodPoints[opponent];
            } else {
                // Knock or stockpile exhaustion: difference only
                gainedPoints = Math.abs(deadwoodPoints[winner] - deadwoodPoints[opponent]);
            }

            scores[winner] += gainedPoints;
            System.out.println("Round Winner: Player " + winner + " (+" + gainedPoints + " points)");
        } else {
            System.out.println("Round tied — no points awarded.");
        }

        printRoundSummary(results, deadwoodPoints, scores);
        checkForGameEnd(scores);
    }

    private PlayerResult analyzeHand(Deck deck, Hand hand) {
        ArrayList<Card> cards = new ArrayList<>(hand.getCardList());
        ArrayList<ArrayList<Card>> allMelds = MeldUtil.cardsToAllMelds(cards, deck);

        ArrayList<ArrayList<ArrayList<Card>>> bestSets = findBestMeldSets(cards, allMelds);
        ArrayList<ArrayList<Card>> bestMeldSet = bestSets.get(0);

        List<Card> deadwood = getDeadwood(cards, bestMeldSet);
        int deadwoodPoints = calculatePoints(deadwood);

        return new PlayerResult(bestMeldSet, deadwood, deadwoodPoints);
    }

    private ArrayList<ArrayList<ArrayList<Card>>> findBestMeldSets(
            ArrayList<Card> handCards, ArrayList<ArrayList<Card>> allMelds) {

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
                        if (!used.add(c)) {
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

    private List<Card> getDeadwood(List<Card> hand, List<ArrayList<Card>> melds) {
        Set<Card> meldCards = new HashSet<>();
        for (List<Card> m : melds) meldCards.addAll(m);
        List<Card> deadwood = new ArrayList<>();
        for (Card c : hand)
            if (!meldCards.contains(c)) deadwood.add(c);
        return deadwood;
    }

    private int calculatePoints(List<Card> cards) {
        int points = 0;
        for (Card c : cards) {
            Rank r = (Rank) c.getRank();
            int v = r.getShortHandValue();
            points += Math.min(v, 10);
        }
        return points;
    }

    private int determineWinner(int[] deadwoodPoints, boolean declared, int declaringPlayer) {
        if (declared) return declaringPlayer;
        if (deadwoodPoints[0] < deadwoodPoints[1]) return 0;
        if (deadwoodPoints[1] < deadwoodPoints[0]) return 1;
        return -1;
    }

    private void printRoundSummary(List<PlayerResult> results, int[] deadwoodPoints, int[] scores) {
        for (int i = 0; i < results.size(); i++) {
            System.out.println("\n===== Player " + i + " =====");
            System.out.println("Deadwood Points: " + deadwoodPoints[i]);
            System.out.println("Total Score: " + scores[i]);
        }
    }

    private void checkForGameEnd(int[] scores) {
        int winningThreshold = 100;
        for (int i = 0; i < scores.length; i++) {
            if (scores[i] >= winningThreshold) {
                System.out.println("\n🏁 Player " + i + " wins the game with " + scores[i] + " points!");
            }
        }
    }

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
