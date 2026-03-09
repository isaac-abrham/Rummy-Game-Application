package rummy;

import ch.aplu.jcardgame.*;
import java.util.*;

public class RunMeld extends Meld {

    private final Hand hand;

    public RunMeld(Hand cards) {
        super(cards);
        this.hand = cards;
    }

    @Override
    public ArrayList<ArrayList<Card>> findMeld() {
        ArrayList<ArrayList<Card>> allRuns = new ArrayList<>();

        // Group cards by suit
        Map<Suit, List<Card>> cardsBySuit = new HashMap<>();
        for (Card c : hand.getCardList()) {
            Suit suit = (Suit) c.getSuit();
            cardsBySuit.computeIfAbsent(suit, k -> new ArrayList<>()).add(c);
        }

        // For each suit, find all consecutive runs
        for (List<Card> suitCards : cardsBySuit.values()) {
            // Sort cards by rank with Ace low
            suitCards.sort(Comparator.comparingInt(c -> rankValue((Rank) c.getRank())));

            // Generate all valid sub-runs
            allRuns.addAll(generateAll(suitCards));
        }

        return allRuns;
    }

    /**
     * Generate all sub-runs of length >= 3 from a sorted list of cards.
     * Handles duplicates and overlapping runs.
     */
    public ArrayList<ArrayList<Card>> generateAll(List<Card> sequence) {
        ArrayList<ArrayList<Card>> result = new ArrayList<>();
        int n = sequence.size();

        for (int start = 0; start < n; start++) {
            List<Card> currentRun = new ArrayList<>();
            currentRun.add(sequence.get(start));

            for (int i = start + 1; i < n; i++) {
                Card prev = sequence.get(i - 1);
                Card curr = sequence.get(i);

                int prevRank = rankValue((Rank) prev.getRank());
                int currRank = rankValue((Rank) curr.getRank());

                if (currRank == prevRank + 1) {
                    currentRun.add(curr);
                } else if (currRank == prevRank) {
                    // duplicate rank, skip
                    continue;
                } else {
                    // gap, stop current run
                    break;
                }

                if (currentRun.size() >= 3) {
                    result.add(new ArrayList<>(currentRun));
                }
            }
        }

        return result;
    }

    // Map Rank to numeric value (Ace=1)
    private int rankValue(Rank r) {
        switch (r) {
            case ACE: return 1;
            case TWO: return 2;
            case THREE: return 3;
            case FOUR: return 4;
            case FIVE: return 5;
            case SIX: return 6;
            case SEVEN: return 7;
            case EIGHT: return 8;
            case NINE: return 9;
            case TEN: return 10;
            case JACK: return 11;
            case QUEEN: return 12;
            case KING: return 13;
        }
        return r.ordinal(); // fallback
    }
}
