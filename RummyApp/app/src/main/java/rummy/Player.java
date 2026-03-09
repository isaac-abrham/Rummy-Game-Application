package rummy;

abstract class Player {
    abstract void takeTurn();
}

// Concrete AI players
class RandomAIPlayer extends Player {
    @Override
    void takeTurn() {
        System.out.println("Random AI taking a turn...");
    }
}

class SmartAIPlayer extends Player {
    @Override
    void takeTurn() {
        System.out.println("Smart AI taking a turn...");
    }
}