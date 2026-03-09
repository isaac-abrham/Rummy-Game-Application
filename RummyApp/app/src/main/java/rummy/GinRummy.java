package rummy;

import ch.aplu.jcardgame.*;
import ch.aplu.jgamegrid.Actor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

public class GinRummy extends GameMode {

    private static final int MAX_DEADWOOD_KNOCK = 10;

    public GinRummy(Properties properties) {
        super(properties);
        nbStartCards = 10;
    }

    public String runApp() {
        setTitle("Gin Rummy (V" + version + ")");
        setStatusText("Initializing...");
        initScores();
        initScore();
        setupButtons();

        currentRound = 0;
        boolean isContinue = true;

        while (isContinue) {
            initRound();
            isContinue = playARound(); // play a round

            if (roundWinner != -1) {
                // Player went Gin or Knocked
                for (int i = 0; i < nbPlayers; i++) {
                    if (i != roundWinner) {
                        int roundScore = calculateDeadwoodPoints(hands[i]);
                        scores[roundWinner] += roundScore;
                    }
                    updateScore(i);
                    System.out.println("Round " + currentRound + " - Player " + i +
                            " deadwood: " + (i != roundWinner ? calculateDeadwoodPoints(hands[i]) : 0) +
                            " | Total score: " + scores[i]);
                }
            }

            addRoundEndToLog(currentRound, scores[0], scores[1]);
            currentRound++;
        }

        // Determine winners
        int maxScore = Arrays.stream(scores).max().orElse(0);
        List<Integer> winners = new ArrayList<>();
        for (int i = 0; i < nbPlayers; i++) {
            if (scores[i] == maxScore) winners.add(i);
        }

        String winText;
        if (winners.size() == 1) {
            winText = "Game over. Winner is player: " + winners.get(0);
        } else {
            winText = "Game Over. Drawn winners are players: " +
                    winners.stream().map(String::valueOf).collect(Collectors.joining(", "));
        }

        addActor(new Actor("sprites/gameover.gif"), textLocation);
        setStatusText(winText);
        refresh();
        addEndOfGameToLog(winners);

        System.out.println("\n======= DEBUG LOG RESULT =======");
        System.out.println(logResult.toString());
        System.out.println("======= END DEBUG LOG RESULT =======\n");

        return logResult.toString();
    }

    @Override
    public boolean playARound() {
        int nextPlayer = HUMAN_PLAYER_INDEX;
        addRoundInfoToLog(currentRound); // keep round info if needed
        addPlayerCardsToLog();            // optionally log initial hands
        int turnCount = 0;
        boolean isContinue = true;
        setupPlayerAutoMovements();

        // Log initial hands
        logResult.append("Initial Cards:");
        for (int i = 0; i < nbPlayers; i++) {
            logResult.append("P").append(i).append("-");
            List<Card> handCards = hands[i].getCardList();
            for (int j = 0; j < handCards.size(); j++) {
                logResult.append(cardToString(handCards.get(j)));
                if (j != handCards.size() - 1) logResult.append(",");
            }
            if (i != nbPlayers - 1) logResult.append("-");
        }
        logResult.append("\n");

        while (isContinue) {
            turnCount++;
            logResult.append("Turn").append(turnCount).append(":\n");
            roundWinner = -1;

            for (int j = 0; j < nbPlayers; j++) {
                Hand hand = hands[nextPlayer];

                // --- Auto player moves ---
                if (isAuto) {
                    int nextPlayerAutoIndex = autoIndexHands[nextPlayer];
                    List<String> nextPlayerMovement = playerAutoMovements.get(nextPlayer);
                    boolean hasRunAuto = false;

                    if (nextPlayerMovement.size() > nextPlayerAutoIndex) {
                        String nextMovement = nextPlayerMovement.get(nextPlayerAutoIndex);
                        if (!nextMovement.isEmpty()) {
                            hasRunAuto = true;
                            autoIndexHands[nextPlayer]++;

                            setStatus("Player " + nextPlayer + " is playing");

                            List<CardAction> cardActions = getActionFromAutoMovement(nextMovement);
                            CardAction firstAction = cardActions.get(0);
                            Card selectedCard = getCardElementFromAutoMovement(hand, nextMovement);
                            Card drawnCard = null;

                            if (firstAction == CardAction.DISCARD) {
                                drawnCard = processTopCardFromPile(discard, hand);
                                discardCardFromHand(selectedCard, hand);
                            } else if (firstAction == CardAction.STOCKPILE) {
                                drawnCard = processTopCardFromPile(pack, hand);
                                discardCardFromHand(selectedCard, hand);
                            }

                            // Log the turn
                            logResult.append("P").append(nextPlayer)
                                    .append("-").append(cardToString(selectedCard));
                            if (drawnCard != null)
                                logResult.append("-").append(cardToString(drawnCard));
                            if (cardActions.size() > 1)
                                logResult.append("-").append(cardActions.get(1).name());
                            logResult.append("\n");

                            // Check for round-ending actions
                            if (cardActions.size() > 1) {
                                CardAction secondAction = cardActions.get(1);
                                if (secondAction == CardAction.RUMMY ||
                                        secondAction == CardAction.GIN ||
                                        secondAction == CardAction.KNOCK) {
                                    roundWinner = nextPlayer;
                                    isContinue = false;
                                    setStatus("Player " + nextPlayer + " ended the round with " + secondAction.name());
                                    break;
                                }
                            }
                        }
                    }

                    if (!hasRunAuto) {
                        processNonAutoPlaying(nextPlayer, hand);
                    }
                }

                // --- Manual player ---
                if (!isAuto) {
                    processNonAutoPlaying(nextPlayer, hand);
                }

                // --- Stockpile empty ---
                if (pack.isEmpty()) {
                    setStatus("Stockpile exhausted. Round ends.");
                    isContinue = false;
                    break;
                }

                // Next player
                nextPlayer = (nextPlayer + 1) % nbPlayers;
            }
        }

        // --- Round ended, calculate deadwood scores ---
        if (roundWinner != -1) {
            for (int i = 0; i < nbPlayers; i++) {
                int deadwood = (i != roundWinner) ? calculateDeadwoodPoints(hands[i]) : 0;
                if (i != roundWinner) scores[roundWinner] += deadwood;
                logResult.append("Round").append(currentRound)
                        .append(":P").append(i)
                        .append("-deadwood:").append(deadwood)
                        .append("|Total:").append(scores[i])
                        .append("\n");
            }
        }

        // --- Round end ---
        logResult.append("Round").append(currentRound).append(" End:")
                .append("P0-").append(scores[0]).append(",")
                .append("P1-").append(scores[1]).append("\n");

        currentRound++;

        // --- Check if game over ---
        int maxScore = Arrays.stream(scores).max().orElse(0);
        return maxScore < 100;
    }

    // Helper to format card
    private String cardToString(Card c) {
        Rank rank = (Rank) c.getRank();
        String rankStr = switch (rank) {
            case ACE -> "1";
            case JACK -> "11";
            case QUEEN -> "12";
            case KING -> "13";
            default -> String.valueOf(rank.getShortHandValue());
        };
        return rankStr + c.getSuit().toString().charAt(0);
    }





    /**
     * Calculate deadwood points in a hand after forming melds
     */
    private int calculateDeadwoodPoints(Hand hand) {
        ArrayList<Card> handCards = new ArrayList<>(hand.getCardList());
        ArrayList<ArrayList<Card>> allMelds = MeldUtil.cardsToAllMelds(handCards, deck);

        ArrayList<Card> remainingCards = getRemainingDeadwood(handCards, allMelds);

        int deadwood = 0;
        for (Card card : remainingCards) {
            deadwood += getCardPoint(card);
        }
        return deadwood;
    }

    /**
     * Return the cards that are NOT in any meld combination
     */
    private ArrayList<Card> getRemainingDeadwood(ArrayList<Card> handCards, ArrayList<ArrayList<Card>> allMelds) {
        // Simple greedy approach: remove melds sequentially to minimize deadwood
        ArrayList<Card> remaining = new ArrayList<>(handCards);

        for (ArrayList<Card> meld : allMelds) {
            if (remaining.containsAll(meld)) {
                remaining.removeAll(meld);
            }
        }

        return remaining;
    }

    /**
     * Calculate deadwood points of a single card
     */
    private int getCardPoint(Card c) {
        Rank rank = (Rank) c.getRank();
        switch (rank) {
            case ACE: return 1;
            case TWO: return 2;
            case THREE: return 3;
            case FOUR: return 4;
            case FIVE: return 5;
            case SIX: return 6;
            case SEVEN: return 7;
            case EIGHT: return 8;
            case NINE: return 9;
            case TEN:
            case JACK:
            case QUEEN:
            case KING: return 10;
            default: return 0;
        }
    }

    /**
     * Check if a hand can go Gin (all cards in melds, 0 deadwood)
     */
    public boolean canGoGin(Hand hand) {
        return calculateDeadwoodPoints(hand) == 0;
    }

    /**
     * Check if a hand can Knock (deadwood ≤ 10)
     */
    public boolean canKnock(Hand hand) {
        return calculateDeadwoodPoints(hand) <= MAX_DEADWOOD_KNOCK;
    }
}

