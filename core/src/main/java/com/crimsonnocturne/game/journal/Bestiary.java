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
import com.crimsonnocturne.game.actors.hero.abilities.cleric.PowerOfMany;
import com.crimsonnocturne.game.actors.hero.abilities.huntress.SpiritHawk;
import com.crimsonnocturne.game.actors.hero.abilities.rogue.ShadowClone;
import com.crimsonnocturne.game.actors.hero.abilities.rogue.SmokeBomb;
import com.crimsonnocturne.game.actors.mobs.Acidic;
import com.crimsonnocturne.game.actors.mobs.Albino;
import com.crimsonnocturne.game.actors.mobs.ArmoredBrute;
import com.crimsonnocturne.game.actors.mobs.ArmoredStatue;
import com.crimsonnocturne.game.actors.mobs.Bandit;
import com.crimsonnocturne.game.actors.mobs.Bat;
import com.crimsonnocturne.game.actors.mobs.Bee;
import com.crimsonnocturne.game.actors.mobs.Brute;
import com.crimsonnocturne.game.actors.mobs.CausticSlime;
import com.crimsonnocturne.game.actors.mobs.Crab;
import com.crimsonnocturne.game.actors.mobs.CrystalGuardian;
import com.crimsonnocturne.game.actors.mobs.CrystalMimic;
import com.crimsonnocturne.game.actors.mobs.CrystalSpire;
import com.crimsonnocturne.game.actors.mobs.CrystalWisp;
import com.crimsonnocturne.game.actors.mobs.DM100;
import com.crimsonnocturne.game.actors.mobs.DM200;
import com.crimsonnocturne.game.actors.mobs.DM201;
import com.crimsonnocturne.game.actors.mobs.DM300;
import com.crimsonnocturne.game.actors.mobs.DemonSpawner;
import com.crimsonnocturne.game.actors.mobs.DwarfKing;
import com.crimsonnocturne.game.actors.mobs.EbonyMimic;
import com.crimsonnocturne.game.actors.mobs.Elemental;
import com.crimsonnocturne.game.actors.mobs.Eye;
import com.crimsonnocturne.game.actors.mobs.FetidRat;
import com.crimsonnocturne.game.actors.mobs.Ghoul;
import com.crimsonnocturne.game.actors.mobs.Gnoll;
import com.crimsonnocturne.game.actors.mobs.GnollExile;
import com.crimsonnocturne.game.actors.mobs.GnollGeomancer;
import com.crimsonnocturne.game.actors.mobs.GnollGuard;
import com.crimsonnocturne.game.actors.mobs.GnollSapper;
import com.crimsonnocturne.game.actors.mobs.GnollTrickster;
import com.crimsonnocturne.game.actors.mobs.GoldenMimic;
import com.crimsonnocturne.game.actors.mobs.Golem;
import com.crimsonnocturne.game.actors.mobs.Goo;
import com.crimsonnocturne.game.actors.mobs.GreatCrab;
import com.crimsonnocturne.game.actors.mobs.Guard;
import com.crimsonnocturne.game.actors.mobs.HermitCrab;
import com.crimsonnocturne.game.actors.mobs.Mimic;
import com.crimsonnocturne.game.actors.mobs.Monk;
import com.crimsonnocturne.game.actors.mobs.Necromancer;
import com.crimsonnocturne.game.actors.mobs.PhantomPiranha;
import com.crimsonnocturne.game.actors.mobs.Piranha;
import com.crimsonnocturne.game.actors.mobs.Pylon;
import com.crimsonnocturne.game.actors.mobs.Rat;
import com.crimsonnocturne.game.actors.mobs.RipperDemon;
import com.crimsonnocturne.game.actors.mobs.RotHeart;
import com.crimsonnocturne.game.actors.mobs.RotLasher;
import com.crimsonnocturne.game.actors.mobs.Scorpio;
import com.crimsonnocturne.game.actors.mobs.Senior;
import com.crimsonnocturne.game.actors.mobs.Shaman;
import com.crimsonnocturne.game.actors.mobs.Skeleton;
import com.crimsonnocturne.game.actors.mobs.Slime;
import com.crimsonnocturne.game.actors.mobs.Snake;
import com.crimsonnocturne.game.actors.mobs.SpectralNecromancer;
import com.crimsonnocturne.game.actors.mobs.Spinner;
import com.crimsonnocturne.game.actors.mobs.Statue;
import com.crimsonnocturne.game.actors.mobs.Succubus;
import com.crimsonnocturne.game.actors.mobs.Swarm;
import com.crimsonnocturne.game.actors.mobs.Tengu;
import com.crimsonnocturne.game.actors.mobs.Thief;
import com.crimsonnocturne.game.actors.mobs.TormentedSpirit;
import com.crimsonnocturne.game.actors.mobs.Warlock;
import com.crimsonnocturne.game.actors.mobs.Wraith;
import com.crimsonnocturne.game.actors.mobs.YogDzewa;
import com.crimsonnocturne.game.actors.mobs.YogFist;
import com.crimsonnocturne.game.actors.mobs.npcs.Blacksmith;
import com.crimsonnocturne.game.actors.mobs.npcs.Ghost;
import com.crimsonnocturne.game.actors.mobs.npcs.Imp;
import com.crimsonnocturne.game.actors.mobs.npcs.MirrorImage;
import com.crimsonnocturne.game.actors.mobs.npcs.PrismaticImage;
import com.crimsonnocturne.game.actors.mobs.npcs.RatKing;
import com.crimsonnocturne.game.actors.mobs.npcs.Sheep;
import com.crimsonnocturne.game.actors.mobs.npcs.Shopkeeper;
import com.crimsonnocturne.game.actors.mobs.npcs.VaultLaser;
import com.crimsonnocturne.game.actors.mobs.npcs.VaultSentry;
import com.crimsonnocturne.game.actors.mobs.npcs.Wandmaker;
import com.crimsonnocturne.game.actors.mobs.quest.vault.VaultBossElemental;
import com.crimsonnocturne.game.actors.mobs.quest.vault.VaultDM100;
import com.crimsonnocturne.game.actors.mobs.quest.vault.VaultDM200;
import com.crimsonnocturne.game.actors.mobs.quest.vault.VaultElemental;
import com.crimsonnocturne.game.actors.mobs.quest.vault.VaultGhoul;
import com.crimsonnocturne.game.actors.mobs.quest.vault.VaultGolem;
import com.crimsonnocturne.game.actors.mobs.quest.vault.VaultShaman;
import com.crimsonnocturne.game.actors.mobs.quest.vault.VaultSkeleton;
import com.crimsonnocturne.game.items.artifacts.DriedRose;
import com.crimsonnocturne.game.items.quest.CorpseDust;
import com.crimsonnocturne.game.items.wands.WandOfLivingEarth;
import com.crimsonnocturne.game.items.wands.WandOfRegrowth;
import com.crimsonnocturne.game.items.wands.WandOfWarding;
import com.crimsonnocturne.game.levels.rooms.special.SentryRoom;
import com.crimsonnocturne.game.levels.traps.AlarmTrap;
import com.crimsonnocturne.game.levels.traps.BlazingTrap;
import com.crimsonnocturne.game.levels.traps.BurningTrap;
import com.crimsonnocturne.game.levels.traps.ChillingTrap;
import com.crimsonnocturne.game.levels.traps.ConfusionTrap;
import com.crimsonnocturne.game.levels.traps.CorrosionTrap;
import com.crimsonnocturne.game.levels.traps.CursingTrap;
import com.crimsonnocturne.game.levels.traps.DisarmingTrap;
import com.crimsonnocturne.game.levels.traps.DisintegrationTrap;
import com.crimsonnocturne.game.levels.traps.DistortionTrap;
import com.crimsonnocturne.game.levels.traps.ExplosiveTrap;
import com.crimsonnocturne.game.levels.traps.FlashingTrap;
import com.crimsonnocturne.game.levels.traps.FlockTrap;
import com.crimsonnocturne.game.levels.traps.FrostTrap;
import com.crimsonnocturne.game.levels.traps.GatewayTrap;
import com.crimsonnocturne.game.levels.traps.GeyserTrap;
import com.crimsonnocturne.game.levels.traps.GnollRockfallTrap;
import com.crimsonnocturne.game.levels.traps.GrimTrap;
import com.crimsonnocturne.game.levels.traps.GrippingTrap;
import com.crimsonnocturne.game.levels.traps.GuardianTrap;
import com.crimsonnocturne.game.levels.traps.OozeTrap;
import com.crimsonnocturne.game.levels.traps.PitfallTrap;
import com.crimsonnocturne.game.levels.traps.PoisonDartTrap;
import com.crimsonnocturne.game.levels.traps.RockfallTrap;
import com.crimsonnocturne.game.levels.traps.ShockingTrap;
import com.crimsonnocturne.game.levels.traps.StormTrap;
import com.crimsonnocturne.game.levels.traps.SummoningTrap;
import com.crimsonnocturne.game.levels.traps.TeleportationTrap;
import com.crimsonnocturne.game.levels.traps.TenguDartTrap;
import com.crimsonnocturne.game.levels.traps.ToxicTrap;
import com.crimsonnocturne.game.levels.traps.WarpingTrap;
import com.crimsonnocturne.game.levels.traps.WeakeningTrap;
import com.crimsonnocturne.game.levels.traps.WornDartTrap;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.plants.BlandfruitBush;
import com.crimsonnocturne.game.plants.Blindweed;
import com.crimsonnocturne.game.plants.Earthroot;
import com.crimsonnocturne.game.plants.Fadeleaf;
import com.crimsonnocturne.game.plants.Firebloom;
import com.crimsonnocturne.game.plants.Icecap;
import com.crimsonnocturne.game.plants.Mageroyal;
import com.crimsonnocturne.game.plants.Rotberry;
import com.crimsonnocturne.game.plants.Sorrowmoss;
import com.crimsonnocturne.game.plants.Starflower;
import com.crimsonnocturne.game.plants.Stormvine;
import com.crimsonnocturne.game.plants.Sungrass;
import com.crimsonnocturne.game.plants.Swiftthistle;
import com.crimsonnocturne.motor.utils.Bundle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;

//contains all the game's various entities, mostly enemies, NPCS, and allies, but also traps and plants
public enum Bestiary {

	REGIONAL,
	BOSSES,
	UNIVERSAL,
	RARE,
	QUEST,
	NEUTRAL,
	ALLY,
	TRAP,
	PLANT;

	//tracks whether an entity has been encountered
	private final LinkedHashMap<Class<?>, Boolean> seen = new LinkedHashMap<>();
	//tracks enemy kills, trap activations, plant tramples, or just sets to 1 for seen on allies
	private final LinkedHashMap<Class<?>, Integer> encounterCount = new LinkedHashMap<>();

	//should only be used when initializing
	private void addEntities(Class<?>... classes ){
		for (Class<?> cls : classes){
			seen.put(cls, false);
			encounterCount.put(cls, 0);
		}
	}

	public Collection<Class<?>> entities(){
		return seen.keySet();
	}

	public String title(){
		return Messages.get(this, name() + ".title");
	}

	public int totalEntities(){
		return seen.size();
	}

	public int totalSeen(){
		int seenTotal = 0;
		for (boolean entitySeen : seen.values()){
			if (entitySeen) seenTotal++;
		}
		return seenTotal;
	}

	static {

		REGIONAL.addEntities(Rat.class, Snake.class, Gnoll.class, Swarm.class, Crab.class, Slime.class,
				Skeleton.class, Thief.class, DM100.class, Guard.class, Necromancer.class,
				Bat.class, Brute.class, Shaman.RedShaman.class, Shaman.BlueShaman.class, Shaman.PurpleShaman.class, Spinner.class, DM200.class,
				Ghoul.class, Elemental.FireElemental.class, Elemental.FrostElemental.class, Elemental.ShockElemental.class, Warlock.class, Monk.class, Golem.class,
				RipperDemon.class, DemonSpawner.class, Succubus.class, Eye.class, Scorpio.class);

		BOSSES.addEntities(Goo.class,
				Tengu.class,
				Pylon.class, DM300.class,
				DwarfKing.class,
				YogDzewa.Larva.class, YogFist.BurningFist.class, YogFist.SoiledFist.class, YogFist.RottingFist.class, YogFist.RustedFist.class,YogFist.BrightFist.class, YogFist.DarkFist.class, YogDzewa.class);

		UNIVERSAL.addEntities(Wraith.class, Piranha.class, Mimic.class, GoldenMimic.class, EbonyMimic.class, Statue.class, GuardianTrap.Guardian.class, SentryRoom.Sentry.class);

		RARE.addEntities(Albino.class, GnollExile.class, HermitCrab.class, CausticSlime.class,
				Bandit.class, SpectralNecromancer.class,
				ArmoredBrute.class, DM201.class,
				Elemental.ChaosElemental.class, Senior.class,
				Acidic.class,
				TormentedSpirit.class, PhantomPiranha.class, CrystalMimic.class, ArmoredStatue.class);

		QUEST.addEntities(FetidRat.class, GnollTrickster.class, GreatCrab.class,
				Elemental.NewbornFireElemental.class, RotLasher.class, RotHeart.class,
				CrystalWisp.class, CrystalGuardian.class, CrystalSpire.class, GnollGuard.class, GnollSapper.class, GnollGeomancer.class,
				VaultSkeleton.class, VaultDM100.class, VaultShaman.class, VaultDM200.class, VaultSentry.class, VaultLaser.class, VaultBossElemental.class);

		NEUTRAL.addEntities(Ghost.class, RatKing.class, Shopkeeper.class, Wandmaker.class, Blacksmith.class, Imp.class, Sheep.class, Bee.class);

		ALLY.addEntities(MirrorImage.class, PrismaticImage.class,
				DriedRose.GhostHero.class,
				WandOfWarding.Ward.class, WandOfWarding.Ward.WardSentry.class, WandOfLivingEarth.EarthGuardian.class,
				ShadowClone.ShadowAlly.class, SmokeBomb.NinjaLog.class, SpiritHawk.HawkAlly.class, PowerOfMany.LightAlly.class);

		TRAP.addEntities(WornDartTrap.class, PoisonDartTrap.class, DisintegrationTrap.class, GatewayTrap.class,
				ChillingTrap.class, BurningTrap.class, ShockingTrap.class, AlarmTrap.class, GrippingTrap.class, TeleportationTrap.class, OozeTrap.class,
				FrostTrap.class, BlazingTrap.class, StormTrap.class, GuardianTrap.class, FlashingTrap.class, WarpingTrap.class,
				ConfusionTrap.class, ToxicTrap.class, CorrosionTrap.class,
				FlockTrap.class, SummoningTrap.class, WeakeningTrap.class, CursingTrap.class,
				GeyserTrap.class, ExplosiveTrap.class, RockfallTrap.class, PitfallTrap.class,
				DistortionTrap.class, DisarmingTrap.class, GrimTrap.class);

		PLANT.addEntities(Rotberry.class, Sungrass.class, Fadeleaf.class, Icecap.class,
				Firebloom.class, Sorrowmoss.class, Swiftthistle.class, Blindweed.class,
				Stormvine.class, Earthroot.class, Mageroyal.class, Starflower.class,
				BlandfruitBush.class,
				WandOfRegrowth.Dewcatcher.class, WandOfRegrowth.Seedpod.class, WandOfRegrowth.Lotus.class);

	}

	//some mobs and traps have different internal classes in some cases, so need to convert here
	private static final HashMap<Class<?>, Class<?>> classConversions = new HashMap<>();
	static {
		classConversions.put(CorpseDust.DustWraith.class,       Wraith.class);

		classConversions.put(Necromancer.NecroSkeleton.class,   Skeleton.class);

		classConversions.put(TenguDartTrap.class,               PoisonDartTrap.class);
		classConversions.put(GnollRockfallTrap.class,           RockfallTrap.class);

		classConversions.put(VaultGhoul.class,                  Ghoul.class);
		classConversions.put(VaultElemental.Fire.class,         Elemental.FireElemental.class);
		classConversions.put(VaultElemental.Frost.class,        Elemental.FrostElemental.class);
		classConversions.put(VaultElemental.Shock.class,        Elemental.ShockElemental.class);
		classConversions.put(VaultGolem.class,                  Golem.class);

		classConversions.put(DwarfKing.DKGhoul.class,           Ghoul.class);
		classConversions.put(DwarfKing.DKWarlock.class,         Warlock.class);
		classConversions.put(DwarfKing.DKMonk.class,            Monk.class);
		classConversions.put(DwarfKing.DKGolem.class,           Golem.class);

		classConversions.put(YogDzewa.YogRipper.class,          RipperDemon.class);
		classConversions.put(YogDzewa.YogEye.class,             Eye.class);
		classConversions.put(YogDzewa.YogScorpio.class,         Scorpio.class);
	}

	public static boolean isSeen(Class<?> cls){
		for (Bestiary cat : values()) {
			if (cat.seen.containsKey(cls)) {
				return cat.seen.get(cls);
			}
		}
		return false;
	}

	public static void setSeen(Class<?> cls){
		if (classConversions.containsKey(cls)){
			cls = classConversions.get(cls);
		}
		for (Bestiary cat : values()) {
			if (cat.seen.containsKey(cls) && !cat.seen.get(cls)) {
				cat.seen.put(cls, true);
				Journal.saveNeeded = true;
			}
		}
		Badges.validateCatalogBadges();
	}

	public static int encounterCount(Class<?> cls) {
		for (Bestiary cat : values()) {
			if (cat.encounterCount.containsKey(cls)) {
				return cat.encounterCount.get(cls);
			}
		}
		return 0;
	}

	//used primarily when bosses are killed and need to clean up their minions
	public static boolean skipCountingEncounters = false;

	public static void countEncounter(Class<?> cls){
		countEncounters(cls, 1);
	}

	public static void countEncounters(Class<?> cls, int encounters){
		if (skipCountingEncounters){
			return;
		}
		if (classConversions.containsKey(cls)){
			cls = classConversions.get(cls);
		}
		for (Bestiary cat : values()) {
			if (cat.encounterCount.containsKey(cls) && cat.encounterCount.get(cls) != Integer.MAX_VALUE){
				cat.encounterCount.put(cls, cat.encounterCount.get(cls)+encounters);
				if (cat.encounterCount.get(cls) < -1_000_000_000){ //to catch cases of overflow
					cat.encounterCount.put(cls, Integer.MAX_VALUE);
				}
				Journal.saveNeeded = true;
			}
		}
	}

	private static final String BESTIARY_CLASSES    = "bestiary_classes";
	private static final String BESTIARY_SEEN       = "bestiary_seen";
	private static final String BESTIARY_ENCOUNTERS = "bestiary_encounters";

	public static void store( Bundle bundle ){

		ArrayList<Class<?>> classes = new ArrayList<>();
		ArrayList<Boolean> seen = new ArrayList<>();
		ArrayList<Integer> encounters = new ArrayList<>();

		for (Bestiary cat : values()) {
			for (Class<?> entity : cat.entities()) {
				if (cat.seen.get(entity) || cat.encounterCount.get(entity) > 0){
					classes.add(entity);
					seen.add(cat.seen.get(entity));
					encounters.add(cat.encounterCount.get(entity));
				}
			}
		}

		Class<?>[] storeCls = new Class[classes.size()];
		boolean[] storeSeen = new boolean[seen.size()];
		int[] storeEncounters = new int[encounters.size()];

		for (int i = 0; i < storeCls.length; i++){
			storeCls[i] = classes.get(i);
			storeSeen[i] = seen.get(i);
			storeEncounters[i] = encounters.get(i);
		}

		bundle.put( BESTIARY_CLASSES, storeCls );
		bundle.put( BESTIARY_SEEN, storeSeen );
		bundle.put( BESTIARY_ENCOUNTERS, storeEncounters );

	}

	public static void restore( Bundle bundle ){

		if (bundle.contains(BESTIARY_CLASSES)
				&& bundle.contains(BESTIARY_SEEN)
				&& bundle.contains(BESTIARY_ENCOUNTERS)){
			Class<?>[] classes = bundle.getClassArray(BESTIARY_CLASSES);
			boolean[] seen = bundle.getBooleanArray(BESTIARY_SEEN);
			int[] encounters = bundle.getIntArray(BESTIARY_ENCOUNTERS);

			for (int i = 0; i < classes.length; i++){
				for (Bestiary cat : values()){
					if (cat.seen.containsKey(classes[i])){
						cat.seen.put(classes[i], seen[i]);
						cat.encounterCount.put(classes[i], encounters[i]);
					}
				}
			}
		}

	}

	public static void unload(){
		for (Bestiary cat : values()) {
			for (Class cls : cat.seen.keySet()){
				cat.seen.put(cls, false);
				cat.encounterCount.put(cls, 0);
			}
		}
	}

}
