/*
 * Crimson Nocturne
 * Copyright (C) 2026 Crimson Nocturne
 *
 * Este programa e software livre: voce pode redistribui-lo e/ou modifica-lo
 * sob os termos da GNU General Public License, versao 3 ou posterior.
 */

package com.crimsonnocturne.game;

import com.crimsonnocturne.motor.utils.FileUtils;

//Ponto de retorno do modo "Cacada a Luz de Velas" (build-17).
//Ao chegar ao primeiro andar de cada regiao (1, 6, 11, 16, 21), o jogo grava a cacada
//e copia a pasta do save para "gameN_vela". Ao morrer, o jogador pode voltar a essa copia.
public class Vela {

	public static String pasta( int slot ){
		return GamesInProgress.gameFolder(slot) + "_vela";
	}

	public static boolean existe( int slot ){
		return FileUtils.dirExists(pasta(slot))
				&& FileUtils.fileLength(pasta(slot) + "/game.dat") > 1;
	}

	//copia o save atual (ja gravado) para a pasta da vela
	public static void acender( int slot ){
		String origem = GamesInProgress.gameFolder(slot);
		String destino = pasta(slot);
		apagar(slot);
		for (String f : FileUtils.filesInDir(origem)){
			FileUtils.getFileHandle(origem + "/" + f).copyTo(FileUtils.getFileHandle(destino + "/" + f));
		}
	}

	//devolve a cacada ao ponto da vela
	public static void restaurar( int slot ){
		String origem = pasta(slot);
		String destino = GamesInProgress.gameFolder(slot);
		for (String f : FileUtils.filesInDir(destino)){
			FileUtils.deleteFile(destino + "/" + f);
		}
		for (String f : FileUtils.filesInDir(origem)){
			FileUtils.getFileHandle(origem + "/" + f).copyTo(FileUtils.getFileHandle(destino + "/" + f));
		}
		GamesInProgress.setUnknown(slot);
	}

	public static void apagar( int slot ){
		if (FileUtils.dirExists(pasta(slot))){
			FileUtils.deleteDir(pasta(slot));
		}
	}
}
