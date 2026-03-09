package rummy;

import ch.aplu.jcardgame.*;
import java.util.*;
import java.util.stream.Collectors;


public class SmartComputerPlayer {

    private Hand hand;
    private Hand discardPile;
    private Deck stockPile;

    public SmartComputerPlayer(Hand hand, Deck stockPile, Hand discardPile) {
        this.hand = hand;
        this.stockPile = stockPile;
        this.discardPile = discardPile;
    }

    public Card drawCard() {
        Card topDiscard = discardPile.isEmpty() ? null : discardPile.getLast();

        // Evaluate the top of discard pile
        if (topDiscard != null && satisfiesAnyCriterion(topDiscard)) {
            discardPile.remove(topDiscard, false);
            hand.insert(topDiscard, false);
            sortHand();
            return topDiscard;
        }

        // Drawing from stockPile
        Card drawn = stockPile.toHand(false).getLast();
        hand.insert(drawn, false);
        sortHand();

        // Evaluate drawn card
        if (!satisfiesAnyCriterion(drawn)) {
            hand.remove(drawn, false);
            discardPile.insert(drawn, false);
            return null;
        }
        return drawn;
    }

    // Decide which card to discard
    public Card discardCard() {
        List<Card> deadwood = getDeadwoodCards(hand);
        Map<Card, Integer> criteriaCount = new HashMap<>();
        for (Card c : deadwood) {
            criteriaCount.put(c, criteriaSatisfied(c));
        }

        // Find cards that satisfy our least criteria
        int minCriteria = Collections.min(criteriaCount.values());
        List<Card> candidates = new ArrayList<>();
        for (Card c : criteriaCount.keySet()) {
            if (criteriaCount.get(c) == minCriteria) candidates.add(c);
        }

        // Tie-breaker: the least frequent suit, then highest rank
        Card toDiscard = candidates.get(0);
        for (Card c : candidates) {
            int currentRank = ((Rank) toDiscard.getRank()).getShortHandValue();
            int challengerRank = ((Rank) c.getRank()).getShortHandValue();
            if (challengerRank > currentRank) toDiscard = c;
        }

        hand.remove(toDiscard, false);
        discardPile.insert(toDiscard, false);
        sortHand();
        return toDiscard;
    }

    // our helper methods
    private void sortHand() {
        List<Card> cards = hand.getCardList();
        cards.sort(Comparator.comparing((Card c) -> c.getSuit().ordinal())
                .thenComparing(c -> ((Rank) c.getRank()).getShortHandValue()));
    }

    private boolean satisfiesAnyCriterion(Card card) {
        return criterion1(card) || criterion2(card) ||
                criterion3(card) || criterion4(card);
    }

    private int criteriaSatisfied(Card card) {
        int count = 0;
        if (criterion1(card)) count++;
        if (criterion2(card)) count++;
        if (criterion3(card)) count++;
        if (criterion4(card)) count++;
        return count;
    }

    private boolean criterion1(Card card) {
        // Immediate meld
        List<Card> sameRank = hand.getCardList().stream()
                .filter(c -> c != card && c.getRank() == card.getRank())
                .collect(Collectors.toList());
        List<Card> sameSuit = hand.getCardList().stream()
                .filter(c -> c != card && c.getSuit() == card.getSuit())
                .collect(Collectors.toList());

        return sameRank.size() >= 2 || formsRun(card, sameSuit);
    }

    private boolean formsRun(Card card, List<Card> sameSuit) {
        if (sameSuit.size() < 2) return false;
        List<Integer> ranks = sameSuit.stream()
                .map(c -> ((Rank) c.getRank()).getShortHandValue())
                .sorted()
                .collect(Collectors.toList());
        int value = ((Rank) card.getRank()).getShortHandValue();
        for (int i = 0; i < ranks.size() - 1; i++) {
            if ((ranks.get(i + 1) - ranks.get(i) == 1 && (value == ranks.get(i) - 1 || value == ranks.get(i + 1) + 1))
                    || value == ranks.get(i) || value == ranks.get(i + 1)) {
                return true;
            }
        }
        return false;
    }

    private boolean criterion2(Card card) {
        // Decrease min rank gap
        List<Card> sameSuit = hand.getCardList().stream()
                .filter(c -> c.getSuit() == card.getSuit())
                .collect(Collectors.toList());
        if (sameSuit.size() <= 1) return true;

        List<Integer> ranks = sameSuit.stream()
                .map(c -> ((Rank) c.getRank()).getShortHandValue())
                .sorted()
                .collect(Collectors.toList());

        int minGap = Integer.MAX_VALUE;
        for (int i = 0; i < ranks.size() - 1; i++) {
            minGap = Math.min(minGap, ranks.get(i + 1) - ranks.get(i) - 1);
        }

        ranks.add(((Rank) card.getRank()).getShortHandValue());
        Collections.sort(ranks);
        int newMinGap = Integer.MAX_VALUE;
        for (int i = 0; i < ranks.size() - 1; i++) {
            newMinGap = Math.min(newMinGap, ranks.get(i + 1) - ranks.get(i) - 1);
        }

        return newMinGap < minGap;
    }

    private boolean criterion3(Card card) {
        // Increase max cards of a suit
        Map<Suit, Long> suitCount = hand.getCardList().stream()
                .collect(Collectors.groupingBy(c -> (Suit) c.getSuit(), Collectors.counting()));
        long maxBefore = suitCount.values().stream().mapToLong(v -> v).max().orElse(0);
        suitCount.put((Suit) card.getSuit(), suitCount.getOrDefault(card.getSuit(), 0L) + 1);
        long maxAfter = suitCount.values().stream().mapToLong(v -> v).max().orElse(0);
        return maxAfter > maxBefore;
    }

    private boolean criterion4(Card card) {
        // Increase deadwood rank duplicates
        List<Card> deadwood = getDeadwoodCards(hand);
        long countBefore = deadwood.stream().filter(c -> c.getRank() == card.getRank()).count();
        return countBefore >= 2;
    }

    private Card tieBreaker(Card current, Card challenger, List<Card> deadwood) {
        Map<Suit, Long> freq = deadwood.stream().collect(Collectors.groupingBy(c -> (Suit) c.getSuit(), Collectors.counting()));
        long currentFreq = freq.getOrDefault(current.getSuit(), 0L);
        long challengerFreq = freq.getOrDefault(challenger.getSuit(), 0L);

        if (challengerFreq < currentFreq) return challenger;
        if (challengerFreq == currentFreq) {
            int currentRank = ((Rank) current.getRank()).getShortHandValue();
            int challengerRank = ((Rank) challenger.getRank()).getShortHandValue();
            if (challengerRank > currentRank) return challenger;
        }
        return current;
    }

    private List<Card> getDeadwoodCards(Hand hand) {
        List<Card> cards = new ArrayList<>(hand.getCardList());
        List<Card> deadwood = new ArrayList<>(cards);

        // 1. Find sets (same rank, different suits)
        Map<Integer, List<Card>> rankGroups = new HashMap<>();
        for (Card card : cards) {
            int rankValue = ((Rank) card.getRank()).getShortHandValue();
            rankGroups.computeIfAbsent(rankValue, k -> new ArrayList<>()).add(card);
        }

        for (List<Card> group : rankGroups.values()) {
            if (group.size() >= 3) {
                // Remove set cards from deadwood
                deadwood.removeAll(group);
            }
        }

        // 2. Find consecutive ranks of same suit
        Map<Suit, List<Card>> suitGroups = new HashMap<>();
        for (Card card : cards) {
            Suit suit = (Suit) card.getSuit();
            suitGroups.computeIfAbsent(suit, k -> new ArrayList<>()).add(card);
        }

        for (List<Card> suitGroup : suitGroups.values()) {
            if (suitGroup.size() < 3) continue;

            // sort by rank
            suitGroup.sort(Comparator.comparingInt(c -> ((Rank) c.getRank()).getShortHandValue()));

            List<Card> run = new ArrayList<>();
            run.add(suitGroup.get(0));

            for (int i = 1; i < suitGroup.size(); i++) {
                int prevRank = ((Rank) suitGroup.get(i - 1).getRank()).getShortHandValue();
                int currRank = ((Rank) suitGroup.get(i).getRank()).getShortHandValue();

                if (currRank == prevRank + 1) {
                    run.add(suitGroup.get(i));
                } else {
                    if (run.size() >= 3) deadwood.removeAll(run);
                    run = new ArrayList<>();
                    run.add(suitGroup.get(i));
                }
            }
            if (run.size() >= 3) deadwood.removeAll(run);
        }

        return deadwood;
    }

    private ArrayList<Card> getDeadwoodCards(List<Card> cards, ArrayList<ArrayList<Card>> meldSet) {
        ArrayList<Card> deadwood = new ArrayList<>(cards);

        for (ArrayList<Card> meld : meldSet) {
            deadwood.removeAll(meld);
        }

        return deadwood;
    }


    public String declare() {
        ArrayList<ArrayList<ArrayList<Card>>> bestSets =
                RummyUtil.cardsToBestMeldSets(new ArrayList<>(hand.getCardList()), stockPile);
        ArrayList<ArrayList<Card>> bestMeldSet = bestSets.get(0);
        ArrayList<Card> deadwood = getDeadwoodCards(new ArrayList<>(hand.getCardList()), bestMeldSet);
        int deadwoodPoints = deadwood.stream()
                .mapToInt(c -> ((Rank) c.getRank()).getShortHandValue())
                .sum();

        if (deadwood.isEmpty()) {
            return "RUMMY"; // or "GIN"
        } else if (deadwoodPoints <= 7) {
            return "KNOCK";
        } else {
            return "END_TURN";
        }
    }
}



