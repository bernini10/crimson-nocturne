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

package com.crimsonnocturne.game.levels.traps;

import com.crimsonnocturne.game.Assets;
import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.actors.Actor;
import com.crimsonnocturne.game.actors.blobs.Blob;
import com.crimsonnocturne.game.actors.blobs.Freezing;
import com.crimsonnocturne.game.actors.buffs.Buff;
import com.crimsonnocturne.game.actors.mobs.Mob;
import com.crimsonnocturne.game.effects.Splash;
import com.crimsonnocturne.game.scenes.GameScene;
import com.crimsonnocturne.motor.utils.BArray;
import com.crimsonnocturne.motor.noosa.audio.Sample;
import com.crimsonnocturne.motor.utils.PathFinder;

public class FrostTrap extends Trap {

	{
		color = WHITE;
		shape = STARS;
	}

	@Override
	public void activate() {
		
		if (Dungeon.level.heroFOV[ pos ]){
			Splash.at( pos, 0xFFB2D6FF, 5);
			Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		}
		
		PathFinder.buildDistanceMap( pos, BArray.not( Dungeon.level.solid, null ), 2 );
		for (int i = 0; i < PathFinder.distance.length; i++) {
			if (PathFinder.distance[i] < Integer.MAX_VALUE) {
				GameScene.add(Blob.seed(i, 20, Freezing.class));
				if (Actor.findChar(i) instanceof Mob){
					Buff.prolong(Actor.findChar(i), Trap.HazardAssistTracker.class, HazardAssistTracker.DURATION);
				}
			}
		}
	}
}
