package rummy;

import ch.aplu.jcardgame.*;
import java.util.*;

public class SmartPlayerTest {
    public static void main(String[] args) {
        // 1. Create a standard deck
        Deck deck = new Deck(Suit.values(), Rank.values(), "cover");

        // 2. Get the cards in a hand
        Hand deckHand = deck.toHand(false);
        deckHand.sort(Hand.SortType.SUITPRIORITY, true);

        // 3. Create hands for testing
        Hand computerHand = new Hand(deck);
        Hand discardPile = new Hand(deck);

        // Deal 10 cards to computer
        List<Card> cards = deckHand.getCardList();
        for (int i = 0; i < 10; i++) {
            Card c = cards.get(i);
            deckHand.remove(c, false);
            computerHand.insert(c, false);
        }

        // Put one card in discard pile to start
        Card topDiscard = cards.get(10);
        deckHand.remove(topDiscard, false);
        discardPile.insert(topDiscard, false);

        // 4. Create the SmartComputerPlayer
        SmartComputerPlayer smartPlayer = new SmartComputerPlayer(computerHand, deck, discardPile);

        // 5. Print starting hand
        System.out.println("Starting hand:");
        computerHand.getCardList().forEach(c -> System.out.print(c + " "));
        System.out.println();

        // 6. Draw a card
        Card drawn = smartPlayer.drawCard();
        System.out.println("Drawn card: " + drawn);

        // 7. Discard a card
        Card discarded = smartPlayer.discardCard();
        System.out.println("Discarded card: " + discarded);

        // 8. Declare (Rummy / Knock / End Turn)
        String action = smartPlayer.declare();
        System.out.println("Declaration: " + action);

        // 9. Print final hand
        System.out.println("Final hand:");
        computerHand.getCardList().forEach(c -> System.out.print(c + " "));
        System.out.println();

        // 10. Print discard pile
        System.out.println("Discard pile:");
        discardPile.getCardList().forEach(c -> System.out.print(c + " "));
        System.out.println();
    }
}
