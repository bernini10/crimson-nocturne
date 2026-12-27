/*
 * Crimson Nocturne
 * Copyright (C) 2026 Crimson Nocturne
 *
 * Este programa e software livre: voce pode redistribui-lo e/ou modifica-lo
 * sob os termos da GNU General Public License, versao 3 ou posterior.
 */

package com.crimsonnocturne.game;

import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.buffs.Buff;
import com.crimsonnocturne.game.actors.buffs.ChampionEnemy;
import com.crimsonnocturne.game.actors.hero.Hero;
import com.crimsonnocturne.game.actors.mobs.Mob;
import com.crimsonnocturne.game.levels.CavesLevel;
import com.crimsonnocturne.game.levels.CityLevel;
import com.crimsonnocturne.game.levels.HallsLevel;
import com.crimsonnocturne.game.levels.Level;
import com.crimsonnocturne.game.levels.PrisonLevel;
import com.crimsonnocturne.game.levels.SewerLevel;
import com.crimsonnocturne.motor.utils.Random;

//Crimson Nocturne (item 11): "Cacada Sem Fim".
//- Os andares 1 a 25 sao os de sempre, com as regras da Cacada Mortal.
//- Depois do chefe do andar 25 nao ha Relicario: a descida continua para sempre, em circulos de
//  5 andares. Cada circulo usa a aparencia de uma regiao (catacumbas, carcere, minas, burgo,
//  catedral, e de novo), sem arte nova.
//- Os inimigos de cada circulo sao os da regiao, igualados a forca de um andar 26 e crescendo
//  20% por circulo (vida, dano, armadura, acerto e esquiva).
//- O 5o andar de cada circulo tem inimigos campeoes com mais frequencia.
//- Fica fora do Rol de Honra; o recorde de andar fica guardado a parte.
public class CNSemFim {

	public static final int ANDAR_INICIO = 26;
	public static final float CRESCIMENTO_POR_CIRCULO = 0.20f;

	//a cacada sem fim ja passou do andar 25 (no andar atual)
	public static boolean ativo(){
		return Dungeon.modoSemFim && Dungeon.branch == 0 && Dungeon.depth >= ANDAR_INICIO;
	}

	public static int circulo( int depth ){
		return (depth - ANDAR_INICIO) / 5 + 1;
	}

	//0..4 dentro do circulo
	public static int posicao( int depth ){
		return (depth - ANDAR_INICIO) % 5;
	}

	//1 = catacumbas ... 5 = catedral, e recomeca
	public static int regiao( int depth ){
		return (circulo( depth ) - 1) % 5 + 1;
	}

	//andar comum equivalente da regiao (para escolher inimigos e aparencia)
	public static int andarEquivalente( int depth ){
		return (regiao( depth ) - 1) * 5 + 1 + Math.min( posicao( depth ), 3 );
	}

	//andar a usar para escolher inimigos e detalhes visuais: o proprio andar fora da cacada sem fim
	public static int andarDeRegiao(){
		return ativo() ? andarEquivalente( Dungeon.depth ) : Dungeon.depth;
	}

	public static Level novoNivel( int depth ){
		switch (regiao( depth )){
			case 1: default: return new SewerLevel();
			case 2: return new PrisonLevel();
			case 3: return new CavesLevel();
			case 4: return new CityLevel();
			case 5: return new HallsLevel();
		}
	}

	public static float fatorDoCirculo(){
		return 1f + CRESCIMENTO_POR_CIRCULO * (circulo( Dungeon.depth ) - 1);
	}

	//multiplicador de forca de um inimigo neste andar (1 = sem mudanca)
	public static float fator( Char ch ){
		if (!ativo() || !(ch instanceof Mob) || ch.alignment != Char.Alignment.ENEMY) return 1f;
		return com.crimsonnocturne.game.actors.buffs.AscensionChallenge.modificadorBase( ch ) * fatorDoCirculo();
	}

	//ajustes de cada inimigo novo nos andares sem fim
	private static int andarDoUltimoCampeao = -1;

	public static void prepararInimigo( Mob m ){
		if (!ativo()) return;
		//inimigos de regioes antigas ainda dao experiencia ao cacador
		m.maxLvl = Hero.MAX_LEVEL - 1;
		m.EXP = Math.max( m.EXP, 8 + 2 * circulo( Dungeon.depth ) );
		//ultimo andar do circulo: mais campeoes
		if (posicao( Dungeon.depth ) == 4 && (andarDoUltimoCampeao != Dungeon.depth || Random.Int( 3 ) == 0)){
			andarDoUltimoCampeao = Dungeon.depth; //o primeiro inimigo gerado no andar sempre vem campeao
			Class<? extends ChampionEnemy> c;
			switch (Random.Int( 6 )){
				case 0: default: c = ChampionEnemy.Blazing.class; break;
				case 1: c = ChampionEnemy.Projecting.class; break;
				case 2: c = ChampionEnemy.AntiMagic.class; break;
				case 3: c = ChampionEnemy.Giant.class; break;
				case 4: c = ChampionEnemy.Blessed.class; break;
				case 5: c = ChampionEnemy.Growing.class; break;
			}
			if (m.buffs( ChampionEnemy.class ).isEmpty()) Buff.affect( m, c );
		}
	}

	//recorde de andar (global, fora do Rol de Honra)
	public static boolean registrarAndar( int depth ){
		if (!Dungeon.modoSemFim || Dungeon.branch != 0) return false;
		if (depth > CNSettings.recordeSemFim()){
			CNSettings.recordeSemFim( depth );
			return depth >= ANDAR_INICIO;
		}
		return false;
	}
}
