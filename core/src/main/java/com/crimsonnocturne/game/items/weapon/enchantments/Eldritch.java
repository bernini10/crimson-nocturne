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

package com.crimsonnocturne.game.items.weapon.enchantments;

import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.actors.Actor;
import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.buffs.Buff;
import com.crimsonnocturne.game.actors.buffs.Terror;
import com.crimsonnocturne.game.actors.buffs.Vertigo;
import com.crimsonnocturne.game.effects.Flare;
import com.crimsonnocturne.game.items.weapon.Weapon;
import com.crimsonnocturne.game.sprites.ItemSprite;
import com.crimsonnocturne.motor.utils.Random;

public class Eldritch extends Weapon.Enchantment {

	private static ItemSprite.Glowing GREY = new ItemSprite.Glowing( 0x222222 );

	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		int level = Math.max( 0, weapon.buffedLvl() );

		// lvl 0 - 25%
		// lvl 1 - 40%
		// lvl 2 - 50%
		float procChance = (level+1f)/(level+4f) * procChanceMultiplier(attacker);
		if (Random.Float() < procChance) {

			float powerMulti = Math.max(1f, procChance);

			for (Char ch : Actor.chars()){
				if (ch == attacker || ch == defender || ch.alignment == attacker.alignment){
					continue;
				}
				if (ch.fieldOfView != null && (ch.fieldOfView[attacker.pos] || ch.fieldOfView[defender.pos])){
					if (ch == Dungeon.hero){
						Buff.affect( defender, Vertigo.class, 5f );
					} else {
						Buff.affect(ch, Terror.class, powerMulti * 5f).object = attacker.id();
					}
				}
			}

			new Flare( 5, 24 ).color( 0xFF0000, true ).show( attacker.sprite, 1f );
		}

		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GREY;
	}
}
