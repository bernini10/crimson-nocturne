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

package com.crimsonnocturne.game.levels.rooms.quest.vault;

import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.mobs.Mob;
import com.crimsonnocturne.game.actors.mobs.quest.vault.VaultDM100;
import com.crimsonnocturne.game.actors.mobs.quest.vault.VaultSkeleton;
import com.crimsonnocturne.game.levels.Level;
import com.crimsonnocturne.game.levels.Terrain;
import com.crimsonnocturne.game.levels.VaultLevel;
import com.crimsonnocturne.game.levels.painters.Painter;
import com.crimsonnocturne.game.levels.rooms.Room;
import com.crimsonnocturne.motor.utils.Point;
import com.crimsonnocturne.motor.utils.Random;

import java.util.ArrayList;

public class VaultRingsRoom extends VaultRoom {

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1 , Terrain.EMPTY );

		Painter.fill(level, left+2, top+2, 3, 3, Terrain.WALL);
		Painter.fill(level, right-4, top+2, 3, 3, Terrain.WALL);
		Painter.fill(level, left+2, bottom-4, 3, 3, Terrain.WALL);
		Painter.fill(level, right-4, bottom-4, 3, 3, Terrain.WALL);

		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}

		boolean nextToEntry = false;
		for (Room r : connected.keySet()){
			if (r.isEntrance()){
				nextToEntry = true;
			}
		}

		Mob enemy;
		boolean valid;
		ArrayList<Class<?extends Mob>> toReturn = new ArrayList<>();
		do {
			valid = true;
			enemy = level.createMob();
			//no space for large enemies
			if (Char.hasProp(enemy, Char.Property.LARGE)){
				valid = false;
			}
			//only T1 enemies next to entrance
			if (nextToEntry && !(enemy instanceof VaultSkeleton || enemy instanceof VaultDM100)){
				valid = false;
			}
			if (!valid){
				toReturn.add(enemy.getClass());
			}
		} while (!valid);
		do {
			enemy.pos = level.pointToCell(random(1));
		} while (level.map[enemy.pos] == Terrain.WALL);
		enemy.state = enemy.WANDERING;
		level.mobs.add(enemy);

		int[] wanderPositions = new int[]{
				level.pointToCell(new Point(left+1, top+1)),
				level.pointToCell(new Point(left+1, top+5)),
				level.pointToCell(new Point(left+1, top+9)),
				level.pointToCell(new Point(left+5, top+1)),
				level.pointToCell(new Point(left+5, top+5)),
				level.pointToCell(new Point(left+5, top+9)),
				level.pointToCell(new Point(left+9, top+1)),
				level.pointToCell(new Point(left+9, top+5)),
				level.pointToCell(new Point(left+9, top+9))
		};
		Random.shuffle(wanderPositions);
		enemy.setupStealthGameplayWanderPositions(wanderPositions, 0);

		for (Class<?extends Mob> cls : toReturn){
			((VaultLevel) level).returnMob(cls);
		}

	}

}
