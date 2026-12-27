/*
 * Crimson Nocturne
 * Copyright (C) 2026 Crimson Nocturne
 *
 * Este programa e software livre: voce pode redistribui-lo e/ou modifica-lo
 * sob os termos da GNU General Public License, versao 3 ou posterior.
 */

package com.crimsonnocturne.game.ui;

import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.actors.hero.Hero;
import com.crimsonnocturne.game.actors.mobs.Mob;
import com.crimsonnocturne.game.items.Item;
import com.crimsonnocturne.game.items.potions.Potion;
import com.crimsonnocturne.game.items.potions.PotionOfHealing;
import com.crimsonnocturne.game.items.potions.elixirs.ElixirOfAquaticRejuvenation;
import com.crimsonnocturne.game.items.potions.elixirs.ElixirOfHoneyedHealing;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.scenes.GameScene;
import com.crimsonnocturne.game.utils.GLog;

//Crimson Nocturne (build-23): acoes rapidas usadas pelos botoes na tela, pelo teclado e pelo controle.
//- atacar(): golpeia o inimigo mais proximo; se nenhum esta ao alcance, anda ate o mais proximo a vista
//  (igual a tocar nele no mapa).
//- curar(): bebe um consumivel de vida JA CONHECIDO (tintura curativa, filtro do balsamo de mel,
//  filtro de cura das mares). Tinturas desconhecidas nunca sao usadas, para nao revelar nada.
public class AcoesRapidas {

	private static boolean podeAgir(){
		Hero h = Dungeon.hero;
		return h != null && h.isAlive() && h.ready && !GameScene.interfaceBlockingHero();
	}

	//inimigo que o botao de ataque vai golpear (ou null se nao ha nenhum a vista)
	public static Mob alvo(){
		Hero h = Dungeon.hero;
		if (h == null || Dungeon.level == null) return null;
		Mob alvo = null;
		int melhor = Integer.MAX_VALUE;
		boolean alcanca = false;
		int v = h.visibleEnemies();
		for (int i = 0; i < v; i++){
			Mob m = h.visibleEnemy( i );
			if (m == null || !m.isAlive()) continue;
			boolean pode = h.canAttack( m );
			int d = Dungeon.level.distance( h.pos, m.pos );
			//primeiro quem ja esta ao alcance; entre iguais, o mais perto
			if (alvo == null || (pode && !alcanca) || (pode == alcanca && d < melhor)){
				alvo = m;
				melhor = d;
				alcanca = pode;
			}
		}
		return alvo;
	}

	public static boolean atacar(){
		if (!podeAgir()) return false;
		Mob alvo = alvo();
		if (alvo == null){
			GLog.i( Messages.get( AcoesRapidas.class, "sem_alvo" ) );
			return false;
		}
		AttackIndicator.target( alvo );
		Hero h = Dungeon.hero;
		if (h.handle( alvo.pos )){
			h.next();
		}
		return true;
	}

	//consumivel de vida que a cura rapida vai usar (o mais comum primeiro)
	public static Item itemDeCura(){
		Hero h = Dungeon.hero;
		if (h == null) return null;
		for (PotionOfHealing p : h.belongings.getAllItems( PotionOfHealing.class )){
			if (p.isKnown()) return p;
		}
		for (ElixirOfHoneyedHealing e : h.belongings.getAllItems( ElixirOfHoneyedHealing.class )){
			return e;
		}
		for (ElixirOfAquaticRejuvenation e : h.belongings.getAllItems( ElixirOfAquaticRejuvenation.class )){
			return e;
		}
		return null;
	}

	public static int quantidadeDeCura(){
		Hero h = Dungeon.hero;
		if (h == null) return 0;
		int n = 0;
		for (PotionOfHealing p : h.belongings.getAllItems( PotionOfHealing.class )){
			if (p.isKnown()) n += p.quantity();
		}
		for (ElixirOfHoneyedHealing e : h.belongings.getAllItems( ElixirOfHoneyedHealing.class )){
			n += e.quantity();
		}
		for (ElixirOfAquaticRejuvenation e : h.belongings.getAllItems( ElixirOfAquaticRejuvenation.class )){
			n += e.quantity();
		}
		return n;
	}

	public static boolean curar(){
		if (!podeAgir()) return false;
		Item item = itemDeCura();
		if (item == null){
			GLog.w( Messages.get( AcoesRapidas.class, "sem_cura" ) );
			return false;
		}
		Hero h = Dungeon.hero;
		if (h.HP >= h.HT){
			GLog.i( Messages.get( AcoesRapidas.class, "vida_cheia" ) );
			return false;
		}
		item.execute( h, Potion.AC_DRINK );
		return true;
	}
}
