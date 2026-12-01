package game;
import gui.MonsterBattleGUI;
import java.util.ArrayList;

public class Game {
    
    // The window. You call its methods; you never need to open src/gui.
    private MonsterBattleGUI gui;
    
    // Game state: change these, then tell the gui.
    private ArrayList<Monster> monsters;
    private ArrayList<Item> inventory;
    private int playerHealth;
    private int shield = 0;
    private final int shieldUp = 10;
    private int maxHealth;
    private int regenerationAmount = 0;
    
    public static void main(String[] args) {
        // main is static, so it makes one Game object to play (Unit 3.7).
        Game game = new Game();
        game.play();
    }
    
    public void play() {
        setupGame();
        gameLoop();
    }

    // ACCESSORS
    public MonsterBattleGUI getGUI() {
        return gui;
    }

    public ArrayList<Monster> getMonsters() {
        return monsters;
    }
    
    private void setupGame() {
        // Create the GUI
        gui = new MonsterBattleGUI("Ben's Monster Battle");
        
        maxHealth = 100;  // Change this if you want
        playerHealth = 75;
        gui.setPlayerMaxHealth(maxHealth);
        gui.updatePlayerHealth(playerHealth);
        
        monsters = new ArrayList<>();

        for(int i = 0 ; i < (Math.random()*2)+3; i++) {
            int monsterType = (int)(Math.random()*3) + 1;
            if (monsterType == 1) {
                monsters.add(new Monster(this));
            }
            else if (monsterType == 2) {
                monsters.add(new Monster(this, "pfundstein", i));
            }
            else if (monsterType == 3) {
                monsters.add(new Monster(this, "Lebron", i)); 
            }
        }
        gui.updateMonsters(monsters);

        for (Monster m: monsters) {
            m.startMessages();
        }
        
        inventory = new ArrayList<>();
        gui.updateInventory(inventory);
        addBomb(10);
        addHealthPotion(10);
        addShieldPotion(15);
        addRegenerationPotion(2);
        
        String[] buttons = {"Attack", "Defend", "Heal", "Use Item"};
        gui.setActionButtons(buttons);
        
        // Welcome message
        gui.displayMessage("Battle Start! Choose your action.");
    }
    
    // Player turn, then monster turn, until one side is gone.
    private void gameLoop() {
        // Keep playing while monsters alive and player alive
        while (countLivingMonsters() > 0 && playerHealth > 0) {
            
            // PLAYER'S TURN
            playerHealth = Math.min(maxHealth, playerHealth + regenerationAmount);
            gui.updatePlayerHealth(playerHealth);

            gui.displayMessage("Your turn! HP: " + playerHealth);
            int action = gui.waitForAction();  // Wait for button click (0-3)
            handlePlayerAction(action);
            gui.pause(500);
            
            // MONSTER'S TURN (if any alive and player alive)
            if (countLivingMonsters() > 0 && playerHealth > 0) {
                gui.updateMonsters(monsters);
                monsterAttack();
                gui.pause(500);
            }
        }
        
        // Game over!
        if (playerHealth <= 0) {
            gui.displayMessage("💀 DEFEAT! You have been defeated...");
        } else {
            gui.displayMessage("🎉 VICTORY! You defeated all monsters!");
        }
    }
    
    // The four buttons, left to right, are 0 to 3.
    private void handlePlayerAction(int action) {
        switch (action) {
            case 0: // Attack button
                attackMonster();
                break;
            case 1: // Defend button
                defend();
                break;
            case 2: // Heal button
                heal();
                break;
            case 3: // Use Item button
                useItem();
                break;
        }
    }
    
    private void attackMonster() {
        gui.displayMessage("Attack");

        ArrayList<Monster> monsterDefendMessages = new ArrayList<>();
        
        for (Monster m: monsters) {
            if ( (monsters != null) && (m != null) ) {
                if (m.special().equals("Lebron")) {
                    if ( Math.random() < 0.25  ) {
                        if (m.health() > 0) {
                            monsterDefendMessages.add(m);
                        }
                    } else {
                        m.takeDamage(30);
                    }
                } else {
                    m.takeDamage(30);
                }
                
            }
        }

        gui.updateMonsters(monsters);

        for (Monster defend: monsterDefendMessages) {
            gui.displayMessage(defend.getNum(),"Blocked by JAMES!");
        }
    }
    
    private void defend() {
        shield += shieldUp;
        gui.displayMessage("Shielded up!");
        gui.updateShield(shield);

    }
    
    private void heal() {
        int healNumber = (int)(Math.random() * 41);
        playerHealth += healNumber;
        if (playerHealth > maxHealth) {
            playerHealth = maxHealth;
        }

        gui.updatePlayerHealth(playerHealth);
        gui.displayMessage("Healed by " + healNumber + " HP!");
    }
    
    // Uses the first item in the inventory.
    private void useItem() {
        if (inventory.isEmpty()) {
            gui.displayMessage("No items in inventory!");
            return;
        }
        
        // Use first item
        Item item = inventory.remove(0);
        gui.updateInventory(inventory);
        item.use();  // The item knows what to do!
    }
    
    private void monsterAttack() {
        Monster monster = getRandomLivingMonster();
        int currentDamage = (int)monster.damage();
        monster.damageMessage();
        if (shield > 0) {
            // Reduce incoming damage by shield
            if (shield > currentDamage) {
                currentDamage = 0;
            } else {
                currentDamage -= shield;
            }
        }

        playerHealth -= currentDamage;
        gui.displayMessage("Monster hits for " + currentDamage + " damage");
        gui.updatePlayerHealth(playerHealth);

    }
    
    // Helpers. Add your own below these two.
    private int countLivingMonsters() {
        int count = 0;
        for (Monster m : monsters) {
            if (m.health() > 0) count++;
        }
        return count;
    }
    
    private Monster getRandomLivingMonster() {
        ArrayList<Monster> alive = new ArrayList<>();
        for (Monster m : monsters) {
            if (m.health() > 0) alive.add(m);
        }
        if (alive.isEmpty()) return null;
        return alive.get((int)(Math.random() * alive.size()));
    }

    private void addHealthPotion(int healAmount) {
        inventory.add(new Item("Health Potion", "🧪", () -> {
            playerHealth = Math.min(maxHealth, playerHealth + healAmount);
            gui.updatePlayerHealth(playerHealth);
            gui.displayMessage("💚 Used Health Potion! Healed " + healAmount + " HP!");
        }));
    }

    private void addShieldPotion(int shieldAmount) {
        inventory.add(new Item("Shield Potion", "🧪", () -> {
            shield = shield + shieldAmount;
            gui.updateShield(shield);
            gui.displayMessage("🛡️ Used Shield Potion! Shielded up by " + shieldAmount);
        }));
    }
    
    /**
     * Add a bomb to inventory (damages all monsters)
     */
    private void addBomb(int damage) {
        inventory.add(new Item("Bomb", "💣", () -> {
            for (Monster m : monsters) {
                if (m.health() > 0) {
                    m.takeDamage(damage);
                }
            }
            gui.displayMessage("💣 BOOM! All monsters take " + damage + " damage!");
            gui.updateMonsters(monsters);
        }));
    }

    private void addRegenerationPotion(int healAmount) {
        inventory.add(new Item("Regeneration Potion", "🧪", () -> {
            regenerationAmount += 2;
            gui.displayMessage("❤️ Used Regeneration Potion! Heals" + healAmount + " extra HP each round!");
        }));
    }
}