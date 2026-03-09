package rummy;

import ch.aplu.jcardgame.*;
import java.util.*;

public class RummyUtil {

    /**
     * Returns all best meld sets with minimal deadwood points using exhaustive search.
     */
    public static ArrayList<ArrayList<ArrayList<Card>>> cardsToBestMeldSets(ArrayList<Card> handCards, Deck deck) {
        // Step 1: Get all possible melds
        ArrayList<ArrayList<Card>> allMelds = MeldUtil.cardsToAllMelds(handCards, deck);

        ArrayList<ArrayList<ArrayList<Card>>> bestMeldSets = new ArrayList<>();
        int[] minDeadwood = new int[]{Integer.MAX_VALUE}; // store minimal deadwood found

        // Step 2: Start recursive search
        Set<String> seenSets = new HashSet<>();
        searchMeldSets(handCards, allMelds, new ArrayList<>(), bestMeldSets, minDeadwood, seenSets);

        return bestMeldSets;
    }

    /**
     * Recursive exhaustive search for all non-overlapping meld combinations.
     */
    private static void searchMeldSets(
            List<Card> handCards,                       // full hand
            List<ArrayList<Card>> allMelds,
            ArrayList<ArrayList<Card>> currentMeldSet,
            ArrayList<ArrayList<ArrayList<Card>>> bestMeldSets,
            int[] minDeadwood,
            Set<String> seenSets) {

        // Compute deadwood points for this combination
        Set<Card> used = new HashSet<>();
        for (ArrayList<Card> meld : currentMeldSet) used.addAll(meld);

        int deadwoodPoints = 0;
        for (Card c : handCards) {
            if (!used.contains(c)) {
                Rank rank = (Rank) c.getRank();
                deadwoodPoints += rank.getShortHandValue();
            }
        }

        // Update best sets if deadwood is minimal
        if (deadwoodPoints <= minDeadwood[0]) {
            // Generate a canonical string for the current set
            ArrayList<String> cardIds = new ArrayList<>();
            for (ArrayList<Card> meld : currentMeldSet) {
                for (Card c : meld) {
                    cardIds.add(c.getSuit() + "-" + c.getRankId());
                }
            }
            Collections.sort(cardIds);
            String setKey = String.join(",", cardIds);

            if (!seenSets.contains(setKey)) {
                if (deadwoodPoints < minDeadwood[0]) {
                    minDeadwood[0] = deadwoodPoints;
                    bestMeldSets.clear();
                }
                bestMeldSets.add(new ArrayList<>(currentMeldSet));
                seenSets.add(setKey);
            }
        }


        // Try adding more melds that do not overlap
        for (ArrayList<Card> meld : allMelds) {
            if (!overlaps(currentMeldSet, meld)) {
                currentMeldSet.add(meld);
                searchMeldSets(handCards, allMelds, currentMeldSet, bestMeldSets, minDeadwood, seenSets);
                currentMeldSet.remove(currentMeldSet.size() - 1); // backtrack
            }
        }
    }

    /**
     * Checks if a new meld overlaps with any existing melds in the set.
     */
    private static boolean overlaps(List<ArrayList<Card>> meldSet, List<Card> meld) {
        for (ArrayList<Card> existing : meldSet) {
            for (Card c : meld) {
                if (existing.contains(c)) return true;
            }
        }
        return false;
    }
}
