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

package com.crimsonnocturne.game.items.rings;

import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.blobs.Electricity;
import com.crimsonnocturne.game.actors.blobs.ToxicGas;
import com.crimsonnocturne.game.actors.buffs.Burning;
import com.crimsonnocturne.game.actors.buffs.Chill;
import com.crimsonnocturne.game.actors.buffs.Corrosion;
import com.crimsonnocturne.game.actors.buffs.Frost;
import com.crimsonnocturne.game.actors.buffs.Ooze;
import com.crimsonnocturne.game.actors.buffs.Paralysis;
import com.crimsonnocturne.game.actors.buffs.Poison;
import com.crimsonnocturne.game.items.armor.glyphs.AntiMagic;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.sprites.ItemSpriteSheet;

import java.util.HashSet;

public class RingOfElements extends Ring {

	{
		icon = ItemSpriteSheet.Icons.RING_ELEMENTS;
		buffClass = Resistance.class;
	}

	//'elemental' effects are 17.5% weaker per level
	private static final float RESIST_FACTOR = 0.825f;

	public static float elementalPowerMultiplier( int bonus ){
		return (float)Math.pow(RESIST_FACTOR, bonus);
	}

	public static float elementalPowerMultiplier( Char target ){
		return elementalPowerMultiplier(getBuffedBonus(target, Resistance.class));
	}

	@Override
	protected RingBuff buff( ) {
		return new Resistance();
	}

	public class Resistance extends RingBuff {}

	@Override
	public String statsInfo() {
		if (isIdentified()){
			String info = Messages.get(this, "stats",
					Messages.decimalFormat("#.##", 100f * (1f - elementalPowerMultiplier(soloBuffedBonus()))));

			if (isEquipped(Dungeon.hero) && soloBuffedBonus() != combinedBuffedBonus(Dungeon.hero)){
				info += "\n\n" + Messages.get(this, "combined_stats",
						Messages.decimalFormat("#.##", 100f * (1f - elementalPowerMultiplier(combinedBuffedBonus(Dungeon.hero)))));
			}

			return info;
		} else {
			return Messages.get(this, "typical_stats", Messages.decimalFormat("#.##", 100*(1f - elementalPowerMultiplier(1))));
		}
	}

	@Override
	public String upgradeStat1(int level){
		if (cursed && cursedKnown) level = Math.min(-1, level-3);
		return Messages.decimalFormat("#.##", 100f * (1f - elementalPowerMultiplier(level+1))) + "%";
	}

	public static final HashSet<Class> RESISTS = new HashSet<>();
	static {
		RESISTS.add( Burning.class );
		RESISTS.add( Chill.class );
		RESISTS.add( Frost.class );
		RESISTS.add( Ooze.class );
		RESISTS.add( Paralysis.class );
		RESISTS.add( Poison.class );
		RESISTS.add( Corrosion.class );

		RESISTS.add( ToxicGas.class );
		RESISTS.add( Electricity.class );

		RESISTS.addAll( AntiMagic.RESISTS );
	}

	public static float resist( Char target, Class effect ){
		float factor = elementalPowerMultiplier(target);
		if (factor == 1f){
			return 1f;
		}

		for (Class c : RESISTS){
			if (c.isAssignableFrom(effect)){
				return factor;
			}
		}

		return 1f;
	}


}
