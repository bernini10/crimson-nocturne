/*
 * Crimson Nocturne
 * Copyright (C) 2026 Crimson Nocturne
 *
 * Este programa e software livre: voce pode redistribui-lo e/ou modifica-lo
 * sob os termos da GNU General Public License, versao 3 ou posterior.
 */

package com.crimsonnocturne.game;

import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.mobs.Mob;
import com.crimsonnocturne.motor.noosa.audio.Music;
import com.crimsonnocturne.motor.utils.Callback;

//Musica ligada ao andar e a cena (build-17, refeita na build-20).
//- Cada faixa de andar toca INTEIRA, sem repetir em laco: so quando ela termina entra a proxima
//  (depois de uma pausa curta e com entrada suave).
//- Ao descer de andar a faixa que esta tocando continua; a faixa do andar novo entra quando ela acabar.
//  Se a faixa que acabou ja e a do andar, entra a outra faixa da regiao, para variar.
//- Quando um inimigo a vista esta cacando o heroi, entra a faixa de tensao; depois de alguns segundos
//  sem perigo, a faixa calma VOLTA DO PONTO EM QUE PAROU.
//- Chefes, missoes e a subida com o Relicario continuam com as musicas proprias (sem troca automatica).
public class MusicaDeCena {

	private static final float FADE = 0.8f;
	private static final float ENTRADA = 1.5f; //fade-in ao voltar ou trocar de faixa
	private static final float PAUSA_ENTRE_FAIXAS = 1.5f;
	private static final float CALMA_PARA_VOLTAR = 6f; //segundos sem perigo

	private static String faixaCalma = null; //faixa calma tocando (ou guardada durante a tensao); null = sem troca automatica
	private static String faixaA = null, faixaB = null; //par da regiao
	private static String faixaPedida = null; //faixa do andar atual
	private static float posCalma = 0f; //onde a faixa calma parou quando entrou a tensao
	private static boolean emTensao = false;
	private static boolean trocando = false;
	private static float semPerigo = 0f;
	private static float silencio = 0f;
	private static float relogio = 0f;
	private static int geracao = 0; //muda a cada andar/musica nova; um fade antigo nao mexe na musica nova

	//lembra o que tocava no andar anterior (o GameScene desliga a troca automatica antes de cada andar)
	private static String calmaAnterior = null;
	private static boolean tensaoAnterior = false;
	private static float posAnterior = 0f;

	//escolhe a faixa A ou B da regiao conforme o andar
	public static String faixaDoAndar( String faixaA, String faixaB ){
		int indice = (Dungeon.depth - 1) % 5; //0..3 nos andares comuns da regiao
		return indice % 2 == 0 ? faixaA : faixaB;
	}

	public static void tocarAndar( String a, String b ){
		faixaA = a;
		faixaB = b;
		tocarAndar( faixaDoAndar( a, b ) );
	}

	//faixa calma do andar com troca automatica para tensao
	public static void tocarAndar( String faixa ){
		geracao++;
		faixaPedida = faixa;
		emTensao = false;
		trocando = false;
		semPerigo = 0f;
		silencio = 0f;

		Music m = Music.INSTANCE;
		if (calmaAnterior != null && !tensaoAnterior
				&& calmaAnterior.equals( m.faixaAtual() ) && m.isPlaying()){
			//a faixa do andar anterior continua ate o fim
			faixaCalma = calmaAnterior;
		} else if (calmaAnterior != null && tensaoAnterior
				&& Assets.Music.CN_TENSAO.equals( m.faixaAtual() )){
			//desceu no meio da tensao: a faixa calma volta de onde parou
			faixaCalma = calmaAnterior;
			m.play( faixaCalma, false );
			m.posicionar( posAnterior );
			m.fadeIn( ENTRADA );
		} else {
			faixaCalma = faixa;
			m.play( faixa, false );
		}
		calmaAnterior = null;
	}

	//musica sem troca automatica (missao, chefe, subida)
	public static void tocarFixa( String faixa ){
		desligar();
		calmaAnterior = null;
		Music.INSTANCE.play( faixa, true );
	}

	public static void desligar(){
		calmaAnterior = faixaCalma;
		tensaoAnterior = emTensao;
		posAnterior = posCalma;
		geracao++;
		faixaCalma = null;
		emTensao = false;
		trocando = false;
		semPerigo = 0f;
	}

	public static void atualizar( float elapsed ){
		if (faixaCalma == null || trocando || Dungeon.level == null || Dungeon.hero == null) return;

		relogio += elapsed;
		if (relogio < 0.25f) return;
		float passo = relogio;
		relogio = 0f;

		Music m = Music.INSTANCE;

		boolean perigo = perigo();

		if (perigo){
			semPerigo = 0f;
			silencio = 0f;
			if (!emTensao) trocarPara( Assets.Music.CN_TENSAO, true );
			return;
		} else if (emTensao){
			semPerigo += passo;
			if (semPerigo >= CALMA_PARA_VOLTAR) trocarPara( faixaCalma, false );
			return;
		}

		//faixa calma terminou: pausa curta e entra a proxima
		if (m.isEnabled() && !m.paused() && !m.isPlaying()){
			silencio += passo;
			if (silencio >= PAUSA_ENTRE_FAIXAS){
				silencio = 0f;
				faixaCalma = proximaFaixa( faixaCalma );
				m.play( faixaCalma, false );
				m.fadeIn( ENTRADA );
			}
		} else {
			silencio = 0f;
		}
	}

	private static String proximaFaixa( String terminou ){
		if (faixaPedida != null && !faixaPedida.equals( terminou )) return faixaPedida;
		if (faixaA != null && faixaB != null){
			return terminou != null && terminou.equals( faixaA ) ? faixaB : faixaA;
		}
		return faixaPedida != null ? faixaPedida : terminou;
	}

	private static boolean perigo(){
		if (!Dungeon.hero.isAlive()) return false;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m.alignment == Char.Alignment.ENEMY
					&& m.isAlive()
					&& m.state == m.HUNTING
					&& m.pos >= 0 && m.pos < Dungeon.level.length()
					&& Dungeon.level.heroFOV[m.pos]){
				return true;
			}
		}
		return false;
	}

	private static void trocarPara( final String faixa, final boolean tensao ){
		trocando = true;
		final int minhaGeracao = geracao;
		Music.INSTANCE.fadeOut( FADE, new Callback() {
			@Override
			public void call() {
				//se o andar (ou a musica) mudou durante o fade, a musica nova ja foi escolhida:
				//so devolve o volume normal a ela
				if (minhaGeracao != geracao){
					Music.INSTANCE.volume( CNSettings.musicVol()*CNSettings.musicVol()/100f );
					return;
				}
				trocando = false;
				semPerigo = 0f;
				silencio = 0f;
				if (tensao){
					//guarda onde a faixa calma estava (se ela ja tinha terminado, a volta comeca a proxima)
					if (Music.INSTANCE.isPlaying()){
						posCalma = Music.INSTANCE.posicao();
					} else {
						faixaCalma = proximaFaixa( faixaCalma );
						posCalma = 0f;
					}
					emTensao = true;
					Music.INSTANCE.play( faixa, true );
				} else {
					emTensao = false;
					Music.INSTANCE.play( faixa, false );
					Music.INSTANCE.posicionar( posCalma );
					Music.INSTANCE.fadeIn( ENTRADA );
					posCalma = 0f;
				}
			}
		});
	}
}
