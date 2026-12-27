/*
 * Crimson Nocturne
 * Copyright (C) 2026 Crimson Nocturne
 *
 * Este programa e software livre: voce pode redistribui-lo e/ou modifica-lo
 * sob os termos da GNU General Public License, versao 3 ou posterior.
 */

package com.crimsonnocturne.game.windows;

import com.crimsonnocturne.game.CNSettings;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.scenes.PixelScene;
import com.crimsonnocturne.game.ui.Icons;
import com.crimsonnocturne.game.ui.RedButton;
import com.crimsonnocturne.game.ui.RenderedTextBlock;
import com.crimsonnocturne.game.ui.Window;
import com.crimsonnocturne.motor.noosa.Game;
import com.crimsonnocturne.motor.utils.DeviceCompat;

//Guia do Cacador (build-17): tutorial curto para iniciantes, com opcao de pular.
//Aparece uma vez no comeco da primeira cacada e fica sempre no menu do jogo.
public class WndGuiaCacador extends Window {

	//paginas; as marcadas com * tem texto proprio para teclado/mouse (_desktop) e toque (_mobile)
	private static final String[] PAGINAS = {
			"intro", "mover*", "atacar*", "examinar*", "armas", "itens", "identificar", "vigor",
			"vasculhar", "mapa", "descanso", "morte", "zoom*", "fim"
	};

	private static final int GAP = 2;
	private static final int BTN_HEIGHT = 18;

	private final int pagina;

	public WndGuiaCacador(){
		this(0);
	}

	public WndGuiaCacador( int pagina ){
		super();
		this.pagina = Math.max(0, Math.min(PAGINAS.length-1, pagina));

		int width = PixelScene.landscape() ? 200 : 135;

		String chave = PAGINAS[this.pagina];
		String texto;
		if (chave.endsWith("*")){
			chave = chave.substring(0, chave.length()-1);
			texto = Messages.get(this, chave + (DeviceCompat.isDesktop() ? "_desktop" : "_mobile"));
		} else {
			texto = Messages.get(this, chave);
		}

		IconTitle titulo = new IconTitle(Icons.get(Icons.INFO),
				Messages.get(this, "title") + ": " + Messages.get(this, chave + "_title"));
		titulo.setRect(0, 0, width, 0);
		add(titulo);

		RenderedTextBlock corpo = PixelScene.renderTextBlock(texto, 6);
		corpo.maxWidth(width);
		corpo.setPos(0, titulo.bottom() + 2*GAP);
		add(corpo);

		RenderedTextBlock contador = PixelScene.renderTextBlock(
				Messages.get(this, "pagina", this.pagina+1, PAGINAS.length), 6);
		contador.hardlight(0x999999);
		contador.setPos(width - contador.width(), corpo.bottom() + 2*GAP);
		add(contador);

		float y = contador.bottom() + GAP;
		boolean ultima = this.pagina == PAGINAS.length-1;
		float bw = (width - 2*GAP) / 3f;

		RedButton btnPular = new RedButton(Messages.get(this, "pular")){
			@Override
			protected void onClick() {
				fechar();
			}
		};
		btnPular.enable(!ultima);
		btnPular.setRect(0, y, bw, BTN_HEIGHT);
		add(btnPular);

		RedButton btnVoltar = new RedButton(Messages.get(this, "voltar")){
			@Override
			protected void onClick() {
				abrir(WndGuiaCacador.this.pagina - 1);
			}
		};
		btnVoltar.enable(this.pagina > 0);
		btnVoltar.setRect(btnPular.right() + GAP, y, bw, BTN_HEIGHT);
		add(btnVoltar);

		RedButton btnSeguinte = new RedButton(Messages.get(this, ultima ? "comecar" : "seguinte")){
			@Override
			protected void onClick() {
				if (ultima) fechar();
				else abrir(WndGuiaCacador.this.pagina + 1);
			}
		};
		btnSeguinte.textColor(Window.TITLE_COLOR);
		btnSeguinte.setRect(btnVoltar.right() + GAP, y, width - btnVoltar.right() - GAP, BTN_HEIGHT);
		add(btnSeguinte);

		resize(width, (int)btnSeguinte.bottom());
	}

	private void abrir( int nova ){
		hide();
		Game.scene().addToFront(new WndGuiaCacador(nova));
	}

	private void fechar(){
		CNSettings.guiaVisto(true);
		hide();
	}

	@Override
	public void onBackPressed() {
		fechar();
	}
}
