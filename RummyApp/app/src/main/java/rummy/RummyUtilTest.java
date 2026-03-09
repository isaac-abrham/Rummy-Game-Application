package rummy;

import ch.aplu.jcardgame.*;
import java.util.*;

public class RummyUtilTest {

    public static void main(String[] args) {
        // Step 1: Create a deck (needed to construct Cards)
        Deck deck = new Deck(Suit.values(), Rank.values(), "cover");

        // Step 2: Manually create a hand
        ArrayList<Card> hand = new ArrayList<>();

        hand.add(new Card(deck, Suit.SPADES, Rank.TWO));
        hand.add(new Card(deck, Suit.SPADES, Rank.ACE));
        hand.add(new Card(deck, Suit.SPADES, Rank.THREE));

        hand.add(new Card(deck, Suit.HEARTS, Rank.TWO));
        hand.add(new Card(deck, Suit.HEARTS, Rank.ACE));
        hand.add(new Card(deck, Suit.HEARTS, Rank.THREE));

        hand.add(new Card(deck, Suit.DIAMONDS, Rank.ACE));
        hand.add(new Card(deck, Suit.DIAMONDS, Rank.THREE));
        hand.add(new Card(deck, Suit.DIAMONDS, Rank.FOUR));
        hand.add(new Card(deck, Suit.DIAMONDS, Rank.FIVE));
        hand.add(new Card(deck, Suit.DIAMONDS, Rank.KING));
        hand.add(new Card(deck, Suit.DIAMONDS, Rank.SIX));

        hand.add(new Card(deck, Suit.CLUBS, Rank.KING));
        // Step 2.5: Print all cards currently in hand
                System.out.println("Current hand cards:");
                for (Card c : hand) {
                    System.out.println(c.getRank() + " of " + c.getSuit());
                }

        // Step 3: Print all possible melds
        ArrayList<ArrayList<Card>> allMelds = MeldUtil.cardsToAllMelds(hand, deck);
        System.out.println("All possible melds found:");
        for (ArrayList<Card> meld : allMelds) {
            System.out.print("Meld: ");
            for (Card c : meld) {
                System.out.print(c.getRank() + " of " + c.getSuit() + ", ");
            }
            System.out.println();
        }

        // Step 4: Find all best meld sets
        ArrayList<ArrayList<ArrayList<Card>>> bestMeldSets = RummyUtil.cardsToBestMeldSets(hand, deck);

        // Step 5: Print results
        System.out.println("\nNumber of best meld sets found: " + bestMeldSets.size());

        for (int i = 0; i < bestMeldSets.size(); i++) {
            ArrayList<ArrayList<Card>> meldSet = bestMeldSets.get(i);
            System.out.println("\nMeld Set " + (i + 1) + ":");

            // Print each meld
            for (ArrayList<Card> meld : meldSet) {
                System.out.print("Meld: ");
                for (Card c : meld) {
                    System.out.print(c.getRank() + " of " + c.getSuit() + ", ");
                }
                System.out.println();
            }

            // Compute and print deadwood
            List<Card> deadwoodCards = getDeadwoodCards(meldSet, hand);
            int deadwoodPoints = getDeadwoodPoints(deadwoodCards);
            System.out.print("Deadwood cards: ");
            for (Card c : deadwoodCards) {
                System.out.print(c.getRank() + " of " + c.getSuit() + ", ");
            }
            System.out.println("\nDeadwood points: " + deadwoodPoints);
        }
    }

    // Return the deadwood cards (cards not in any meld)
    private static List<Card> getDeadwoodCards(ArrayList<ArrayList<Card>> meldSet, ArrayList<Card> handCards) {
        Set<String> meldCardIds = new HashSet<>();
        for (ArrayList<Card> meld : meldSet) {
            for (Card c : meld) {
                String id = c.getSuit() + "-" + c.getRankId();
                meldCardIds.add(id);
                System.out.println("Meld contains: " + id); // DEBUG
            }
        }

        List<Card> deadwoodCards = new ArrayList<>();
        for (Card c : handCards) {
            String id = c.getSuit() + "-" + c.getRankId();
            if (!meldCardIds.contains(id)) {
                deadwoodCards.add(c);
                System.out.println("Deadwood found: " + id); // DEBUG
            }
        }
        return deadwoodCards;
    }

    private static int getDeadwoodPoints(List<Card> cards) {
        int points = 0;
        for (Card c : cards) {
            Rank rank = (Rank) c.getRank();
            int value = rank.getShortHandValue();
            // face cards capped at 10
            points += Math.min(value, 10);
            System.out.println("Deadwood card: " + c.getRank() + " of " + c.getSuit() + " = " + ((value > 10) ? 10 : value) + " points");
        }
        return points;
    }
}
