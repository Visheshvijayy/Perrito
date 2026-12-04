package com.example.virtualpetgame;

public class Pet {

    private String name;
    private String type;
    private int hunger;
    private int happiness;
    private int energy;
    private int cleanliness;

    // NEW: Health & Sickness System
    private int health;
    private boolean isSick;

    private int strikes;
    private int player1Interactions;
    private int player2Interactions;

    // NEW: Achievement Trackers
    private int timesFed = 0;
    private int timesBathed = 0;

    private String player1Name = "Partner 1";
    private String player2Name = "Partner 2";

    public Pet(String name, String type) {
        this.name = name;
        this.type = type;
        this.hunger = 50;
        this.happiness = 50;
        this.energy = 50;
        this.cleanliness = 100;
        this.health = 100;
        this.isSick = false;
        this.strikes = 0;
        this.player1Interactions = 0;
        this.player2Interactions = 0;
    }

    public void feed(int playerNum) {
        hunger -= 15;
        happiness += 5;
        timesFed++;
        trackPlayerEffort(playerNum);
        limitStats();
    }

    public void play(int playerNum) {
        if (isSick) { happiness -= 10; energy -= 20; } // Can't play well if sick!
        else { happiness += 15; energy -= 15; }
        hunger += 10;
        cleanliness -= 15;
        trackPlayerEffort(playerNum);
        limitStats();
    }

    public void sleep(int playerNum) {
        energy += 30;
        hunger += 5;
        if (!isSick) health += 10;
        trackPlayerEffort(playerNum);
        limitStats();
    }

    public void bathe(int playerNum) {
        cleanliness = 100;
        happiness += 5;
        timesBathed++;
        trackPlayerEffort(playerNum);
        limitStats();
    }

    // NEW: Heal action
    public void heal(int playerNum) {
        isSick = false;
        health += 40;
        happiness -= 10; // Pets hate medicine
        trackPlayerEffort(playerNum);
        limitStats();
    }

    public void decay() {
        hunger += 3;
        energy -= 2;
        happiness -= 2;
        cleanliness -= 3;

        // NEW: Sickness Logic (Gets sick if dirty or starving)
        if ((cleanliness < 30 || hunger > 80) && Math.random() < 0.15) {
            isSick = true;
        }

        if (isSick) {
            health -= 8;
            happiness -= 5;
        }

        limitStats();
        checkEmergencies();
    }

    private void trackPlayerEffort(int playerNum) {
        if (playerNum == 1) player1Interactions++;
        else if (playerNum == 2) player2Interactions++;
    }

    private void limitStats() {
        hunger = Math.max(0, Math.min(100, hunger));
        happiness = Math.max(0, Math.min(100, happiness));
        energy = Math.max(0, Math.min(100, energy));
        cleanliness = Math.max(0, Math.min(100, cleanliness));
        health = Math.max(0, Math.min(100, health));
    }

    private void checkEmergencies() {
        if (hunger >= 100) { strikes++; hunger = 80; }
        if (happiness <= 0) { strikes++; happiness = 20; }
        if (energy <= 0) { strikes++; energy = 20; }
        if (health <= 0) { strikes += 2; health = 30; isSick = false; } // Big penalty for zero health
    }

    // Getters
    public String getType() { return type; }
    public String getName() { return name; }
    public int getHunger() { return hunger; }
    public int getHappiness() { return happiness; }
    public int getEnergy() { return energy; }
    public int getCleanliness() { return cleanliness; }
    public int getHealth() { return health; }
    public boolean isSick() { return isSick; }
    public int getStrikes() { return strikes; }

    // Achievement Getters
    public int getTimesFed() { return timesFed; }
    public int getTimesBathed() { return timesBathed; }

    public int getPlayer1Score() { return player1Interactions; }
    public int getPlayer2Score() { return player2Interactions; }
    public String getPlayer1Name() { return player1Name; }
    public String getPlayer2Name() { return player2Name; }
}