/*
 * Crimson Nocturne
 * Ponte entre as Insignias e as conquistas da loja (Steam).
 * Sem App ID da Steam ainda: por padrao nao ha ponte e nada acontece.
 * Quando houver, o lancador do PC registra uma Ponte que chama o Steamworks.
 */

package com.crimsonnocturne.game;

import java.util.Locale;

public class Conquistas {

	public interface Ponte {
		void desbloquear( String idConquista );
	}

	public static Ponte ponte = null;

	//id da conquista na Steam, igual ao nome da insignia: ex. CN_MONSTERS_SLAIN_1
	public static String id( Badges.Badge badge ){
		return "CN_" + badge.name().toUpperCase(Locale.ENGLISH);
	}

	public static void aoGanhar( Badges.Badge badge ){
		if (ponte == null || badge == null) return;
		try {
			ponte.desbloquear( id(badge) );
		} catch (Exception e){
			CrimsonNocturne.reportException(e);
		}
	}

	//ao abrir o jogo, reenvia as insignias ja ganhas (ex.: ganhas antes da ponte existir)
	public static void sincronizar(){
		if (ponte == null) return;
		for (Badges.Badge b : Badges.allUnlocked()){
			aoGanhar(b);
		}
	}
}
