package rummy;

import ch.aplu.jcardgame.*;
import java.util.ArrayList;

public class MeldUtil {

    /**
     * Given a list of cards, return all possible melds (runs and sets)
     */
    public static ArrayList<ArrayList<Card>> cardsToAllMelds(ArrayList<Card> cards, Deck deck) {
        ArrayList<ArrayList<Card>> allMelds = new ArrayList<>();

        if (cards.isEmpty()) return allMelds;

        Hand tempHand = new Hand(deck);
        for (Card c : cards) {
            tempHand.insert(c, false); // false = face down
        }

        RunMeld runMeld = new RunMeld(tempHand);
        allMelds.addAll(runMeld.findMeld());

        SetMeld setMeld = new SetMeld(tempHand);
        allMelds.addAll(setMeld.findMeld());

        return allMelds;
    }
}