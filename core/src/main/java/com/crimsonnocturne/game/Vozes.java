/*
 * Crimson Nocturne
 * Copyright (C) 2026
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>
 */

package com.crimsonnocturne.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.hero.Hero;
import com.crimsonnocturne.game.actors.mobs.Brute;
import com.crimsonnocturne.game.actors.mobs.DwarfKing;
import com.crimsonnocturne.game.actors.mobs.Ghoul;
import com.crimsonnocturne.game.actors.mobs.Gnoll;
import com.crimsonnocturne.game.actors.mobs.GnollTrickster;
import com.crimsonnocturne.game.actors.mobs.Goo;
import com.crimsonnocturne.game.actors.mobs.Guard;
import com.crimsonnocturne.game.actors.mobs.Mob;
import com.crimsonnocturne.game.actors.mobs.Monk;
import com.crimsonnocturne.game.actors.mobs.Necromancer;
import com.crimsonnocturne.game.actors.mobs.Shaman;
import com.crimsonnocturne.game.actors.mobs.Tengu;
import com.crimsonnocturne.game.actors.mobs.Thief;
import com.crimsonnocturne.game.actors.mobs.Warlock;
import com.crimsonnocturne.game.actors.mobs.YogDzewa;
import com.crimsonnocturne.motor.noosa.Game;
import com.crimsonnocturne.motor.noosa.audio.Sample;
import com.crimsonnocturne.motor.utils.Callback;
import com.crimsonnocturne.motor.utils.Random;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;

//Crimson Nocturne: vozes dos caçadores, dos senhores e grunhidos dos inimigos.
// So gritos e gemidos, sem palavras (servem em qualquer lingua). As conversas continuam so em texto.
// Os arquivos ficam no pacote de sons separado (vozes_cn/, fora da GPL); sem ele o jogo fica mudo aqui.
public class Vozes {

	public static final String ATAQUE   = "ataque";
	public static final String FERIDO   = "ferido";
	public static final String MORTE    = "morte";
	public static final String NIVEL    = "nivel";
	public static final String ESPECIAL = "especial";
	public static final String RISO     = "riso";
	public static final String LOUCURA  = "loucura";

	private static class Voz {
		final String conjunto;
		final float tom;
		final boolean senhor;
		Voz(String conjunto, float tom, boolean senhor){
			this.conjunto = conjunto; this.tom = tom; this.senhor = senhor;
		}
	}

	//senhores primeiro: a busca para na primeira classe que combina
	private static final LinkedHashMap<Class<? extends Mob>, Voz> MOBS = new LinkedHashMap<>();
	static {
		MOBS.put(Goo.class,          new Voz("guerreiro", 0.60f, true));  //Coágulo
		MOBS.put(Tengu.class,        new Voz("ladino",    0.95f, true));  //Carrasco Mascarado
		MOBS.put(DwarfKing.class,    new Voz("vilao",     0.85f, true));  //Rei Lich
		MOBS.put(YogDzewa.class,     new Voz("vilao",     0.70f, true));  //Coração da Noite
		//inimigos comuns: so grunhidos
		MOBS.put(GnollTrickster.class, new Voz("guerreiro", 0.80f, false));
		MOBS.put(Gnoll.class,        new Voz("guerreiro", 0.75f, false));
		MOBS.put(Shaman.class,       new Voz("guerreiro", 0.85f, false));
		MOBS.put(Brute.class,        new Voz("guerreiro", 0.65f, false));
		MOBS.put(Thief.class,        new Voz("ladino",    1.05f, false));
		MOBS.put(Guard.class,        new Voz("cavaleiro", 0.85f, false));
		MOBS.put(Monk.class,         new Voz("mago",      0.90f, false));
		MOBS.put(Warlock.class,      new Voz("mago",      1.05f, false));
		MOBS.put(Necromancer.class,  new Voz("mago",      0.80f, false));
		MOBS.put(Ghoul.class,        new Voz("vilao",     0.75f, false));
	}

	private static Voz vozDoCacador(Hero h){
		if (h == null || h.heroClass == null) return null;
		switch (h.heroClass){
			case WARRIOR:  return new Voz("cavaleiro", 1f, false); //Vigilante
			case MAGE:     return new Voz("mago",      1f, false); //Ocultista
			case ROGUE:    return new Voz("ruby_a",    1f, false); //Lâmina Noturna
			case HUNTRESS: return new Voz("ruby_b",    1f, false); //Caçadora
			case DUELIST:  return new Voz("olivia_a",  1f, false); //Condessa
			case CLERIC:   return new Voz("olivia_b",  1f, false); //Templária
			default:       return null;
		}
	}

	private static Voz vozDoMob(Char ch){
		if (!(ch instanceof Mob)) return null;
		for (Class<? extends Mob> c : MOBS.keySet()){
			if (c.isInstance(ch)) return MOBS.get(c);
		}
		return null;
	}

	// ---- lista de arquivos do pacote ----

	private static HashMap<String, Integer> tomadas = null;
	private static final HashSet<String> carregados = new HashSet<>();
	private static final HashMap<Object, Long> ultimaFala = new HashMap<>();
	private static final HashSet<Integer> senhoresAnunciados = new HashSet<>();

	private static synchronized void lerLista(){
		if (tomadas != null) return;
		tomadas = new HashMap<>();
		try {
			FileHandle f = Gdx.files.internal("vozes_cn/lista.txt");
			if (!f.exists()) return;
			for (String linha : f.readString("UTF-8").split("\n")){
				linha = linha.trim();
				if (!linha.endsWith(".mp3")) continue;
				String base = linha.substring(0, linha.length() - 4);
				int u = base.lastIndexOf('_');
				if (u <= 0) continue;
				String chave = base.substring(0, u);
				Integer n = tomadas.get(chave);
				tomadas.put(chave, n == null ? 1 : n + 1);
			}
		} catch (Exception e){
			Game.reportException(e);
		}
	}

	public static boolean temPacote(){
		lerLista();
		return !tomadas.isEmpty();
	}

	//quantas tomadas existem para um conjunto e evento (usado nas provas)
	public static int tomadas(String conjunto, String evento){
		lerLista();
		Integer n = tomadas.get(conjunto + "_" + evento);
		return n == null ? 0 : n;
	}

	//ultima voz pedida (para as provas)
	public static volatile String ultimaTocada = null;

	private static synchronized boolean tocar(Voz v, String evento, float volume, Object falante, float intervalo){
		if (v == null || !CNSettings.vozes()) return false;
		lerLista();
		Integer n = tomadas.get(v.conjunto + "_" + evento);
		if (n == null || n <= 0) return false;

		long agora = System.currentTimeMillis();
		Long antes = ultimaFala.get(falante);
		if (antes != null && agora - antes < intervalo * 1000f) return false;
		ultimaFala.put(falante, agora);

		final String asset = "vozes_cn/" + v.conjunto + "_" + evento + "_" + Random.IntRange(1, n) + ".mp3";
		final float tom = v.tom * Random.Float(0.97f, 1.03f);
		final float vol = volume;
		ultimaTocada = asset;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (!carregados.contains(asset)){
					Sample.INSTANCE.load(asset);
					carregados.add(asset);
				}
				Sample.INSTANCE.play(asset, vol, tom);
			}
		});
		return true;
	}

	// ---- caçador ----

	//golpe que acertou: mais chance quando derruba o inimigo
	public static void cacadorGolpe(Hero h, Char alvo){
		boolean derrubou = alvo != null && !alvo.isAlive();
		if (Random.Float() < (derrubou ? 0.35f : 0.12f)){
			tocar(vozDoCacador(h), ATAQUE, 0.85f, "cacador_golpe", 2.5f);
		}
	}

	public static void cacadorFerido(Hero h, int dano){
		if (h == null || !h.isAlive() || dano <= 0) return;
		if (dano >= Math.max(2, h.HT / 5) || h.HP <= h.HT / 4){
			tocar(vozDoCacador(h), FERIDO, 0.85f, "cacador_ferido", 2f);
		}
	}

	public static void cacadorMorte(Hero h){
		tocar(vozDoCacador(h), MORTE, 1f, new Object(), 0f);
	}

	public static void cacadorNivel(Hero h){
		tocar(vozDoCacador(h), NIVEL, 0.8f, "cacador_nivel", 1f);
	}

	public static void cacadorEspecial(Hero h){
		tocar(vozDoCacador(h), ESPECIAL, 0.95f, "cacador_especial", 1f);
	}

	// ---- senhores e inimigos ----

	//o senhor fala (yell): na primeira vez e a entrada, depois e o golpe especial / troca de fase
	public static void grito(Mob m){
		Voz v = vozDoMob(m);
		if (v == null || !v.senhor) return;
		boolean primeira;
		synchronized (senhoresAnunciados){
			primeira = senhoresAnunciados.add(m.id());
		}
		String ev = primeira ? (m instanceof YogDzewa ? LOUCURA : RISO) : ESPECIAL;
		if (tomadas(v.conjunto, ev) == 0) ev = ESPECIAL;
		tocar(v, ev, 1f, m.getClass(), 3f);
	}

	public static void morteDoMob(Mob m){
		Voz v = vozDoMob(m);
		if (v == null) return;
		if (v.senhor){
			tocar(v, MORTE, 1f, new Object(), 0f);
		} else if (Random.Float() < 0.4f){
			tocar(v, MORTE, 0.55f, m.getClass(), 0.8f);
		}
	}

	//nova caçada ou caçada carregada
	public static synchronized void reiniciar(){
		ultimaFala.clear();
		synchronized (senhoresAnunciados){
			senhoresAnunciados.clear();
		}
	}
}
