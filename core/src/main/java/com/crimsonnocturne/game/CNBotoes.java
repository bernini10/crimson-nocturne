/*
 * Crimson Nocturne
 * Copyright (C) 2026 Crimson Nocturne contributors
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

import com.crimsonnocturne.game.messages.Messages;

import java.util.HashMap;

//Crimson Nocturne: nomes de botoes do controle e de teclas especiais no idioma do jogo.
//O motor gera os nomes em ingles (ex.: "R2 Button"); aqui eles viram textos traduziveis (ui.cnbotoes.*).
public class CNBotoes {

	private static final HashMap<String, String> CHAVES = new HashMap<>();
	static {
		String[][] pares = {
				{"A Button", "a"}, {"B Button", "b"}, {"X Button", "x"}, {"Y Button", "y"},
				{"L1 Button", "l1"}, {"L2 Button", "l2"}, {"R1 Button", "r1"}, {"R2 Button", "r2"},
				{"Left Thumb", "l3"}, {"Right Thumb", "r3"},
				{"Start", "start"}, {"Select", "select"},
				{"Up", "cima"}, {"Down", "baixo"}, {"Left", "esquerda"}, {"Right", "direita"},
				{"Left Bumper", "lb"}, {"Left Trigger", "lt"}, {"Right Bumper", "rb"}, {"Right Trigger", "rt"},
				{"Cross Button", "cruz"}, {"Circle Button", "circulo"}, {"Square Button", "quadrado"}, {"Triangle Button", "triangulo"},
				{"None", "nenhum"}, {"Space", "espaco"}, {"Enter", "enter"}, {"Escape", "esc"},
				{"Delete", "delete"}, {"Backspc", "backspace"}, {"Tab", "tab"},
				{"Mouse 4", "mouse4"}, {"Mouse 5", "mouse5"}, {"Home", "home"}, {"End", "end"}
		};
		for (String[] p : pares) CHAVES.put(p[0], "ui.cnbotoes." + p[1]);
	}

	public static String traduzir( String nome ){
		String chave = nome == null ? null : CHAVES.get(nome);
		if (chave == null) return nome;
		String t = Messages.get(chave);
		return (t == null || t.equals(Messages.NO_TEXT_FOUND)) ? nome : t;
	}
}
