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

package com.crimsonnocturne.game.items.potions.exotic;

import com.crimsonnocturne.game.Assets;
import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.actors.Actor;
import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.blobs.Freezing;
import com.crimsonnocturne.game.actors.buffs.Buff;
import com.crimsonnocturne.game.actors.buffs.Roots;
import com.crimsonnocturne.game.sprites.ItemSpriteSheet;
import com.crimsonnocturne.motor.noosa.audio.Sample;
import com.crimsonnocturne.motor.utils.PathFinder;

public class PotionOfSnapFreeze extends ExoticPotion {
	
	{
		icon = ItemSpriteSheet.Icons.POTION_SNAPFREEZ;
	}
	
	@Override
	public void shatter(int cell) {

		splash( cell );
		if (Dungeon.level.heroFOV[cell]) {
			identify();

			Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		}
		
		for (int offset : PathFinder.NEIGHBOURS9){
			if (!Dungeon.level.solid[cell+offset]) {
				
				Freezing.affect( cell + offset );
				
				Char ch = Actor.findChar( cell + offset);
				if (ch != null){
					Buff.prolong(ch, Roots.class, Roots.DURATION*2f);
				}
				
			}
		}
	}
}
