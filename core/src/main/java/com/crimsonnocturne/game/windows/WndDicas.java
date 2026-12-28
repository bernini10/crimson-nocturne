/*
 * Crimson Nocturne
 * Copyright (C) 2026 Crimson Nocturne
 *
 * Este programa e software livre: voce pode redistribui-lo e/ou modifica-lo
 * sob os termos da GNU General Public License, versao 3 ou posterior.
 */

package com.crimsonnocturne.game.windows;

import com.crimsonnocturne.game.CNDicas;
import com.crimsonnocturne.game.CNSettings;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.scenes.GameScene;
import com.crimsonnocturne.game.scenes.PixelScene;
import com.crimsonnocturne.game.ui.CheckBox;
import com.crimsonnocturne.game.ui.Icons;
import com.crimsonnocturne.game.ui.RedButton;
import com.crimsonnocturne.game.ui.RenderedTextBlock;
import com.crimsonnocturne.game.ui.Window;

/** build-28: menu do jogo > Dicas. Relê qualquer dica, liga/desliga e mostra todas de novo. */
public class WndDicas extends Window {

	private static final int GAP = 2;
	private static final int BTN_HEIGHT = 16;

	public WndDicas(){
		super();
		int width = PixelScene.landscape() ? 200 : 135;

		IconTitle titulo = new IconTitle(Icons.get(Icons.INFO), Messages.get(this, "title"));
		titulo.setRect(0, 0, width, 0);
		add(titulo);

		RenderedTextBlock txt = PixelScene.renderTextBlock(Messages.get(this, "texto"), 6);
		txt.maxWidth(width);
		txt.setPos(0, titulo.bottom() + 2*GAP);
		add(txt);

		float y = txt.bottom() + 2*GAP;
		boolean duas = PixelScene.landscape();
		float bw = duas ? (width - GAP) / 2f : width;
		int i = 0;
		for (final String id : CNDicas.TOPICOS){
			RedButton b = new RedButton(WndDica.titulo(id), 6){
				@Override
				protected void onClick() {
					hide();
					GameScene.show(new WndDica(id, null, true));
				}
			};
			float x = duas && i % 2 == 1 ? bw + GAP : 0;
			b.setRect(x, y, bw, BTN_HEIGHT);
			add(b);
			if (!duas || i % 2 == 1) y += BTN_HEIGHT + GAP;
			i++;
		}
		if (duas && i % 2 == 1) y += BTN_HEIGHT + GAP;

		CheckBox chk = new CheckBox(Messages.get(this, "ligadas")){
			@Override
			protected void onClick() {
				super.onClick();
				CNSettings.dicas(checked());
			}
		};
		chk.checked(CNSettings.dicas());
		chk.setRect(0, y + GAP, width, 18);
		add(chk);

		//build-29: em retrato (135 de largura) o texto grande vazava do botao
		RedButton denovo = new RedButton(Messages.get(this, "de_novo"), duas ? 9 : 6){
			@Override
			protected void onClick() {
				CNDicas.esquecerTodas();
				CNSettings.dicas(true);
				chk.checked(true);
				text(Messages.get(WndDicas.class, "feito"));
				enable(false);
			}
		};
		denovo.setRect(0, chk.bottom() + GAP, width, 18);
		add(denovo);

		resize(width, (int)denovo.bottom());
	}
}
