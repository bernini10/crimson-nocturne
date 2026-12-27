/*
 * Crimson Nocturne
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.crimsonnocturne.game;

/** Switches for test builds. */
public class CNTeste {

	/**
	 * Chosen at build time by -PcnEdicao (see core/build.gradle and the generated CNEdicao).
	 * Test build: every hunter, challenge, sina (seed) and the daily hunt are open from the start, as if the game had
	 * already been won once. In the version for sale this is false and they open with progress
	 * (each hunter by its deed, challenges and sinas after the first victory).
	 */
	public static final boolean TUDO_LIBERADO = !CNEdicao.VENDA;

	//Crimson Nocturne: so a edicao decide (antes qualquer build -INDEV liberava tudo, inclusive o APK de venda)
	public static boolean liberado(){
		return TUDO_LIBERADO;
	}
}
