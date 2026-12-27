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

package com.crimsonnocturne.game.ui;

import com.crimsonnocturne.game.Chrome;
import com.crimsonnocturne.game.CrimsonNocturne;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.scenes.PixelScene;
import com.crimsonnocturne.game.scenes.TitleScene;
import com.crimsonnocturne.game.windows.WndKeyBindings;
import com.crimsonnocturne.motor.input.GameAction;
import com.crimsonnocturne.motor.noosa.Game;
import com.crimsonnocturne.motor.noosa.NinePatch;
import com.crimsonnocturne.motor.utils.DeviceCompat;

public class ExitButton extends IconButton {

	//Crimson Nocturne (build-20): o botao de voltar ganhou fundo vermelho e ficou maior,
	//para ser facil de ver e de tocar no canto de cima a direita (antes era so a portinha escura)
	private NinePatch bg;

	public ExitButton() {
		super(Icons.EXIT.get());

		boolean toque = !DeviceCompat.isDesktop();
		width = toque ? 38 : 26;
		height = toque ? 30 : 22;
		if (toque) icon.scale.set(2f);

		bg = Chrome.get(Chrome.Type.RED_BUTTON);
		addToBack(bg);
	}

	@Override
	protected void layout() {
		super.layout();
		if (bg != null) {
			bg.x = x;
			bg.y = y;
			bg.size(width, height);
		}
	}

	@Override
	protected void onClick() {
		if (Game.scene() instanceof TitleScene) {
			Game.instance.finish();
		} else {
			CrimsonNocturne.switchNoFade( TitleScene.class );
		}
	}

	@Override
	public GameAction keyAction() {
		return GameAction.BACK;
	}

	@Override
	protected String hoverText() {
		return Messages.titleCase(Messages.get(WndKeyBindings.class, "back"));
	}
}
