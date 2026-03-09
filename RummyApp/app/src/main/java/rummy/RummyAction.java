package rummy;

import ch.aplu.jcardgame.*;
import java.util.ArrayList;

public class RummyAction {

    /**
     * Check if a given hand is a valid Rummy hand
     * @param handCards the list of cards in the hand
     * @param deck the deck used to create hands
     * @return true if the hand is a valid Rummy hand
     */
    public static boolean isValid(ArrayList<Card> handCards, Deck deck) {
        if (handCards.isEmpty()) return false;

        ArrayList<ArrayList<Card>> allMelds = MeldUtil.cardsToAllMelds(handCards, deck);

        // Use recursive backtracking to see if all cards can be grouped into melds
        return canFormAllMelds(handCards, allMelds);
    }

    /**
     * Recursively check if all cards can be formed into melds
     */
    private static boolean canFormAllMelds(ArrayList<Card> remainingCards, ArrayList<ArrayList<Card>> allMelds) {
        if (remainingCards.isEmpty()) return true;

        for (ArrayList<Card> meld : allMelds) {
            if (remainingCards.containsAll(meld)) {
                // Remove meld cards from remaining
                ArrayList<Card> nextRemaining = new ArrayList<>(remainingCards);
                nextRemaining.removeAll(meld);

                if (canFormAllMelds(nextRemaining, allMelds)) {
                    return true;
                }
            }
        }

        return false; // no valid combination found
    }
}
