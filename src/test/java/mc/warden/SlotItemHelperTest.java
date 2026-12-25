package mc.warden;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SlotItemHelperTest {
	@Test
	void detectsExplicitGlintAndEnchantmentsWithoutFalsePositives() {
		assertTrue(SlotItemHelper.isExplicitlyEnchanted(true, Boolean.TRUE, false, "enchanted_book"));
		assertTrue(SlotItemHelper.isExplicitlyEnchanted(true, null, true, "enchanted_book"));
		assertTrue(SlotItemHelper.isExplicitlyEnchanted(true, null, false, "diamond_sword"));
		assertTrue(SlotItemHelper.isExplicitlyEnchanted(false, Boolean.TRUE, false, "wheat"));

		assertFalse(SlotItemHelper.isExplicitlyEnchanted(true, Boolean.FALSE, true, "diamond_sword"));
		assertFalse(SlotItemHelper.isExplicitlyEnchanted(true, null, false, "enchanted_book"));
		assertFalse(SlotItemHelper.isExplicitlyEnchanted(true, null, false, "written_book"));
		assertFalse(SlotItemHelper.isExplicitlyEnchanted(true, null, false, "nether_star"));
		assertFalse(SlotItemHelper.isExplicitlyEnchanted(true, null, false, "experience_bottle"));
		assertFalse(SlotItemHelper.isExplicitlyEnchanted(false, null, false, "diamond_sword"));
	}
}
