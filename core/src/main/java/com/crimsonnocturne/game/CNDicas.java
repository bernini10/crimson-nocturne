/*
 * Crimson Nocturne
 * Copyright (C) 2026 Crimson Nocturne
 *
 * Este programa e software livre: voce pode redistribui-lo e/ou modifica-lo
 * sob os termos da GNU General Public License, versao 3 ou posterior.
 */

package com.crimsonnocturne.game;

import com.crimsonnocturne.game.actors.buffs.Hunger;
import com.crimsonnocturne.game.actors.hero.Hero;
import com.crimsonnocturne.game.actors.mobs.Mob;
import com.crimsonnocturne.game.actors.mobs.npcs.Shopkeeper;
import com.crimsonnocturne.game.items.Dewdrop;
import com.crimsonnocturne.game.items.Gold;
import com.crimsonnocturne.game.items.Item;
import com.crimsonnocturne.game.items.MapaDoAndar;
import com.crimsonnocturne.game.items.armor.Armor;
import com.crimsonnocturne.game.items.artifacts.Artifact;
import com.crimsonnocturne.game.items.bags.Bag;
import com.crimsonnocturne.game.items.bombs.Bomb;
import com.crimsonnocturne.game.items.food.Food;
import com.crimsonnocturne.game.items.keys.Key;
import com.crimsonnocturne.game.items.potions.Potion;
import com.crimsonnocturne.game.items.rings.Ring;
import com.crimsonnocturne.game.items.scrolls.Scroll;
import com.crimsonnocturne.game.items.scrolls.ScrollOfUpgrade;
import com.crimsonnocturne.game.items.stones.Runestone;
import com.crimsonnocturne.game.items.wands.Wand;
import com.crimsonnocturne.game.items.weapon.melee.MeleeWeapon;
import com.crimsonnocturne.game.items.weapon.missiles.MissileWeapon;
import com.crimsonnocturne.game.plants.Plant;
import com.crimsonnocturne.game.scenes.GameScene;
import com.crimsonnocturne.game.windows.WndDica;
import com.crimsonnocturne.motor.noosa.Game;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;

/** build-28: tutorial guiado. Cada dica aparece uma vez, na primeira vez que a situacao acontece
 *  (andar, ver um monstro, perder vida, subir de nivel, achar a escada, pegar cada tipo de item...).
 *  Liga/desliga em Ajustes > Interface ou no menu do jogo > Dicas. */
public class CNDicas {

	//topicos que podem ser relidos no menu (ordem da lista)
	public static final String[] TOPICOS = {
			"inicio", "mover", "monstro", "vida", "evoluir", "forte", "nivel", "fome", "escada", "mercador", "identificar", "vasculhar"
	};

	private static class Pedido {
		final String id; final Item item;
		Pedido( String id, Item item ){ this.id = id; this.item = item; }
	}

	private static final LinkedList<Pedido> fila = new LinkedList<>();
	private static HashSet<String> vistas = null;
	private static float atraso = 0;

	private static HashSet<String> vistas(){
		if (vistas == null){
			vistas = new HashSet<>();
			String s = CNSettings.dicasVistas();
			if (!s.isEmpty()) vistas.addAll(Arrays.asList(s.split(",")));
		}
		return vistas;
	}

	public static boolean vista( String id ){ return vistas().contains(id); }

	private static void marcar( String id ){
		if (vistas().add(id)){
			StringBuilder sb = new StringBuilder();
			for (String v : vistas){ if (sb.length() > 0) sb.append(','); sb.append(v); }
			CNSettings.dicasVistas(sb.toString());
		}
	}

	/** "mostrar as dicas de novo" */
	public static void esquecerTodas(){
		vistas = new HashSet<>();
		CNSettings.dicasVistas("");
		fila.clear();
	}

	private static boolean naFila( String id ){
		for (Pedido p : fila) if (p.id.equals(id)) return true;
		return false;
	}

	public static void pedir( String id ){ pedir(id, null); }

	private static void pedir( String id, Item item ){
		if (!CNSettings.dicas() || vista(id) || naFila(id)) return;
		fila.add(new Pedido(id, item));
	}

	/** GameScene.create: chegou a um andar (novo jogo, descida ou jogo carregado) */
	public static void entrouNoAndar(){
		Hero h = Dungeon.hero;
		if (h == null || !h.isAlive()) return;
		pedir("inicio");
		pedir("mover");
		if (Dungeon.depth >= 2){
			pedir("andar2");
			pedir("evoluir");
		}
		//build-29: andar 3, onde a caçada aperta: como ficar mais forte
		if (Dungeon.depth >= 3) pedir("forte");
		if (Dungeon.modoVelas && Dungeon.velaAndar > 0) pedir("vela");
		atraso = 0.8f;
	}

	/** GameScene.pickUp */
	public static void itemPego( Item item ){
		if (item == null || !CNSettings.dicas()) return;
		if (item instanceof ScrollOfUpgrade) pedir("evoluir");
		String cat = categoria(item);
		if (cat == null) return;
		String id = (item instanceof Gold || item instanceof Dewdrop || item instanceof Key || item instanceof MapaDoAndar)
				? "item_" + cat : "item_" + item.getClass().getSimpleName();
		pedir(id, item);
	}

	public static String categoria( Item item ){
		if (item instanceof MeleeWeapon)   return "arma";
		if (item instanceof MissileWeapon) return "arremesso";
		if (item instanceof Armor)         return "armadura";
		if (item instanceof Potion)        return "tintura";
		if (item instanceof Scroll)        return "salmo";
		if (item instanceof Food)          return "comida";
		if (item instanceof Wand)          return "varinha";
		if (item instanceof Ring)          return "anel";
		if (item instanceof Artifact)      return "artefato";
		if (item instanceof Plant.Seed)    return "semente";
		if (item instanceof Runestone)     return "pedra";
		if (item instanceof Bomb)          return "bomba";
		if (item instanceof Key)           return "chave";
		if (item instanceof Gold)          return "ouro";
		if (item instanceof Dewdrop)       return "orvalho";
		if (item instanceof MapaDoAndar)   return "mapa";
		if (item instanceof Bag)           return "bolsa";
		return null;
	}

	/** GameScene.update: gatilhos e uma dica por vez, so com o cacador parado e sem janela aberta */
	public static void atualizar(){
		if (!CNSettings.dicas()){
			fila.clear();
			return;
		}
		Hero h = Dungeon.hero;
		if (h == null || !h.isAlive() || Dungeon.level == null || h.sprite == null) return;

		if (h.visibleEnemies() > 0) pedir("monstro");
		if (h.HP < h.HT * 0.6f) pedir("vida");
		if (h.HP < h.HT * 0.3f && vista("vida")) pedir("vida_baixa");
		Hunger fome = h.buff(Hunger.class);
		if (fome != null && fome.hunger() >= Hunger.HUNGRY) pedir("fome");
		if (h.lvl >= 2) pedir("nivel");
		int saida = Dungeon.level.exit();
		if (saida > 0 && saida < Dungeon.level.length() && Dungeon.level.heroFOV[saida]) pedir("escada");
		//build-29: o mascate a vista: como comprar e vender
		if (!vista("mercador") && !naFila("mercador")){
			for (Mob m : Dungeon.level.mobs){
				if (m instanceof Shopkeeper && m.pos >= 0 && m.pos < Dungeon.level.length() && Dungeon.level.heroFOV[m.pos]){
					pedir("mercador");
					break;
				}
			}
		}

		if (fila.isEmpty() || !h.ready || GameScene.interfaceBlockingHero()) return;
		if (atraso > 0){
			atraso -= Game.elapsed;
			return;
		}
		Pedido p = fila.poll();
		marcar(p.id);
		GameScene.show(new WndDica(p.id, p.item, false));
		atraso = 0.4f;
	}
}
