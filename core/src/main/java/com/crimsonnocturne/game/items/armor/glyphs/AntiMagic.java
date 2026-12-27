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

package com.crimsonnocturne.game.items.armor.glyphs;

import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.buffs.Charm;
import com.crimsonnocturne.game.actors.buffs.Degrade;
import com.crimsonnocturne.game.actors.buffs.Hex;
import com.crimsonnocturne.game.actors.buffs.MagicalSleep;
import com.crimsonnocturne.game.actors.buffs.Vulnerable;
import com.crimsonnocturne.game.actors.buffs.Weakness;
import com.crimsonnocturne.game.actors.hero.abilities.duelist.ElementalStrike;
import com.crimsonnocturne.game.actors.hero.abilities.mage.ElementalBlast;
import com.crimsonnocturne.game.actors.hero.abilities.mage.WarpBeacon;
import com.crimsonnocturne.game.actors.hero.spells.GuidingLight;
import com.crimsonnocturne.game.actors.hero.spells.HolyLance;
import com.crimsonnocturne.game.actors.hero.spells.HolyWeapon;
import com.crimsonnocturne.game.actors.hero.spells.Judgement;
import com.crimsonnocturne.game.actors.hero.spells.Smite;
import com.crimsonnocturne.game.actors.hero.spells.Sunray;
import com.crimsonnocturne.game.actors.mobs.CrystalWisp;
import com.crimsonnocturne.game.actors.mobs.DM100;
import com.crimsonnocturne.game.actors.mobs.Eye;
import com.crimsonnocturne.game.actors.mobs.Shaman;
import com.crimsonnocturne.game.actors.mobs.Warlock;
import com.crimsonnocturne.game.actors.mobs.YogFist;
import com.crimsonnocturne.game.items.armor.Armor;
import com.crimsonnocturne.game.items.artifacts.ChaliceOfBlood;
import com.crimsonnocturne.game.items.bombs.ArcaneBomb;
import com.crimsonnocturne.game.items.bombs.HolyBomb;
import com.crimsonnocturne.game.items.scrolls.ScrollOfRetribution;
import com.crimsonnocturne.game.items.scrolls.ScrollOfTeleportation;
import com.crimsonnocturne.game.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.crimsonnocturne.game.items.wands.CursedWand;
import com.crimsonnocturne.game.items.wands.WandOfBlastWave;
import com.crimsonnocturne.game.items.wands.WandOfDisintegration;
import com.crimsonnocturne.game.items.wands.WandOfFireblast;
import com.crimsonnocturne.game.items.wands.WandOfFrost;
import com.crimsonnocturne.game.items.wands.WandOfLightning;
import com.crimsonnocturne.game.items.wands.WandOfLivingEarth;
import com.crimsonnocturne.game.items.wands.WandOfMagicMissile;
import com.crimsonnocturne.game.items.wands.WandOfPrismaticLight;
import com.crimsonnocturne.game.items.wands.WandOfTransfusion;
import com.crimsonnocturne.game.items.wands.WandOfWarding;
import com.crimsonnocturne.game.items.weapon.enchantments.Blazing;
import com.crimsonnocturne.game.items.weapon.enchantments.Crystal;
import com.crimsonnocturne.game.items.weapon.enchantments.Grim;
import com.crimsonnocturne.game.items.weapon.enchantments.Shocking;
import com.crimsonnocturne.game.items.weapon.missiles.darts.HolyDart;
import com.crimsonnocturne.game.levels.traps.DisintegrationTrap;
import com.crimsonnocturne.game.levels.traps.GrimTrap;
import com.crimsonnocturne.game.sprites.ItemSprite;
import com.crimsonnocturne.motor.utils.Random;

import java.util.HashSet;

public class AntiMagic extends Armor.Glyph {

	private static ItemSprite.Glowing TEAL = new ItemSprite.Glowing( 0x88EEFF );
	
	public static final HashSet<Class> RESISTS = new HashSet<>();
	static {
		RESISTS.add( MagicalSleep.class );
		RESISTS.add( Charm.class );
		RESISTS.add( Weakness.class );
		RESISTS.add( Vulnerable.class );
		RESISTS.add( Hex.class );
		RESISTS.add( Degrade.class );
		
		RESISTS.add( DisintegrationTrap.class );
		RESISTS.add( GrimTrap.class );

		RESISTS.add( ArcaneBomb.class );
		RESISTS.add( HolyBomb.HolyDamage.class );
		RESISTS.add( ScrollOfRetribution.class );
		RESISTS.add( ScrollOfPsionicBlast.class );
		RESISTS.add( ScrollOfTeleportation.class );
		RESISTS.add( HolyDart.class );

		RESISTS.add( GuidingLight.class );
		RESISTS.add( HolyWeapon.class );
		RESISTS.add( Sunray.class );
		RESISTS.add( HolyLance.class );
		RESISTS.add( Smite.class );
		RESISTS.add( Judgement.class );

		RESISTS.add( ElementalBlast.class );
		RESISTS.add( CursedWand.class );
		RESISTS.add( WandOfBlastWave.class );
		RESISTS.add( WandOfDisintegration.class );
		RESISTS.add( WandOfFireblast.class );
		RESISTS.add( WandOfFrost.class );
		RESISTS.add( WandOfLightning.class );
		RESISTS.add( WandOfLivingEarth.class );
		RESISTS.add( WandOfMagicMissile.class );
		RESISTS.add( WandOfPrismaticLight.class );
		RESISTS.add( WandOfTransfusion.class );
		RESISTS.add( WandOfWarding.Ward.class );

		RESISTS.add( ChaliceOfBlood.class );

		RESISTS.add( ElementalStrike.class );
		RESISTS.add( Blazing.class );
		RESISTS.add( Shocking.class );
		RESISTS.add( Grim.class );
		RESISTS.add( Crystal.class );

		RESISTS.add( WarpBeacon.class );
		
		RESISTS.add( DM100.LightningBolt.class );
		RESISTS.add( Shaman.EarthenBolt.class );
		RESISTS.add( CrystalWisp.LightBeam.class );
		RESISTS.add( Warlock.DarkBolt.class );
		RESISTS.add( Eye.DeathGaze.class );
		RESISTS.add( YogFist.BrightFist.LightBeam.class );
		RESISTS.add( YogFist.DarkFist.DarkBolt.class );
	}
	
	@Override
	public int proc(Armor armor, Char attacker, Char defender, int damage) {
		//no proc effect, triggers in Char.damage
		return damage;
	}
	
	public static int drRoll( Char owner, int level ){
		if (level == -1){
			return 0;
		} else {
			return Random.NormalIntRange(
					Math.round(level * genericProcChanceMultiplier(owner)),
					Math.round((3 + (level * 1.5f)) * genericProcChanceMultiplier(owner)));
		}
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return TEAL;
	}

}