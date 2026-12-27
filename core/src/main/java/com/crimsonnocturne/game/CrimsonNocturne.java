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

package com.crimsonnocturne.game;

import com.crimsonnocturne.game.scenes.GameScene;
import com.crimsonnocturne.game.scenes.PixelScene;
import com.crimsonnocturne.game.scenes.TitleScene;
import com.crimsonnocturne.game.scenes.WelcomeScene;
import com.crimsonnocturne.motor.input.KeyBindings;
import com.crimsonnocturne.motor.noosa.Game;
import com.crimsonnocturne.motor.gltextures.TextureCache;
import com.crimsonnocturne.motor.noosa.audio.Music;
import com.crimsonnocturne.motor.noosa.audio.Sample;
import com.crimsonnocturne.motor.utils.DeviceCompat;
import com.crimsonnocturne.motor.utils.PlatformSupport;

public class CrimsonNocturne extends Game {

	//rankings from v1.2.3 and older use a different score formula, so this reference is kept
	public static final int v1_2_3 = 628;

	//savegames from versions older than v3.1.1 are no longer supported, and data from them is ignored
	public static final int v3_1_1 = 850;
	public static final int v3_2_1 = 861; //last version for Android 4.4- and Java 8
	public static final int v3_2_5 = 877;
	public static final int v3_3_0 = 883;

	//starting here we are doing 2 version codes per public update, so use code-1 to get both
	public static final int v4_0_0 = 911;
	
	public CrimsonNocturne( PlatformSupport platform ) {
		super( sceneClass == null ? WelcomeScene.class : sceneClass, platform );

		//saves feitos antes da troca de pacotes (builds de teste 1 a 7)
		com.crimsonnocturne.motor.utils.Bundle.addPrefixAlias(
				"com.shatteredpixel.shatteredpixeldungeon.", "com.crimsonnocturne.game." );

		//saves com o nome antigo do pote rachado
		com.crimsonnocturne.motor.utils.Bundle.addAlias(
				com.crimsonnocturne.game.items.Honeypot.CrackedPot.class,
				"com.crimsonnocturne.game.items.Honeypot$" + "Shattered" + "Pot" );

		//pre-v3.3.0
		com.crimsonnocturne.motor.utils.Bundle.addAlias(
				com.crimsonnocturne.game.items.keys.WornKey.class,
				"com.crimsonnocturne.game.items.keys.SkeletonKey" );

	}
	
	@Override
	public void create() {
		super.create();

		//Crimson Nocturne: sheets with new art drawn at 2x (option B, see PLANO 1.3)
		TextureCache.markHD( 2, Assets.HD_SHEETS );

		updateSystemUI();
		CNAction.loadBindings();
		KeyBindings.tradutor = CNBotoes::traduzir; //Crimson Nocturne: nomes de botoes no idioma do jogo
		
		Music.INSTANCE.enable( CNSettings.music() );
		Music.INSTANCE.volume( CNSettings.musicVol()*CNSettings.musicVol()/100f );
		Sample.INSTANCE.enable( CNSettings.soundFx() );
		Sample.INSTANCE.volume( CNSettings.SFXVol()*CNSettings.SFXVol()/100f );

		Sample.INSTANCE.load( Assets.Sounds.all );
		
	}

	@Override
	public void finish() {
		if (!DeviceCompat.isiOS()) {
			super.finish();
		} else {
			//can't exit on iOS (Apple guidelines), so just go to title screen
			switchScene(TitleScene.class);
		}
	}

	public static void switchNoFade(Class<? extends PixelScene> c){
		switchNoFade(c, null);
	}

	public static void switchNoFade(Class<? extends PixelScene> c, SceneChangeCallback callback) {
		PixelScene.noFade = true;
		switchScene( c, callback );
	}
	
	public static void seamlessResetScene(SceneChangeCallback callback) {
		if (scene() instanceof PixelScene){
			((PixelScene) scene()).saveWindows();
			switchNoFade((Class<? extends PixelScene>) sceneClass, callback );
		} else {
			resetScene();
		}
	}
	
	public static void seamlessResetScene(){
		seamlessResetScene(null);
	}
	
	@Override
	protected void switchScene() {
		super.switchScene();
		if (scene instanceof PixelScene){
			((PixelScene) scene).restoreWindows();
		}
	}
	
	@Override
	public void resize( int width, int height ) {
		if (width == 0 || height == 0){
			return;
		}

		if (scene instanceof PixelScene &&
				(height != Game.height || width != Game.width)) {
			PixelScene.noFade = true;
			((PixelScene) scene).saveWindows();
		}

		super.resize( width, height );

		updateDisplaySize();

	}
	
	@Override
	public void destroy(){
		super.destroy();
		GameScene.endActorThread();
	}
	
	public void updateDisplaySize(){
		platform.updateDisplaySize();
	}

	public static void updateSystemUI() {
		platform.updateSystemUI();
	}
}