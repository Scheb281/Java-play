package com.example;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameAndPlayerTest {
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;

    @BeforeEach
    void setUp() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        Game.clearedLocations = 0;
        Game.finished = false;
        setInput("");
        setPlayer(new Player());
        output.reset();
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    private void setInput(String text) {
        Scanner scanner = new Scanner(text);
        Game.setInput(scanner);
        Player.setInput(scanner);
    }

    private Player player() {
        return getPlayer();
    }

    private static Player getPlayer() {
        try {
            var field = Game.class.getDeclaredField("player");
            field.setAccessible(true);
            return (Player) field.get(null);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }

    private static void setPlayer(Player player) {
        try {
            var field = Game.class.getDeclaredField("player");
            field.setAccessible(true);
            field.set(null, player);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }

    @Test
    void playerCalculatesDamageAndHealsWithinBounds() {
        Player hero = player();
        assertEquals(6, hero.calculateDamage(10, 4));
        assertEquals(1, hero.calculateDamage(2, 4));
        hero.hp = 80;
        hero.heal(50);
        assertEquals(100, hero.hp);
    }

    @Test
    void playerCanDrinkAndUsePotionsAndReportsInventoryAndStats() {
        Player hero = player();
        hero.hp = 60;
        setInput("1\n");
        assertTrue(hero.drinkPotion());
        assertEquals(90, hero.hp);
        assertEquals(0, hero.smallPotions);
        setInput("0\n");
        assertFalse(hero.drinkPotion());
    }

    @Test
    void potionUseHandlesMissingPotionAndBackOption() {
        Player hero = player();
        hero.hp = 50;
        hero.smallPotions = 0;
        setInput("1\n");
        assertFalse(hero.drinkPotion());
        assertEquals(50, hero.hp);
        setInput("0\n");
        assertFalse(hero.drinkPotion());
        hero.smallPotions = 1;
        setInput("1\n");
        hero.usePotion();
        assertEquals(80, hero.hp);
        assertEquals(0, hero.smallPotions);
        assertTrue(output.toString().contains("Такого зелья нет."));
    }

    @Test
    void spendingGoldAndLevelingUpUpdatesStatsAndRestoresHealth() {
        Player hero = player();
        assertTrue(hero.spendGold(10));
        assertEquals(20, hero.gold);
        assertFalse(hero.spendGold(21));
        hero.exp = 150;
        hero.hp = 20;
        hero.levelUp();
        assertEquals(3, hero.level);
        assertEquals(0, hero.exp);
        assertEquals(140, hero.maxHp);
        assertEquals(140, hero.hp);
        assertEquals(26, hero.attack);
        assertEquals(8, hero.defense);
        hero.showStats();
        hero.showInventory();
        assertTrue(output.toString().contains("Уровень 3"));
        assertTrue(output.toString().contains("Малые зелья"));
    }

    @Test
    void characterConstructorsSetClassAttributesAndOverrideStats() {
        setInput("Вася\nВася\nВася\n");
        Warlock warlock = new Warlock();
        Wars warrior = new Wars();
        Thief thief = new Thief();
        assertEquals("Чернокнижник", warlock.className);
        assertEquals(24, warlock.attack);
        assertEquals(2, warlock.smallPotions);
        assertEquals("Войн", warrior.className);
        assertEquals(120, warrior.maxHp);
        assertEquals("Вор", thief.className);
        assertEquals(70, thief.gold);
        warlock.showStats();
        warrior.showStats();
        thief.showStats();
        assertEquals(3, count(output.toString(), "Класс"));
    }

    @Test
    void readChoiceSkipsInvalidLinesAndHandlesEndOfInput() {
        setInput("abc\n9\n2\n");
        assertEquals(2, Game.readChoice(1, 3));
        setInput("");
        assertEquals(-1, Game.readChoice(0, 5));
        assertTrue(Game.finished);
    }

    @Test
    void shopBuysAnUpgradeAndRestChargesForHealing() {
        Player hero = player();
        hero.gold = 100;
        setInput("3\n0\n");
        Game.openShop();
        assertEquals(23, hero.attack);
        assertEquals(50, hero.gold);
        hero.gold = 20;
        hero.hp = 50;
        Game.rest();
        assertEquals(80, hero.hp);
        assertEquals(10, hero.gold);
        Game.rest();
        assertEquals(100, hero.hp);
        assertEquals(0, hero.gold);
    }

    @Test
    void gameOverAndLockedBossAreHandled() {
        Player hero = player();
        assertFalse(Game.checkGameOver());
        hero.hp = 0;
        assertTrue(Game.checkGameOver());
        hero.hp = 100;
        Game.finalBoss();
        assertFalse(Game.finished);
        assertTrue(output.toString().contains("ещё закрыт"));
    }

    @Test
    void finalBossCanBeDefeatedAfterAllLocationsAreCleared() {
        Player hero = player();
        hero.attack = 500;
        Game.clearedLocations = 3;
        setInput("1\n");
        Game.finalBoss();
        assertTrue(Game.finished);
        assertTrue(output.toString().contains("Игра завершена"));
    }

    @Test
    void startBattleAwardsRewardsAndAdventureCanReturnToMenu() {
        Player hero = player();
        hero.attack = 100;
        hero.hp = 1000;
        setInput("1\n");
        Game.startBattle("Тестовый враг", 10, 1, 12, 50);
        assertEquals(42, hero.gold);
        assertEquals(2, hero.level);
        setInput("0\n");
        Game.startAdventure();
        assertTrue(output.toString().contains("Назад"));
    }

    @Test
    void randomEventAndMenuCanRunWithControlledInput() {
        setInput("0\n0\n0\n");
        Game.randomEvent();
        Game.showMenu();
        assertTrue(output.toString().contains("Исследовать мир"));
    }

    @Test
    void startGameAcceptsClassNameAndExitChoice() {
        setInput("2\nАртём\n0\n");
        Game.startGame();
        assertEquals("Артём", player().name);
        assertInstanceOf(Wars.class, player());
        assertTrue(Game.finished);
    }

    private static int count(String value, String token) {
        return value.split(token, -1).length - 1;
    }
}
