/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.crimsonnocturne.game.scenes;

import com.crimsonnocturne.game.Chrome;
import com.crimsonnocturne.game.CrimsonNocturne;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.ui.ExitButton;
import com.crimsonnocturne.game.ui.Icons;
import com.crimsonnocturne.game.ui.RenderedTextBlock;
import com.crimsonnocturne.game.ui.StyledButton;
import com.crimsonnocturne.game.ui.TitleBackground;
import com.crimsonnocturne.game.ui.Window;
import com.crimsonnocturne.game.windows.IconTitle;
import com.crimsonnocturne.motor.noosa.Camera;
import com.crimsonnocturne.motor.noosa.NinePatch;
import com.crimsonnocturne.motor.noosa.ui.Component;
import com.crimsonnocturne.motor.utils.RectF;

//Crimson Nocturne: tela curta de agradecimento, aberta pelo botao "Obrigado por cacar" do titulo.
//Jogo pago: nenhum pedido de doacao/apoio e nenhum link externo.
public class ObrigadoScene extends PixelScene {

	private static final int BTN_HEIGHT = 22;
	private static final int GAP = 2;

	@Override
	public void create() {
		super.create();

		uiCamera.visible = false;

		int w = Camera.main.width;
		int h = Camera.main.height;
		RectF insets = getCommonInsets();

		int elementWidth = PixelScene.landscape() ? 202 : 120;

		TitleBackground BG = new TitleBackground(w, h);
		add(BG);

		w -= insets.right + insets.left;
		h -= insets.top + insets.bottom;

		ExitButton btnExit = new ExitButton();
		btnExit.setPos(insets.left + w - btnExit.width(), insets.top);
		add(btnExit);

		IconTitle title = new IconTitle(Icons.GRATIDAO.get(), Messages.get(this, "title"));
		title.setSize(200, 0);
		title.setPos(
				insets.left + (w - title.reqWidth()) / 2f,
				insets.top + (20 - title.height()) / 2f
		);
		align(title);
		add(title);

		Mensagem msg = new Mensagem();
		msg.setSize(elementWidth, 0);
		add(msg);

		StyledButton voltar = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(this, "close")){
			@Override
			protected void onClick() {
				super.onClick();
				CrimsonNocturne.switchNoFade(TitleScene.class);
			}
		};
		voltar.icon(Icons.get(Icons.ENTER));
		voltar.textColor(Window.TITLE_COLOR);
		voltar.setSize(elementWidth, BTN_HEIGHT);
		add(voltar);

		float elementHeight = msg.height() + BTN_HEIGHT + GAP;

		float top = insets.top + 16 + (h - 16 - elementHeight)/2f;
		float left = insets.left + (w-elementWidth)/2f;

		msg.setPos(left, top);
		align(msg);

		voltar.setPos(left, msg.bottom()+GAP);
		align(voltar);
	}

	@Override
	protected void onBackPressed() {
		CrimsonNocturne.switchNoFade( TitleScene.class );
	}

	private static class Mensagem extends Component {

		NinePatch bg;
		RenderedTextBlock text;

		@Override
		protected void createChildren() {
			bg = Chrome.get(Chrome.Type.GREY_BUTTON_TR);
			add(bg);

			text = PixelScene.renderTextBlock(Messages.get(ObrigadoScene.class, "text"), 6);
			add(text);
		}

		@Override
		protected void layout() {
			bg.x = x;
			bg.y = y;

			text.maxWidth((int)width - bg.marginHor());
			text.setPos(x + bg.marginLeft(), y + bg.marginTop() + 1);

			height = (text.bottom() + 3) - y;
			height += bg.marginBottom();

			bg.size(width, height);
		}
	}
}
