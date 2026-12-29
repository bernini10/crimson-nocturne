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

package com.crimsonnocturne.game.levels.rooms.special;

import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.CrimsonNocturne;
import com.crimsonnocturne.game.actors.hero.Belongings;
import com.crimsonnocturne.game.actors.mobs.Mob;
import com.crimsonnocturne.game.actors.mobs.npcs.Shopkeeper;
import com.crimsonnocturne.game.items.Ankh;
import com.crimsonnocturne.game.items.Generator;
import com.crimsonnocturne.game.items.Heap;
import com.crimsonnocturne.game.items.Honeypot;
import com.crimsonnocturne.game.items.Item;
import com.crimsonnocturne.game.items.Stylus;
import com.crimsonnocturne.game.items.Torch;
import com.crimsonnocturne.game.items.armor.LeatherArmor;
import com.crimsonnocturne.game.items.armor.MailArmor;
import com.crimsonnocturne.game.items.armor.PlateArmor;
import com.crimsonnocturne.game.items.armor.ScaleArmor;
import com.crimsonnocturne.game.items.artifacts.TimekeepersHourglass;
import com.crimsonnocturne.game.items.bags.Bag;
import com.crimsonnocturne.game.items.bags.MagicalHolster;
import com.crimsonnocturne.game.items.bags.PotionBandolier;
import com.crimsonnocturne.game.items.bags.ScrollHolder;
import com.crimsonnocturne.game.items.bags.VelvetPouch;
import com.crimsonnocturne.game.items.bombs.Bomb;
import com.crimsonnocturne.game.items.food.SmallRation;
import com.crimsonnocturne.game.items.potions.PotionOfHealing;
import com.crimsonnocturne.game.items.scrolls.ScrollOfIdentify;
import com.crimsonnocturne.game.items.scrolls.ScrollOfMagicMapping;
import com.crimsonnocturne.game.items.scrolls.ScrollOfRemoveCurse;
import com.crimsonnocturne.game.items.spells.Alchemize;
import com.crimsonnocturne.game.items.stones.StoneOfAugmentation;
import com.crimsonnocturne.game.items.weapon.melee.MeleeWeapon;
import com.crimsonnocturne.game.items.weapon.missiles.MissileWeapon;
import com.crimsonnocturne.game.items.weapon.missiles.darts.TippedDart;
import com.crimsonnocturne.game.levels.Level;
import com.crimsonnocturne.game.levels.Terrain;
import com.crimsonnocturne.game.levels.painters.Painter;
import com.crimsonnocturne.game.scenes.GameScene;
import com.crimsonnocturne.motor.utils.Point;
import com.crimsonnocturne.motor.utils.Random;

import java.util.ArrayList;
import java.util.HashMap;

public class ShopRoom extends SpecialRoom {

	protected ArrayList<Item> itemsToSpawn;
	
	@Override
	public int minWidth() {
		return Math.max(7, (int)(Math.sqrt(spacesNeeded())+3));
	}
	
	@Override
	public int minHeight() {
		return Math.max(7, (int)(Math.sqrt(spacesNeeded())+3));
	}

	public int spacesNeeded(){
		if (itemsToSpawn == null) itemsToSpawn = generateItems();

		//sandbags spawn based on current level of an hourglass the player may be holding
		// so, to avoid rare cases of min sizes differing based on that, we ignore all sandbags
		// and then add 4 items in all cases, which is max number of sandbags that can be in the shop
		int spacesNeeded = itemsToSpawn.size();
		for (Item i : itemsToSpawn){
			if (i instanceof TimekeepersHourglass.sandBag){
				spacesNeeded--;
			}
		}
		spacesNeeded += 4;

		//we also add 1 more space, for the shopkeeper
		spacesNeeded++;
		return spacesNeeded;
	}
	
	public void paint( Level level ) {
		
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );

		placeShopkeeper( level );

		placeItems( level );
		
		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}

	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return false; //no wandering or teleporting into shops
	}

	protected void placeShopkeeper(Level level ) {

		int pos = level.pointToCell(center());

		Mob shopkeeper = new Shopkeeper();
		shopkeeper.pos = pos;
		level.mobs.add( shopkeeper );

	}

	protected void placeItems( Level level ){

		if (itemsToSpawn == null){
			itemsToSpawn = generateItems();
		}

		Point entryInset = new Point(entrance());
		if (entryInset.y == top){
			entryInset.y++;
		} else if (entryInset.y == bottom) {
			entryInset.y--;
		} else if (entryInset.x == left){
			entryInset.x++;
		} else {
			entryInset.x--;
		}

		Point curItemPlace = entryInset.clone();

		int inset = 1;

		for (Item item : itemsToSpawn.toArray(new Item[0])) {

			//place items in a clockwise pattern
			if (curItemPlace.x == left+inset && curItemPlace.y != top+inset){
				curItemPlace.y--;
			} else if (curItemPlace.y == top+inset && curItemPlace.x != right-inset){
				curItemPlace.x++;
			} else if (curItemPlace.x == right-inset && curItemPlace.y != bottom-inset){
				curItemPlace.y++;
			} else {
				curItemPlace.x--;
			}

			//once we get to the inset from the entrance again, move another cell inward and loop
			if (curItemPlace.equals(entryInset)){

				if (entryInset.y == top+inset){
					entryInset.y++;
				} else if (entryInset.y == bottom-inset){
					entryInset.y--;
				}
				if (entryInset.x == left+inset){
					entryInset.x++;
				} else if (entryInset.x == right-inset){
					entryInset.x--;
				}
				inset++;

				if (inset > (Math.min(width(), height())-3)/2){
					break; //out of space!
				}

				curItemPlace = entryInset.clone();

				//make sure to step forward again
				if (curItemPlace.x == left+inset && curItemPlace.y != top+inset){
					curItemPlace.y--;
				} else if (curItemPlace.y == top+inset && curItemPlace.x != right-inset){
					curItemPlace.x++;
				} else if (curItemPlace.x == right-inset && curItemPlace.y != bottom-inset){
					curItemPlace.y++;
				} else {
					curItemPlace.x--;
				}
			}

			int cell = level.pointToCell(curItemPlace);
			//prevents high grass from being trampled, potentially dropping dew/seeds onto shop items
			if (level.map[cell] == Terrain.HIGH_GRASS){
				Level.set(cell, Terrain.GRASS, level);
				GameScene.updateMap(cell);
			}
			level.drop( item, cell ).type = Heap.Type.FOR_SALE;
			itemsToSpawn.remove(item);
		}

		//we didn't have enough space to place everything neatly, so now just fill in anything left
		if (!itemsToSpawn.isEmpty()){
			for (Point p : getPoints()){
				int cell = level.pointToCell(p);
				if ((level.map[cell] == Terrain.EMPTY_SP || level.map[cell] == Terrain.EMPTY)
						&& level.heaps.get(cell) == null && level.findMob(cell) == null){
					level.drop( itemsToSpawn.remove(0), level.pointToCell(p) ).type = Heap.Type.FOR_SALE;
				}
				if (itemsToSpawn.isEmpty()){
					break;
				}
			}
		}

		if (!itemsToSpawn.isEmpty()){
			CrimsonNocturne.reportException(new RuntimeException("failed to place all items in a shop!"));
		}

	}
	
	//build-29: o primeiro mascate, no andar 3 (Dungeon.shopOnLevel)
	public static final int ANDAR_INICIO = 3;

	/** build-29: estoque de comeco de jogo, fixo: cura, armadura, salmos e comida, ja identificados
	 *  para o cacador saber o que compra. Nao usa sorteio nem as bolsas/ampulheta (LimitedDrops),
	 *  entao nao mexe no que os mascates dos andares 6, 11 e 16 oferecem. Precos: Shopkeeper.sellPrice. */
	protected static ArrayList<Item> estoqueDoInicio() {
		ArrayList<Item> itens = new ArrayList<>();
		itens.add( new LeatherArmor().identify(false) );
		itens.add( new PotionOfHealing().identify() );
		itens.add( new PotionOfHealing().identify() );
		itens.add( new ScrollOfIdentify().identify() );
		itens.add( new ScrollOfRemoveCurse().identify() );
		itens.add( new ScrollOfMagicMapping().identify() );
		itens.add( new SmallRation() );
		//build-32: duas armas no mascate do andar 3, mais fortes nos modos faceis (Luz de Velas e Breve).
		// Mortal: arma de nivel 1 +1 e +2. Faceis: arma de nivel 1 +2 e de nivel 2 +2 (Vigor 11).
		if (Dungeon.modoFacil()){
			itens.add( armaDaLoja( 1, 2 ) );
			itens.add( armaDaLoja( 2, 2 ) );
		} else {
			itens.add( armaDaLoja( 1, 1 ) );
			itens.add( armaDaLoja( 1, 2 ) );
		}
		return itens;
	}

	/** build-32: arma corpo a corpo de loja: nivel (tier) 1 a 5, +nivel, sem encanto nem maldicao, identificada. */
	public static MeleeWeapon armaDaLoja( int tier, int nivel ){
		tier = Math.max(1, Math.min(5, tier));
		MeleeWeapon w = (MeleeWeapon) Generator.randomUsingDefaults( Generator.wepTiers[tier-1] );
		w.enchant(null);
		w.cursed = false;
		w.level( Math.max(0, nivel) );
		w.identify(false);
		return w;
	}

	/** build-32: o mascate nunca fica sem mercadoria. Quando um item e comprado, sorteia outro para o
	 *  mesmo lugar, de outro tipo e com outro valor. No andar 3 tudo vem identificado (como o estoque
	 *  do comeco); nos outros mascates, tinturas e salmos vem como na loja normal. Usa os sorteios
	 *  padrao (randomUsingDefaults), que nao gastam o baralho de achados dos andares. */
	public static Item reposicao( Item comprado ){
		Item novo = null;
		for (int tentativa = 0; tentativa < 30; tentativa++){
			novo = sortearReposicao();
			if (novo == null) continue;
			boolean diferente = comprado == null
					|| (novo.getClass() != comprado.getClass() && novo.value() != comprado.value());
			//variedade: evita repetir algo igual (mesmo tipo e mesmo nivel) que ja esta a venda
			if (diferente && !jaAVenda( novo )) break;
		}
		return novo;
	}

	private static boolean jaAVenda( Item novo ){
		if (Dungeon.level == null) return false;
		for (Heap h : Dungeon.level.heaps.valueList()){
			if (h.type == Heap.Type.FOR_SALE && h.peek() != null
					&& h.peek().getClass() == novo.getClass() && h.peek().level() == novo.level()){
				return true;
			}
		}
		return false;
	}

	private static Item sortearReposicao(){
		boolean inicio = Dungeon.depth == ANDAR_INICIO;
		boolean facil = Dungeon.modoFacil();
		//tier das armas e armaduras: andar 3 -> 1 e 2; mascate do andar 6 -> 2; 11 -> 3; 16 -> 4; 20 -> 5
		int tierBase = inicio ? 1 : Math.min(5, Dungeon.depth / 5 + 1);
		Item i;
		switch (Random.chances(new float[]{ 30, 15, 25, 20, 10 })){
			case 0: default: { //arma
				int tier = tierBase + (Random.Int(2) == 0 ? 0 : 1);
				int nivel = inicio
						? (facil ? Random.IntRange(1, 3) : Random.IntRange(0, 2))
						: (facil ? Random.IntRange(1, 2) : Random.IntRange(0, 1));
				if (inicio && tier >= 2 && !facil) nivel = Math.min(nivel, 1);
				return armaDaLoja( Math.min(5, tier), nivel );
			}
			case 1: { //armadura
				com.crimsonnocturne.game.items.armor.Armor a;
				switch (Math.min(5, tierBase + 1)){
					case 2: default: a = new LeatherArmor(); break;
					case 3: a = new MailArmor(); break;
					case 4: a = new ScaleArmor(); break;
					case 5: a = new PlateArmor(); break;
				}
				a.inscribe(null);
				a.cursed = false;
				a.level( facil ? Random.IntRange(1, 2) : Random.IntRange(0, 1) );
				a.identify(false);
				return a;
			}
			case 2: //tintura
				i = Generator.randomUsingDefaults( Generator.Category.POTION );
				break;
			case 3: //salmo
				i = Generator.randomUsingDefaults( Generator.Category.SCROLL );
				break;
			case 4: //comida
				i = Random.Int(2) == 0 ? new SmallRation() : new com.crimsonnocturne.game.items.food.Food();
				return i;
		}
		if (i != null && inicio) i.identify();
		return i;
	}

	protected static ArrayList<Item> generateItems() {

		if (Dungeon.depth == ANDAR_INICIO) return estoqueDoInicio();

		ArrayList<Item> itemsToSpawn = new ArrayList<>();

		MeleeWeapon w;
		MissileWeapon m;
		switch (Dungeon.depth) {
		case 6: default:
			w = (MeleeWeapon) Generator.random(Generator.wepTiers[1]);
			m = (MissileWeapon) Generator.random(Generator.misTiers[1]);
			itemsToSpawn.add( new LeatherArmor().identify(false) );
			break;
			
		case 11:
			w = (MeleeWeapon) Generator.random(Generator.wepTiers[2]);
			m = (MissileWeapon) Generator.random(Generator.misTiers[2]);
			itemsToSpawn.add( new MailArmor().identify(false) );
			break;
			
		case 16:
			w = (MeleeWeapon) Generator.random(Generator.wepTiers[3]);
			m = (MissileWeapon) Generator.random(Generator.misTiers[3]);
			itemsToSpawn.add( new ScaleArmor().identify(false) );
			break;

		case 20: case 21:
			w = (MeleeWeapon) Generator.random(Generator.wepTiers[4]);
			m = (MissileWeapon) Generator.random(Generator.misTiers[4]);
			itemsToSpawn.add( new PlateArmor().identify(false) );
			itemsToSpawn.add( new Torch() );
			itemsToSpawn.add( new Torch() );
			itemsToSpawn.add( new Torch() );
			break;
		}
		w.enchant(null);
		w.cursed = false;
		w.level(0);
		w.identify(false);
		itemsToSpawn.add(w);

		m.enchant(null);
		m.cursed = false;
		m.level(0);
		m.identify(false);
		itemsToSpawn.add(m);
		
		itemsToSpawn.add( TippedDart.randomTipped(2) );

		itemsToSpawn.add( new Alchemize().quantity(Random.IntRange(2, 3)));

		Bag bag = ChooseBag(Dungeon.hero.belongings);
		if (bag != null) {
			itemsToSpawn.add(bag);
		}

		itemsToSpawn.add( new PotionOfHealing() );
		itemsToSpawn.add( Generator.randomUsingDefaults( Generator.Category.POTION ) );
		itemsToSpawn.add( Generator.randomUsingDefaults( Generator.Category.POTION ) );

		itemsToSpawn.add( new ScrollOfIdentify() );
		itemsToSpawn.add( new ScrollOfRemoveCurse() );
		itemsToSpawn.add( new ScrollOfMagicMapping() );

		for (int i=0; i < 2; i++)
			itemsToSpawn.add( Random.Int(2) == 0 ?
					Generator.randomUsingDefaults( Generator.Category.POTION ) :
					Generator.randomUsingDefaults( Generator.Category.SCROLL ) );


		itemsToSpawn.add( new SmallRation() );
		itemsToSpawn.add( new SmallRation() );
		
		switch (Random.Int(4)){
			case 0:
				itemsToSpawn.add( new Bomb() );
				break;
			case 1:
			case 2:
				itemsToSpawn.add( new Bomb.DoubleBomb() );
				break;
			case 3:
				itemsToSpawn.add( new Honeypot() );
				break;
		}

		itemsToSpawn.add( new Ankh() );
		itemsToSpawn.add( new StoneOfAugmentation() );

		TimekeepersHourglass hourglass = Dungeon.hero.belongings.getItem(TimekeepersHourglass.class);
		if (hourglass != null && hourglass.isIdentified() && !hourglass.cursed){
			int bags = 0;
			//creates the given float percent of the remaining bags to be dropped.
			//this way players who get the hourglass late can still max it, usually.
			switch (Dungeon.depth) {
				case 6:
					bags = (int)Math.ceil(( 5-hourglass.sandBags) * 0.20f ); break;
				case 11:
					bags = (int)Math.ceil(( 5-hourglass.sandBags) * 0.25f ); break;
				case 16:
					bags = (int)Math.ceil(( 5-hourglass.sandBags) * 0.50f ); break;
				case 20: case 21:
					bags = (int)Math.ceil(( 5-hourglass.sandBags) * 0.80f ); break;
			}

			for(int i = 1; i <= bags; i++){
				itemsToSpawn.add( new TimekeepersHourglass.sandBag());
				hourglass.sandBags ++;
			}
		}

		Item rare;
		switch (Random.Int(10)){
			case 0:
				rare = Generator.random( Generator.Category.WAND );
				rare.level( 0 );
				break;
			case 1:
				rare = Generator.random(Generator.Category.RING);
				rare.level( 0 );
				break;
			case 2:
				rare = Generator.random( Generator.Category.ARTIFACT );
				break;
			default:
				rare = new Stylus();
		}
		rare.cursed = false;
		rare.cursedKnown = true;
		itemsToSpawn.add( rare );

		//use a new generator here to prevent items in shop stock affecting levelgen RNG (e.g. sandbags)
		//we can use a random long for the seed as it will be the same long every time
		Random.pushGenerator(Random.Long());
			Random.shuffle(itemsToSpawn);
		Random.popGenerator();

		return itemsToSpawn;
	}

	protected static Bag ChooseBag(Belongings pack){

		//generate a hashmap of all valid bags.
		HashMap<Bag, Integer> bags = new HashMap<>();
		if (!Dungeon.LimitedDrops.VELVET_POUCH.dropped()) bags.put(new VelvetPouch(), 1);
		if (!Dungeon.LimitedDrops.SCROLL_HOLDER.dropped()) bags.put(new ScrollHolder(), 0);
		if (!Dungeon.LimitedDrops.POTION_BANDOLIER.dropped()) bags.put(new PotionBandolier(), 0);
		if (!Dungeon.LimitedDrops.MAGICAL_HOLSTER.dropped()) bags.put(new MagicalHolster(), 0);

		if (bags.isEmpty()) return null;

		//count up items in the main bag
		for (Item item : pack.backpack.items) {
			for (Bag bag : bags.keySet()){
				if (bag.canHold(item)){
					bags.put(bag, bags.get(bag)+1);
				}
			}
		}

		//find which bag will result in most inventory savings, drop that.
		Bag bestBag = null;
		for (Bag bag : bags.keySet()){
			if (bestBag == null){
				bestBag = bag;
			} else if (bags.get(bag) > bags.get(bestBag)){
				bestBag = bag;
			}
		}

		if (bestBag instanceof VelvetPouch){
			Dungeon.LimitedDrops.VELVET_POUCH.drop();
		} else if (bestBag instanceof ScrollHolder){
			Dungeon.LimitedDrops.SCROLL_HOLDER.drop();
		} else if (bestBag instanceof PotionBandolier){
			Dungeon.LimitedDrops.POTION_BANDOLIER.drop();
		} else if (bestBag instanceof MagicalHolster){
			Dungeon.LimitedDrops.MAGICAL_HOLSTER.drop();
		}

		return bestBag;

	}

}
