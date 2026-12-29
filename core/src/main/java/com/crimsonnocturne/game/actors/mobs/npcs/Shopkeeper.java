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

package com.crimsonnocturne.game.actors.mobs.npcs;

import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.CrimsonNocturne;
import com.crimsonnocturne.game.Statistics;
import com.crimsonnocturne.game.actors.Actor;
import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.blobs.Blob;
import com.crimsonnocturne.game.actors.buffs.AscensionChallenge;
import com.crimsonnocturne.game.actors.buffs.BlobImmunity;
import com.crimsonnocturne.game.actors.buffs.Buff;
import com.crimsonnocturne.game.effects.CellEmitter;
import com.crimsonnocturne.game.effects.Speck;
import com.crimsonnocturne.game.effects.particles.ElmoParticle;
import com.crimsonnocturne.game.items.Heap;
import com.crimsonnocturne.game.items.Item;
import com.crimsonnocturne.game.items.armor.Armor;
import com.crimsonnocturne.game.items.weapon.missiles.MissileWeapon;
import com.crimsonnocturne.game.journal.Notes;
import com.crimsonnocturne.game.levels.rooms.special.ShopRoom;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.scenes.GameScene;
import com.crimsonnocturne.game.scenes.PixelScene;
import com.crimsonnocturne.game.sprites.ItemSprite;
import com.crimsonnocturne.game.sprites.ShopkeeperSprite;
import com.crimsonnocturne.game.ui.CurrencyIndicator;
import com.crimsonnocturne.game.utils.GLog;
import com.crimsonnocturne.game.windows.WndBag;
import com.crimsonnocturne.game.windows.WndOptions;
import com.crimsonnocturne.game.windows.WndTitledMessage;
import com.crimsonnocturne.game.windows.WndTradeItem;
import com.crimsonnocturne.motor.noosa.Game;
import com.crimsonnocturne.motor.noosa.Image;
import com.crimsonnocturne.motor.utils.BArray;
import com.crimsonnocturne.motor.utils.Bundlable;
import com.crimsonnocturne.motor.utils.Bundle;
import com.crimsonnocturne.motor.utils.Callback;
import com.crimsonnocturne.motor.utils.PathFinder;

import java.util.ArrayList;

public class Shopkeeper extends NPC {

	{
		spriteClass = ShopkeeperSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	public static int MAX_BUYBACK_HISTORY = 3;
	public ArrayList<Item> buybackItems = new ArrayList<>();

	private int turnsSinceHarmed = -1;

	@Override
	public Notes.Landmark landmark() {
		return Notes.Landmark.SHOP;
	}

	@Override
	protected boolean act() {

		if (turnsSinceHarmed >= 0){
			turnsSinceHarmed ++;
		}

		sprite.turnTo( pos, Dungeon.hero.pos );
		spend( TICK );
		return super.act();
	}
	
	@Override
	public void damage( int dmg, Object src ) {
		processHarm();
	}
	
	@Override
	public boolean add( Buff buff ) {
		if (buff.type == Buff.buffType.NEGATIVE){
			processHarm();
		}
		return false;
	}

	public void processHarm(){

		//do nothing if the shopkeeper is out of the hero's FOV
		if (!Dungeon.level.heroFOV[pos]){
			return;
		}

		if (turnsSinceHarmed == -1){
			turnsSinceHarmed = 0;
			yell(Messages.get(this, "warn"));

			//use a new actor as we can't clear the gas while we're in the middle of processing it
			Actor.add(new Actor() {
				{
					actPriority = VFX_PRIO;
				}

				@Override
				protected boolean act() {
					//cleanses all harmful blobs in the shop
					ArrayList<Blob> blobs = new ArrayList<>();
					for (Class c : new BlobImmunity().immunities()){
						Blob b = Dungeon.level.blobs.get(c);
						if (b != null && b.volume > 0){
							blobs.add(b);
						}
					}

					PathFinder.buildDistanceMap( pos, BArray.not( Dungeon.level.solid, null ), 4 );

					for (int i=0; i < Dungeon.level.length(); i++) {
						if (PathFinder.distance[i] < Integer.MAX_VALUE) {

							boolean affected = false;
							for (Blob blob : blobs) {
								if (blob.cur[i] > 0) {
									blob.clear(i);
									affected = true;
								}
							}

							if (affected && Dungeon.level.heroFOV[i]) {
								CellEmitter.get( i ).burst( Speck.factory( Speck.DISCOVER ), 2 );
							}

						}
					}
					Actor.remove(this);
					return true;
				}
			});

		//There is a 1 turn buffer before more damage/debuffs make the shopkeeper flee
		//This is mainly to prevent stacked effects from causing an instant flee
		} else if (turnsSinceHarmed >= 1) {
			flee();
		}
	}
	
	public void flee() {
		destroy();

		Notes.remove( landmark() );
		GLog.newLine();
		GLog.n(Messages.get(this, "flee"));

		if (sprite != null) {
			sprite.killAndErase();
			CellEmitter.get(pos).burst(ElmoParticle.FACTORY, 6);
		}
	}
	
	@Override
	public void destroy() {
		super.destroy();
		for (Heap heap: Dungeon.level.heaps.valueList()) {
			if (heap.type == Heap.Type.FOR_SALE) {
				if (CrimsonNocturne.scene() instanceof GameScene) {
					CellEmitter.get(heap.pos).burst(ElmoParticle.FACTORY, 4);
				}
				if (heap.size() == 1) {
					heap.destroy();
				} else {
					heap.items.remove(heap.size()-1);
					heap.type = Heap.Type.HEAP;
				}
			}
		}
	}
	
	@Override
	public boolean reset() {
		return true;
	}

	//shopkeepers are greedy!
	public static int sellPrice(Item item){
		//build-29: o mascate do andar 3 cobra 3x o valor (os outros cobram 10x, 15x, 20x),
		// para caber nos ducados achados nos andares 1 a 3
		//build-32: nos modos faceis, as armas do mascate do andar 3 custam 2x o valor, para que a lamina
		// mais forte (cutelo +2, 240) caiba no ouro dos andares 1 e 2 (cerca de 300 em media)
		if (Dungeon.depth == ShopRoom.ANDAR_INICIO){
			if (Dungeon.modoFacil() && item instanceof com.crimsonnocturne.game.items.weapon.melee.MeleeWeapon) return item.value() * PRECO_ARMA_FACIL;
			return item.value() * PRECO_INICIO;
		}
		return item.value() * 5 * (Dungeon.depth / 5 + 1);
	}

	public static final int PRECO_INICIO = 3;
	public static final int PRECO_ARMA_FACIL = 2;

	/** build-32: depois de uma compra, o mascate poe outra mercadoria (sorteada em ShopRoom.reposicao,
	 *  de outro tipo e outro valor) no lugar do item vendido. Se o lugar ficou ocupado (por exemplo o
	 *  item comprado caiu no chao com o alforje cheio), usa uma casa vizinha livre da loja.
	 *  Nada acontece se o mascate nao esta no andar (fugiu). Chamar na thread de desenho. */
	public static void repor( int cell, Item comprado ){
		if (Dungeon.level == null) return;
		boolean temMascate = false;
		for (com.crimsonnocturne.game.actors.mobs.Mob m : Dungeon.level.mobs){
			if (m instanceof Shopkeeper && m.isAlive()){ temMascate = true; break; }
		}
		if (!temMascate) return;

		int lugar = -1;
		if (Dungeon.level.heaps.get(cell) == null){
			lugar = cell;
		} else {
			for (int n : PathFinder.NEIGHBOURS8){
				int c = cell + n;
				if (c < 0 || c >= Dungeon.level.length()) continue;
				if (Dungeon.level.map[c] == com.crimsonnocturne.game.levels.Terrain.EMPTY_SP
						&& Dungeon.level.heaps.get(c) == null
						&& Actor.findChar(c) == null){
					lugar = c;
					break;
				}
			}
		}
		if (lugar == -1) return;

		Item novo = ShopRoom.reposicao( comprado );
		if (novo == null) return;
		Heap h = Dungeon.level.drop( novo, lugar );
		h.type = Heap.Type.FOR_SALE;
		if (h.sprite != null) h.sprite.view( h );
		if (CrimsonNocturne.scene() instanceof GameScene){
			CellEmitter.get( lugar ).burst( ElmoParticle.FACTORY, 4 );
		}
		GLog.i( Messages.get(Shopkeeper.class, "repoe") );
	}
	
	public static WndBag sell() {
		return GameScene.selectItem( itemSelector );
	}

	public static boolean canSell(Item item){
		if (item.value() <= 0)                                              return false;
		if (item.unique && !item.stackable)                                 return false;
		if (item instanceof Armor && ((Armor) item).checkSeal() != null)    return false;
		if (item.isEquipped(Dungeon.hero) && item.cursed)                   return false;
		return true;
	}

	private static WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(Shopkeeper.class, "sell");
		}

		@Override
		public boolean itemSelectable(Item item) {
			return Shopkeeper.canSell(item);
		}

		@Override
		public void onSelect( Item item ) {
			if (item != null && Dungeon.hero != null && Dungeon.hero.isAlive()) {
				WndBag parentWnd = sell();
				GameScene.show( new WndTradeItem( item, parentWnd ) );
			}
		}
	};

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) {
			return true;
		}
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				String[] options = new String[2+ buybackItems.size()];
				int maxLen = PixelScene.landscape() ? 30 : 25;
				int i = 0;
				options[i++] = Messages.get(Shopkeeper.this, "sell");
				options[i++] = Messages.get(Shopkeeper.this, "talk");
				for (Item item : buybackItems){
					options[i] = Messages.get(Heap.class, "for_sale", item.value(), Messages.titleCase(item.title()));
					if (options[i].length() > maxLen) options[i] = options[i].substring(0, maxLen-3) + "...";
					i++;
				}
				CurrencyIndicator.showGold = true;
				GameScene.show(new WndOptions(sprite(), Messages.titleCase(name()), description(), options){
					@Override
					protected void onSelect(int index) {
						super.onSelect(index);
						if (index == 0){
							sell();
						} else if (index == 1){
							GameScene.show(new WndTitledMessage(sprite(), Messages.titleCase(name()), chatText()));
						} else if (index > 1){
							GLog.i(Messages.get(Shopkeeper.this, "buyback"));
							Item returned = buybackItems.remove(index-2);
							Dungeon.gold -= returned.value();
							Statistics.goldCollected -= returned.value();
							if (returned instanceof MissileWeapon && returned.isUpgradable()){
								Buff.affect(Dungeon.hero, MissileWeapon.UpgradedSetTracker.class).levelThresholds.put(((MissileWeapon) returned).setID, returned.level());
							}
							if (!returned.doPickUp(Dungeon.hero)){
								Dungeon.level.drop(returned, Dungeon.hero.pos);
							}
						}
					}

					@Override
					protected boolean enabled(int index) {
						if (index > 1){
							return Dungeon.gold >= buybackItems.get(index-2).value();
						} else {
							return super.enabled(index);
						}
					}

					@Override
					protected boolean hasIcon(int index) {
						return index > 1;
					}

					@Override
					protected Image getIcon(int index) {
						if (index > 1){
							return new ItemSprite(buybackItems.get(index-2));
						}
						return null;
					}

					@Override
					public void hide() {
						super.hide();
						CurrencyIndicator.showGold = false;
					}
				});
			}
		});
		return true;
	}

	public String chatText(){
		if (Dungeon.hero.buff(AscensionChallenge.class) != null){
			return Messages.get(this, "talk_ascent");
		}
		switch (Dungeon.depth){
			case ShopRoom.ANDAR_INICIO:
				return Messages.get(this, "talk_inicio");
			case 6: default:
				return Messages.get(this, "talk_prison_intro") + "\n\n" + Messages.get(this, "talk_prison_" + Dungeon.hero.heroClass.name());
			case 11:
				return Messages.get(this, "talk_caves");
			case 16:
				return Messages.get(this, "talk_city");
			case 20:
				return Messages.get(this, "talk_halls");
		}
	}

	public static String BUYBACK_ITEMS = "buyback_items";

	public static String TURNS_SINCE_HARMED = "turns_since_harmed";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(BUYBACK_ITEMS, buybackItems);
		bundle.put(TURNS_SINCE_HARMED, turnsSinceHarmed);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		buybackItems.clear();
		if (bundle.contains(BUYBACK_ITEMS)){
			for (Bundlable i : bundle.getCollection(BUYBACK_ITEMS)){
				buybackItems.add((Item) i);
			}
		}
		turnsSinceHarmed = bundle.contains(TURNS_SINCE_HARMED) ? bundle.getInt(TURNS_SINCE_HARMED) : -1;
	}
}
