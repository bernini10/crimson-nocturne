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

package com.crimsonnocturne.game.items.quest;

import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.actors.hero.Hero;
import com.crimsonnocturne.game.items.scrolls.ScrollOfTeleportation;
import com.crimsonnocturne.game.items.spells.Spell;
import com.crimsonnocturne.game.journal.Catalog;
import com.crimsonnocturne.game.sprites.ItemSprite;
import com.crimsonnocturne.game.sprites.ItemSpriteSheet;

public class VaultBeacon extends Spell {

	{
		image = ItemSpriteSheet.RETURN_BEACON;

		stackable = true;
		unique = true;
	}

	@Override
	protected void onCast(Hero hero) {
		if (ScrollOfTeleportation.teleportToLocation(hero, Dungeon.level.entrance())){
			hero.spendAndNext( 1f );
			Catalog.countUse(getClass());
			detach(hero.belongings.backpack);
		}
	}

	private static final ItemSprite.Glowing WHITE = new ItemSprite.Glowing( 0xFFFFFF );

	@Override
	public ItemSprite.Glowing glowing() {
		return WHITE;
	}

}
