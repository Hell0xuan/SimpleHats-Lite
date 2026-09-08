package Hell0_xuan.simplehats.common.init;
public abstract class SimpleHatsConfigAbstract {
	public static boolean keepHatOnDeath() {
		return true;
	}
	public static int seasonalBagChance() {
		return 20;
	}
	public static boolean allowHatInHelmetSlot() {
		return true;
	}
	public static boolean forceFirstPersonNoRender() {
		return false;
	}
	public static double hatYOffset() {
		return 0.0D;
	}
	public static boolean enableChestLoot() {
		return true;
	}
	public static int chestCommonWeight() {
		return 20;
	}
	public static int chestUncommonWeight() {
		return 15;
	}
	public static int chestRareWeight() {
		return 10;
	}
	public static int chestEpicWeight() {
		return 5;
	}
	public static int chestNoneWeight() {
		return 150;
	}
	public static boolean enableMobLoot() {
		return true;
	}
	public static int entityCommonWeight() {
		return 20;
	}
	public static int entityUncommonWeight() {
		return 15;
	}
	public static int entityRareWeight() {
		return 10;
	}
	public static int entityEpicWeight() {
		return 5;
	}
	public static int entityNoneWeight() {
		return 200;
	}
}