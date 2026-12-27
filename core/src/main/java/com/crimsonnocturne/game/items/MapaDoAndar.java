/*
 * Crimson Nocturne
 * Copyright (C) 2026 Crimson Nocturne
 *
 * Este programa e software livre: voce pode redistribui-lo e/ou modifica-lo
 * sob os termos da GNU General Public License, versao 3 ou posterior.
 */

package com.crimsonnocturne.game.items;

import com.crimsonnocturne.game.Assets;
import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.actors.hero.Hero;
import com.crimsonnocturne.game.effects.SpellSprite;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.scenes.GameScene;
import com.crimsonnocturne.game.sprites.ItemSpriteSheet;
import com.crimsonnocturne.game.utils.GLog;
import com.crimsonnocturne.motor.noosa.audio.Sample;

//Mapa do andar (build-17): cada andar comum tem um, escondido num lugar diferente.
//Ao ser pego, revela a planta do andar inteiro (salas e corredores).
//Mais fraco que o salmo dos caminhos: nao revela portas ocultas, armadilhas, itens nem criaturas.
public class MapaDoAndar extends Item {

	{
		image = ItemSpriteSheet.TORN_PAGE;
		unique = true;
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		revelar();
		GameScene.pickUp( this, pos );
		Sample.INSTANCE.play( Assets.Sounds.READ );
		SpellSprite.show( hero, SpellSprite.MAP );
		GLog.p( Messages.get( this, "revela" ) );
		hero.spendAndNext( pickupDelay() );
		return true;
	}

	public static void revelar(){
		int length = Dungeon.level.length();
		boolean[] mapped = Dungeon.level.mapped;
		boolean[] discoverable = Dungeon.level.discoverable;
		for (int i = 0; i < length; i++){
			if (discoverable[i]) mapped[i] = true;
		}
		GameScene.updateFog();
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 0;
	}
}
