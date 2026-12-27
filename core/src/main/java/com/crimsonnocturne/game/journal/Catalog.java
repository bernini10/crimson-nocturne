/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.crimsonnocturne.game.journal;

import com.crimsonnocturne.game.Badges;
import com.crimsonnocturne.game.items.Amulet;
import com.crimsonnocturne.game.items.Ankh;
import com.crimsonnocturne.game.items.ArcaneResin;
import com.crimsonnocturne.game.items.BrokenSeal;
import com.crimsonnocturne.game.items.Dewdrop;
import com.crimsonnocturne.game.items.EnergyCrystal;
import com.crimsonnocturne.game.items.Generator;
import com.crimsonnocturne.game.items.Gold;
import com.crimsonnocturne.game.items.Honeypot;
import com.crimsonnocturne.game.items.KingsCrown;
import com.crimsonnocturne.game.items.LiquidMetal;
import com.crimsonnocturne.game.items.Stylus;
import com.crimsonnocturne.game.items.TengusMask;
import com.crimsonnocturne.game.items.Torch;
import com.crimsonnocturne.game.items.Waterskin;
import com.crimsonnocturne.game.items.armor.Armor;
import com.crimsonnocturne.game.items.bags.MagicalHolster;
import com.crimsonnocturne.game.items.bags.PotionBandolier;
import com.crimsonnocturne.game.items.bags.ScrollHolder;
import com.crimsonnocturne.game.items.bags.VelvetPouch;
import com.crimsonnocturne.game.items.bombs.ArcaneBomb;
import com.crimsonnocturne.game.items.bombs.Bomb;
import com.crimsonnocturne.game.items.bombs.Firebomb;
import com.crimsonnocturne.game.items.bombs.FlashBangBomb;
import com.crimsonnocturne.game.items.bombs.FrostBomb;
import com.crimsonnocturne.game.items.bombs.HolyBomb;
import com.crimsonnocturne.game.items.bombs.Noisemaker;
import com.crimsonnocturne.game.items.bombs.RegrowthBomb;
import com.crimsonnocturne.game.items.bombs.ShrapnelBomb;
import com.crimsonnocturne.game.items.bombs.SmokeBomb;
import com.crimsonnocturne.game.items.bombs.WoollyBomb;
import com.crimsonnocturne.game.items.food.Berry;
import com.crimsonnocturne.game.items.food.Blandfruit;
import com.crimsonnocturne.game.items.food.ChargrilledMeat;
import com.crimsonnocturne.game.items.food.Food;
import com.crimsonnocturne.game.items.food.FrozenCarpaccio;
import com.crimsonnocturne.game.items.food.MeatPie;
import com.crimsonnocturne.game.items.food.MysteryMeat;
import com.crimsonnocturne.game.items.food.Pasty;
import com.crimsonnocturne.game.items.food.PhantomMeat;
import com.crimsonnocturne.game.items.food.SmallRation;
import com.crimsonnocturne.game.items.food.StewedMeat;
import com.crimsonnocturne.game.items.food.SupplyRation;
import com.crimsonnocturne.game.items.keys.CrystalKey;
import com.crimsonnocturne.game.items.keys.GoldenKey;
import com.crimsonnocturne.game.items.keys.IronKey;
import com.crimsonnocturne.game.items.keys.WornKey;
import com.crimsonnocturne.game.items.potions.brews.AquaBrew;
import com.crimsonnocturne.game.items.potions.brews.BlizzardBrew;
import com.crimsonnocturne.game.items.potions.brews.CausticBrew;
import com.crimsonnocturne.game.items.potions.brews.InfernalBrew;
import com.crimsonnocturne.game.items.potions.brews.ShockingBrew;
import com.crimsonnocturne.game.items.potions.brews.UnstableBrew;
import com.crimsonnocturne.game.items.potions.elixirs.ElixirOfAquaticRejuvenation;
import com.crimsonnocturne.game.items.potions.elixirs.ElixirOfArcaneArmor;
import com.crimsonnocturne.game.items.potions.elixirs.ElixirOfDragonsBlood;
import com.crimsonnocturne.game.items.potions.elixirs.ElixirOfFeatherFall;
import com.crimsonnocturne.game.items.potions.elixirs.ElixirOfHoneyedHealing;
import com.crimsonnocturne.game.items.potions.elixirs.ElixirOfIcyTouch;
import com.crimsonnocturne.game.items.potions.elixirs.ElixirOfMight;
import com.crimsonnocturne.game.items.potions.elixirs.ElixirOfToxicEssence;
import com.crimsonnocturne.game.items.potions.exotic.ExoticPotion;
import com.crimsonnocturne.game.items.quest.CeremonialCandle;
import com.crimsonnocturne.game.items.quest.CorpseDust;
import com.crimsonnocturne.game.items.quest.DarkGold;
import com.crimsonnocturne.game.items.quest.DwarfToken;
import com.crimsonnocturne.game.items.quest.Embers;
import com.crimsonnocturne.game.items.quest.EscapeCrystal;
import com.crimsonnocturne.game.items.quest.GooBlob;
import com.crimsonnocturne.game.items.quest.ImpStatue;
import com.crimsonnocturne.game.items.quest.MetalShard;
import com.crimsonnocturne.game.items.quest.VaultBeacon;
import com.crimsonnocturne.game.items.remains.BowFragment;
import com.crimsonnocturne.game.items.remains.BrokenHilt;
import com.crimsonnocturne.game.items.remains.BrokenStaff;
import com.crimsonnocturne.game.items.remains.CloakScrap;
import com.crimsonnocturne.game.items.remains.SealShard;
import com.crimsonnocturne.game.items.remains.TornPage;
import com.crimsonnocturne.game.items.scrolls.exotic.ExoticScroll;
import com.crimsonnocturne.game.items.spells.Alchemize;
import com.crimsonnocturne.game.items.spells.BeaconOfReturning;
import com.crimsonnocturne.game.items.spells.CurseInfusion;
import com.crimsonnocturne.game.items.spells.MagicalInfusion;
import com.crimsonnocturne.game.items.spells.PhaseShift;
import com.crimsonnocturne.game.items.spells.ReclaimTrap;
import com.crimsonnocturne.game.items.spells.Recycle;
import com.crimsonnocturne.game.items.spells.SummonElemental;
import com.crimsonnocturne.game.items.spells.TelekineticGrab;
import com.crimsonnocturne.game.items.spells.UnstableSpell;
import com.crimsonnocturne.game.items.spells.WildEnergy;
import com.crimsonnocturne.game.items.trinkets.TrinketCatalyst;
import com.crimsonnocturne.game.items.weapon.SpiritBow;
import com.crimsonnocturne.game.items.weapon.Weapon;
import com.crimsonnocturne.game.items.weapon.missiles.darts.TippedDart;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.motor.utils.Bundle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;

//For items, but includes a few item-like effects, such as enchantments
public enum Catalog {

	//EQUIPMENT
	MELEE_WEAPONS,
	ARMOR,
	ENCHANTMENTS,
	GLYPHS,
	THROWN_WEAPONS,
	WANDS,
	RINGS,
	ARTIFACTS,
	TRINKETS,
	MISC_EQUIPMENT,

	//CONSUMABLES
	POTIONS,
	SEEDS,
	SCROLLS,
	STONES,
	FOOD,
	EXOTIC_POTIONS,
	EXOTIC_SCROLLS,
	BOMBS,
	TIPPED_DARTS,
	BREWS_ELIXIRS,
	SPELLS,
	MISC_CONSUMABLES;

	//tracks whether an item has been collected while identified
	private final LinkedHashMap<Class<?>, Boolean> seen = new LinkedHashMap<>();
	//tracks upgrades spent for equipment, uses for consumables
	private final LinkedHashMap<Class<?>, Integer> useCount = new LinkedHashMap<>();
	
	public Collection<Class<?>> items(){
		return seen.keySet();
	}

	//should only be used when initializing
	private void addItems( Class<?>... items){
		for (Class<?> item : items){
			seen.put(item, false);
			useCount.put(item, 0);
		}
	}

	public String title(){
		return Messages.get(this, name() + ".title");
	}

	public int totalItems(){
		return seen.size();
	}

	public int totalSeen(){
		int seenTotal = 0;
		for (boolean itemSeen : seen.values()){
			if (itemSeen) seenTotal++;
		}
		return seenTotal;
	}

	static {

		MELEE_WEAPONS.addItems(Generator.Category.WEP_T1.classes);
		MELEE_WEAPONS.addItems(Generator.Category.WEP_T2.classes);
		MELEE_WEAPONS.addItems(Generator.Category.WEP_T3.classes);
		MELEE_WEAPONS.addItems(Generator.Category.WEP_T4.classes);
		MELEE_WEAPONS.addItems(Generator.Category.WEP_T5.classes);

		ARMOR.addItems(Generator.Category.ARMOR.classes);

		THROWN_WEAPONS.addItems(Generator.Category.MIS_T1.classes);
		THROWN_WEAPONS.addItems(Generator.Category.MIS_T2.classes);
		THROWN_WEAPONS.addItems(Generator.Category.MIS_T3.classes);
		THROWN_WEAPONS.addItems(Generator.Category.MIS_T4.classes);
		THROWN_WEAPONS.addItems(Generator.Category.MIS_T5.classes);

		ENCHANTMENTS.addItems(Weapon.Enchantment.common);
		ENCHANTMENTS.addItems(Weapon.Enchantment.uncommon);
		ENCHANTMENTS.addItems(Weapon.Enchantment.rare);
		ENCHANTMENTS.addItems(Weapon.Enchantment.curses);

		GLYPHS.addItems(Armor.Glyph.common);
		GLYPHS.addItems(Armor.Glyph.uncommon);
		GLYPHS.addItems(Armor.Glyph.rare);
		GLYPHS.addItems(Armor.Glyph.curses);

		WANDS.addItems(Generator.Category.WAND.classes);

		RINGS.addItems(Generator.Category.RING.classes);

		ARTIFACTS.addItems(Generator.Category.ARTIFACT.classes);

		TRINKETS.addItems(Generator.Category.TRINKET.classes);

		MISC_EQUIPMENT.addItems(BrokenSeal.class, SpiritBow.class, Waterskin.class, VelvetPouch.class,
				PotionBandolier.class, ScrollHolder.class, MagicalHolster.class, Amulet.class);



		POTIONS.addItems(Generator.Category.POTION.classes);

		SCROLLS.addItems(Generator.Category.SCROLL.classes);

		SEEDS.addItems(Generator.Category.SEED.classes);

		STONES.addItems(Generator.Category.STONE.classes);

		FOOD.addItems( Food.class, Pasty.class, MysteryMeat.class, ChargrilledMeat.class,
				StewedMeat.class, FrozenCarpaccio.class, SmallRation.class, Berry.class,
				SupplyRation.class, Blandfruit.class, PhantomMeat.class, MeatPie.class );

		EXOTIC_POTIONS.addItems(ExoticPotion.exoToReg.keySet().toArray(new Class[0]));

		EXOTIC_SCROLLS.addItems(ExoticScroll.exoToReg.keySet().toArray(new Class[0]));

		BOMBS.addItems( Bomb.class, FrostBomb.class, Firebomb.class, SmokeBomb.class, RegrowthBomb.class,
				WoollyBomb.class, Noisemaker.class, FlashBangBomb.class, HolyBomb.class, ArcaneBomb.class, ShrapnelBomb.class);

		TIPPED_DARTS.addItems(TippedDart.types.values().toArray(new Class[0]));

		BREWS_ELIXIRS.addItems( UnstableBrew.class, InfernalBrew.class, BlizzardBrew.class,
				ShockingBrew.class, CausticBrew.class, AquaBrew.class, ElixirOfHoneyedHealing.class,
				ElixirOfAquaticRejuvenation.class, ElixirOfArcaneArmor.class, ElixirOfDragonsBlood.class,
				ElixirOfIcyTouch.class, ElixirOfToxicEssence.class, ElixirOfMight.class, ElixirOfFeatherFall.class);

		SPELLS.addItems( UnstableSpell.class, WildEnergy.class, TelekineticGrab.class, PhaseShift.class,
				Alchemize.class, CurseInfusion.class, MagicalInfusion.class, Recycle.class,
				ReclaimTrap.class, SummonElemental.class, BeaconOfReturning.class);

		MISC_CONSUMABLES.addItems( Gold.class, EnergyCrystal.class, Dewdrop.class,
				IronKey.class, GoldenKey.class, CrystalKey.class, WornKey.class,
				TrinketCatalyst.class, Stylus.class, Torch.class, Honeypot.class, Ankh.class,
				CorpseDust.class, Embers.class, CeremonialCandle.class, DarkGold.class, EscapeCrystal.class, VaultBeacon.class, DwarfToken.class, ImpStatue.class,
				GooBlob.class, TengusMask.class, MetalShard.class, KingsCrown.class,
				LiquidMetal.class, ArcaneResin.class,
				SealShard.class, BrokenStaff.class, CloakScrap.class, BowFragment.class, BrokenHilt.class, TornPage.class);

	}

	public static ArrayList<Catalog> equipmentCatalogs = new ArrayList<>();
	static {
		equipmentCatalogs.add(MELEE_WEAPONS);
		equipmentCatalogs.add(ARMOR);
		equipmentCatalogs.add(ENCHANTMENTS);
		equipmentCatalogs.add(GLYPHS);
		equipmentCatalogs.add(THROWN_WEAPONS);
		equipmentCatalogs.add(WANDS);
		equipmentCatalogs.add(RINGS);
		equipmentCatalogs.add(ARTIFACTS);
		equipmentCatalogs.add(TRINKETS);
		equipmentCatalogs.add(MISC_EQUIPMENT);
	}

	public static ArrayList<Catalog> consumableCatalogs = new ArrayList<>();
	static {
		consumableCatalogs.add(POTIONS);
		consumableCatalogs.add(SCROLLS);
		consumableCatalogs.add(SEEDS);
		consumableCatalogs.add(STONES);
		consumableCatalogs.add(FOOD);
		consumableCatalogs.add(EXOTIC_POTIONS);
		consumableCatalogs.add(EXOTIC_SCROLLS);
		consumableCatalogs.add(BOMBS);
		consumableCatalogs.add(TIPPED_DARTS);
		consumableCatalogs.add(BREWS_ELIXIRS);
		consumableCatalogs.add(SPELLS);
		consumableCatalogs.add(MISC_CONSUMABLES);
	}
	
	public static boolean isSeen(Class<?> cls){
		for (Catalog cat : values()) {
			if (cat.seen.containsKey(cls)) {
				return cat.seen.get(cls);
			}
		}
		return false;
	}
	
	public static void setSeen(Class<?> cls){
		for (Catalog cat : values()) {
			if (cat.seen.containsKey(cls) && !cat.seen.get(cls)) {
				cat.seen.put(cls, true);
				Journal.saveNeeded = true;
			}
		}
		Badges.validateCatalogBadges();
	}

	public static int useCount(Class<?> cls){
		for (Catalog cat : values()) {
			if (cat.useCount.containsKey(cls)) {
				return cat.useCount.get(cls);
			}
		}
		return 0;
	}

	public static void countUse(Class<?> cls){
		countUses(cls, 1);
	}

	public static void countUses(Class<?> cls, int uses){
		for (Catalog cat : values()) {
			if (cat.useCount.containsKey(cls) && cat.useCount.get(cls) != Integer.MAX_VALUE) {
				cat.useCount.put(cls, cat.useCount.get(cls)+uses);
				if (cat.useCount.get(cls) < -1_000_000_000){ //to catch cases of overflow
					cat.useCount.put(cls, Integer.MAX_VALUE);
				}
				Journal.saveNeeded = true;
			}
		}
	}

	private static final String CATALOG_CLASSES = "catalog_classes";
	private static final String CATALOG_SEEN    = "catalog_seen";
	private static final String CATALOG_USES    = "catalog_uses";
	
	public static void store( Bundle bundle ){

		ArrayList<Class<?>> classes = new ArrayList<>();
		ArrayList<Boolean> seen = new ArrayList<>();
		ArrayList<Integer> uses = new ArrayList<>();
		
		for (Catalog cat : values()) {
			for (Class<?> item : cat.items()) {
				if (cat.seen.get(item) || cat.useCount.get(item) > 0){
					classes.add(item);
					seen.add(cat.seen.get(item));
					uses.add(cat.useCount.get(item));
				}
			}
		}

		Class<?>[] storeCls = new Class[classes.size()];
		boolean[] storeSeen = new boolean[seen.size()];
		int[] storeUses = new int[uses.size()];

		for (int i = 0; i < storeCls.length; i++){
			storeCls[i] = classes.get(i);
			storeSeen[i] = seen.get(i);
			storeUses[i] = uses.get(i);
		}
		
		bundle.put( CATALOG_CLASSES, storeCls );
		bundle.put( CATALOG_SEEN, storeSeen );
		bundle.put( CATALOG_USES, storeUses );
		
	}
	
	public static void restore( Bundle bundle ){

		if (bundle.contains(CATALOG_CLASSES)){
			Class<?>[] classes = bundle.getClassArray(CATALOG_CLASSES);
			boolean[] seen = bundle.getBooleanArray(CATALOG_SEEN);
			int[] uses = bundle.getIntArray(CATALOG_USES);

			for (int i = 0; i < classes.length; i++){
				for (Catalog cat : values()) {
					if (cat.seen.containsKey(classes[i])) {
						cat.seen.put(classes[i], seen[i]);
						cat.useCount.put(classes[i], uses[i]);
					}
				}

			}
		}

	}

	public static void unload(){
		for (Catalog cat : values()) {
			for (Class cls : cat.seen.keySet()){
				cat.seen.put(cls, false);
				cat.useCount.put(cls, 0);
			}
		}
	}
	
}
