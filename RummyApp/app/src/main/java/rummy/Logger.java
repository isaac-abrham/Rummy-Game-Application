package rummy;

import ch.aplu.jcardgame.*;

import java.util.List;
import java.util.stream.Collectors;

public class Logger {

    private final StringBuilder logResult = new StringBuilder();

    public String cardDescriptionForLog(Card card) {
        Rank cardRank = (Rank) card.getRank();
        Suit cardSuit = (Suit) card.getSuit();
        return cardRank.getCardLog() + cardSuit.getSuitShortHand();
    }


    public void addRoundInfoToLog(int roundNumber) {
        logResult.append("\n");
        logResult.append("Round").append(roundNumber).append(":");
    }

    public void addTurnInfoToLog(int turnNumber) {
        logResult.append("\n");
        logResult.append("Turn").append(turnNumber).append(":");
    }

    public void addCardPlayedToLog(int player, Card discardCard, Card pickupCard, String action) {
        logResult.append("P" + player + "-");
        logResult.append(cardDescriptionForLog(pickupCard) + "-");
        logResult.append(cardDescriptionForLog(discardCard));
        if (action != null) {
            logResult.append("-" + action);
        }

        logResult.append(",");
    }

}
