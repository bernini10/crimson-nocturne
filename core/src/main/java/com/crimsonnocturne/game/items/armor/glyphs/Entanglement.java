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

import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.buffs.Buff;
import com.crimsonnocturne.game.effects.CellEmitter;
import com.crimsonnocturne.game.effects.particles.EarthParticle;
import com.crimsonnocturne.game.items.armor.Armor;
import com.crimsonnocturne.game.items.armor.Armor.Glyph;
import com.crimsonnocturne.game.plants.Earthroot;
import com.crimsonnocturne.game.scenes.PixelScene;
import com.crimsonnocturne.game.sprites.ItemSprite;
import com.crimsonnocturne.game.sprites.ItemSprite.Glowing;
import com.crimsonnocturne.motor.utils.Random;

public class Entanglement extends Glyph {
	
	private static ItemSprite.Glowing BROWN = new ItemSprite.Glowing( 0x663300 );
	
	@Override
	public int proc(Armor armor, Char attacker, final Char defender, final int damage ) {

		final int level = Math.max( 0, armor.buffedLvl() );
		float procChance = 1/4f * procChanceMultiplier(defender);

		if (Random.Float() < procChance) {

			float powerMulti = Math.max(1f, procChance);

			Buff.affect( defender, Earthroot.Armor.class ).level( Math.round((5 + 2 * level)*powerMulti) );
			CellEmitter.bottom( defender.pos ).start( EarthParticle.FACTORY, 0.05f, 8 );
			if (defender == Dungeon.hero) PixelScene.shake( 1, 0.4f );
			
		}

		return damage;
	}

	@Override
	public Glowing glowing() {
		return BROWN;
	}
	
}
