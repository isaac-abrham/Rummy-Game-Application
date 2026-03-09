package rummy;

import ch.aplu.jcardgame.*;
import java.util.*;

public class SetMeld extends Meld {

    private final Hand hand;

    public SetMeld(Hand cards) {
        super(cards);
        this.hand = cards;
    }

    @Override
    public ArrayList<ArrayList<Card>> findMeld() {
        ArrayList<ArrayList<Card>> allSets = new ArrayList<>();

        // Group cards by rank
        Map<Rank, List<Card>> cardsByRank = new HashMap<>();
        for (Card c : hand.getCardList()) {
            Rank rank = (Rank) c.getRank();
            cardsByRank.computeIfAbsent(rank, k -> new ArrayList<>()).add(c);
        }

        // For each rank, build all sets of size >= 3
        for (Map.Entry<Rank, List<Card>> entry : cardsByRank.entrySet()) {
            List<Card> rankCards = entry.getValue();

            if (rankCards.size() >= 3) {
                allSets.addAll(generateAll(rankCards));
            }
        }

        return allSets;
    }

    // Helper: generate all combinations of 3 or 4 cards (different suits) for a given rank
    public ArrayList<ArrayList<Card>> generateAll(List<Card> rankCards) {
        ArrayList<ArrayList<Card>> result = new ArrayList<>();

        int n = rankCards.size();
        // 3-card sets
        if (n >= 3) {
            for (int i = 0; i < n - 2; i++) {
                for (int j = i + 1; j < n - 1; j++) {
                    for (int k = j + 1; k < n; k++) {
                        ArrayList<Card> set = new ArrayList<>();
                        set.add(rankCards.get(i));
                        set.add(rankCards.get(j));
                        set.add(rankCards.get(k));
                        result.add(set);
                    }
                }
            }
        }
        // 4-card sets
        if (n == 4) {
            result.add(new ArrayList<>(rankCards));
        }

        return result;
    }
}
