package dev.brian.coppershears;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

class ShearsMatchTest {
	private static final Object SHEARS = new Object();
	private static final Object COPPER = new Object();
	private static final Object STICK = new Object();

	@Test
	void sameItemAlwaysMatches() {
		assertTrue(ShearsMatch.matches(STICK, STICK, SHEARS, COPPER));
		assertTrue(ShearsMatch.matches(SHEARS, SHEARS, SHEARS, COPPER));
		assertTrue(ShearsMatch.matches(COPPER, COPPER, SHEARS, COPPER));
	}

	@Test
	void copperShearsCountAsVanillaShears() {
		assertTrue(ShearsMatch.matches(COPPER, SHEARS, SHEARS, COPPER));
	}

	@Test
	void vanillaShearsAreNotCopperShears() {
		assertFalse(ShearsMatch.matches(SHEARS, COPPER, SHEARS, COPPER));
	}

	@Test
	void otherItemsDoNotMatch() {
		assertFalse(ShearsMatch.matches(STICK, SHEARS, SHEARS, COPPER));
		assertFalse(ShearsMatch.matches(COPPER, STICK, SHEARS, COPPER));
	}

	@Test
	void unregisteredCopperShearsNeverWidenTheMatch() {
		assertFalse(ShearsMatch.matches(STICK, SHEARS, SHEARS, null));
	}

	/**
	 * Regression guard: a global {@code ItemStack.is(Object)} override made copper shears "the same item" as
	 * iron shears in {@code ItemStack.isSameItem}, so repair/grindstone/anvil merged them into copper shears
	 * with iron durability. Only the targeted shears-check mixins may be registered.
	 */
	@Test
	void noGlobalItemStackOverrideIsRegistered() throws Exception {
		String config = Files.readString(Path.of("src/main/resources/coppershears.mixins.json"));
		assertFalse(config.contains("ItemStackMixin"), "global ItemStack.is override must not come back");
		assertTrue(config.contains("ShearsMobInteractMixin"), "targeted mob shearing mixin missing");
	}
}
