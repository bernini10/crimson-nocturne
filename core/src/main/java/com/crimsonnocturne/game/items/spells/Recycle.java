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

package com.crimsonnocturne.game.items.spells;

import com.crimsonnocturne.game.Challenges;
import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.effects.Speck;
import com.crimsonnocturne.game.effects.Transmuting;
import com.crimsonnocturne.game.items.Generator;
import com.crimsonnocturne.game.items.Item;
import com.crimsonnocturne.game.items.potions.Potion;
import com.crimsonnocturne.game.items.potions.brews.Brew;
import com.crimsonnocturne.game.items.potions.elixirs.Elixir;
import com.crimsonnocturne.game.items.potions.exotic.ExoticPotion;
import com.crimsonnocturne.game.items.scrolls.Scroll;
import com.crimsonnocturne.game.items.scrolls.ScrollOfTransmutation;
import com.crimsonnocturne.game.items.scrolls.exotic.ExoticScroll;
import com.crimsonnocturne.game.items.stones.Runestone;
import com.crimsonnocturne.game.items.weapon.missiles.darts.TippedDart;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.plants.Plant;
import com.crimsonnocturne.game.scenes.GameScene;
import com.crimsonnocturne.game.sprites.ItemSpriteSheet;
import com.crimsonnocturne.game.utils.GLog;
import com.crimsonnocturne.motor.utils.Reflection;

public class Recycle extends InventorySpell {
	
	{
		image = ItemSpriteSheet.RECYCLE;

		talentFactor = 2;
		talentChance = 1/(float)Recipe.OUT_QUANTITY;
	}

	@Override
	protected boolean usableOnItem(Item item) {
		return (item instanceof Potion && !(item instanceof Elixir || item instanceof Brew)) ||
				item instanceof Scroll ||
				item instanceof Plant.Seed ||
				item instanceof Runestone ||
				item instanceof TippedDart;
	}

	@Override
	protected void onItemSelected(Item item) {
		Item result;
		do {
			if (item instanceof Potion) {
				result = Generator.randomUsingDefaults(Generator.Category.POTION);
				if (item instanceof ExoticPotion){
					result = Reflection.newInstance(ExoticPotion.regToExo.get(result.getClass()));
				}
			} else if (item instanceof Scroll) {
				result = Generator.randomUsingDefaults(Generator.Category.SCROLL);
				if (item instanceof ExoticScroll){
					result = Reflection.newInstance(ExoticScroll.regToExo.get(result.getClass()));
				}
			} else if (item instanceof Plant.Seed) {
				result = Generator.randomUsingDefaults(Generator.Category.SEED);
			} else if (item instanceof Runestone) {
				result = Generator.randomUsingDefaults(Generator.Category.STONE);
			} else {
				result = TippedDart.randomTipped(1);
			}
		} while (result.getClass() == item.getClass() || Challenges.isItemBlocked(result));
		
		item.detach(curUser.belongings.backpack);
		GLog.p(Messages.get(this, "recycled", result.name()));
		if (!result.collect()){
			Dungeon.level.drop(result, curUser.pos).sprite.drop();
		}
		Transmuting.show(curUser, item, result);
		curUser.sprite.emitter().start(Speck.factory(Speck.CHANGE), 0.2f, 10);

		Recycle next = (Recycle)Dungeon.hero.belongings.getSimilar(curItem);
		if (next != null){
			GameScene.selectItem( next.itemSelector );
		}
	}
	
	@Override
	public int value() {
		return (int)(60 * (quantity/(float)Recipe.OUT_QUANTITY));
	}

	@Override
	public int energyVal() {
		return (int)(12 * (quantity/(float)Recipe.OUT_QUANTITY));
	}
	
	public static class Recipe extends com.crimsonnocturne.game.items.Recipe.SimpleRecipe {

		private static final int OUT_QUANTITY = 12;
		
		{
			inputs =  new Class[]{ScrollOfTransmutation.class};
			inQuantity = new int[]{1};
			
			cost = 12;
			
			output = Recycle.class;
			outQuantity = OUT_QUANTITY;
		}
		
	}
}
