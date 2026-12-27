/*
 * Crimson Nocturne
 * Motivo da morte e uma dica curta para a tela de morte.
 */

package com.crimsonnocturne.game;

import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.blobs.Blob;
import com.crimsonnocturne.game.actors.buffs.Buff;
import com.crimsonnocturne.game.actors.buffs.Hunger;
import com.crimsonnocturne.game.actors.mobs.Mob;
import com.crimsonnocturne.game.levels.features.Chasm;
import com.crimsonnocturne.game.levels.traps.Trap;
import com.crimsonnocturne.game.messages.Messages;

public class MotivoDaMorte {

	//guardado em Dungeon.fail, tambem no modo a luz de velas (que nao vai ao Rol de Honra)
	public static Object causa;

	public static Class<?> classe(){
		if (causa == null) return null;
		return causa instanceof Class ? (Class<?>) causa : causa.getClass();
	}

	public static String texto(){
		Class<?> c = classe();
		if (c == null) return Messages.get(Rankings.Record.class, "something");
		String r = Messages.get(c, "rankings_desc", Messages.get(c, "name"));
		if (r.contains(Messages.NO_TEXT_FOUND)) return Messages.get(Rankings.Record.class, "something");
		return r;
	}

	public static String dica(){
		Class<?> c = classe();
		String chave;
		if (c == null){
			chave = "dica_geral";
		} else if (Hunger.class.isAssignableFrom(c)){
			chave = "dica_fome";
		} else if (Trap.class.isAssignableFrom(c)){
			chave = "dica_armadilha";
		} else if (Chasm.class.isAssignableFrom(c)){
			chave = "dica_queda";
		} else if (Buff.class.isAssignableFrom(c) || Blob.class.isAssignableFrom(c)){
			chave = "dica_efeito";
		} else if (Mob.class.isAssignableFrom(c)){
			boolean chefe = causa instanceof Char
					&& (Char.hasProp((Char) causa, Char.Property.BOSS) || Char.hasProp((Char) causa, Char.Property.MINIBOSS));
			chave = chefe ? "dica_chefe" : "dica_criatura";
		} else {
			chave = "dica_geral";
		}
		return Messages.get(MotivoDaMorte.class, chave);
	}
}
