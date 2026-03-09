package rummy;

import ch.aplu.jcardgame.*;
import java.util.ArrayList;

public class KnockAction {

    private static final int MAX_DEADWOOD_POINTS = 10;

    /**
     * Check if a hand is valid for knocking (deadwood ≤ 10)
     * @param handCards the list of cards in hand
     * @param deck the deck used to create hands
     * @return true if the hand can knock
     */
    public static boolean isValid(ArrayList<Card> handCards, Deck deck) {
        if (handCards.isEmpty()) return false;

        ArrayList<ArrayList<Card>> allMelds = MeldUtil.cardsToAllMelds(handCards, deck);

        // Find the minimum deadwood points after forming melds
        int deadwoodPoints = calculateMinimumDeadwood(handCards, allMelds);

        return deadwoodPoints <= MAX_DEADWOOD_POINTS;
    }

    /**
     * Recursively calculate the minimum deadwood points after forming melds
     */
    private static int calculateMinimumDeadwood(ArrayList<Card> remainingCards, ArrayList<ArrayList<Card>> allMelds) {
        if (remainingCards.isEmpty()) return 0;

        int minDeadwood = Integer.MAX_VALUE;

        for (ArrayList<Card> meld : allMelds) {
            if (remainingCards.containsAll(meld)) {
                ArrayList<Card> nextRemaining = new ArrayList<>(remainingCards);
                nextRemaining.removeAll(meld);

                int deadwood = calculateMinimumDeadwood(nextRemaining, allMelds);
                minDeadwood = Math.min(minDeadwood, deadwood);
            }
        }

        // If no meld can be formed, all remaining cards are deadwood
        if (minDeadwood == Integer.MAX_VALUE) {
            int points = 0;
            for (Card c : remainingCards) {
                points += getCardPoint(c);
            }
            return points;
        }

        return minDeadwood;
    }

    /**
     * Calculate deadwood points of a card
     * Face cards (J,Q,K) = 10 points, A = 1 point, numbered cards = their rank
     */
    /**
     * Calculate deadwood points of a card
     * Face cards (J, Q, K) = 10 points, Ace = 1 point, numbered cards = their rank
     */
    private static int getCardPoint(Card c) {
        Rank rank = (Rank) c.getRank();

        switch (rank) {
            case ACE:
                return 1;
            case TWO:
                return 2;
            case THREE:
                return 3;
            case FOUR:
                return 4;
            case FIVE:
                return 5;
            case SIX:
                return 6;
            case SEVEN:
                return 7;
            case EIGHT:
                return 8;
            case NINE:
                return 9;
            case TEN:
            case JACK:
            case QUEEN:
            case KING:
                return 10;
            default:
                return 0; // should never happen
        }
    }


}
