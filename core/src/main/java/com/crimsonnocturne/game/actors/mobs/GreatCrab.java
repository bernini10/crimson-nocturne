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

package com.crimsonnocturne.game.actors.mobs;

import com.crimsonnocturne.game.Assets;
import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.Statistics;
import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.hero.spells.ClericSpell;
import com.crimsonnocturne.game.actors.mobs.npcs.Ghost;
import com.crimsonnocturne.game.items.food.MysteryMeat;
import com.crimsonnocturne.game.items.wands.Wand;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.sprites.CharSprite;
import com.crimsonnocturne.game.sprites.GreatCrabSprite;
import com.crimsonnocturne.game.utils.GLog;
import com.crimsonnocturne.motor.noosa.audio.Sample;
import com.crimsonnocturne.motor.utils.PathFinder;
import com.crimsonnocturne.motor.utils.Random;

public class GreatCrab extends Crab {

	{
		spriteClass = GreatCrabSprite.class;

		//build-32: nos modos faceis tem menos vida (20 em vez de 25)
		HP = HT = Dungeon.modoFacil() ? 20 : 25;
		defenseSkill = 0; //see damage()
		baseSpeed = 1f;

		EXP = 6;

		WANDERING = new Wandering();
		state = WANDERING;

		loot = new MysteryMeat().quantity(2);
		lootChance = 1f;

		properties.add(Property.MINIBOSS);
	}

	private int moving = 0;

	@Override
	protected boolean getCloser( int target ) {
		//this is used so that the crab remains slower, but still detects the player at the expected rate.
		moving++;
		if (moving < 3) {
			return super.getCloser( target );
		} else {
			moving = 0;
			return true;
		}

	}

	//build-32: antes a garra aparava TODO golpe e toda varinha do heroi enquanto o via, e quem nao
	// conhecia o truque (atacar sem ser visto) nao conseguia vence-lo. Agora apara metade dos golpes
	// na Cacada Mortal e um em cada quatro nos modos faceis (Luz de Velas e Breve).
	public static final float APARA_MORTAL = 0.5f;
	public static final float APARA_FACIL = 0.25f;

	private boolean podeAparar( Char atacante ){
		return enemySeen
				&& state != SLEEPING
				&& paralysed == 0
				&& atacante == this.enemy
				&& atacante != null
				&& atacante.invisible == 0;
	}

	@Override
	public float chanceDeBloqueio( Char atacante ){
		return podeAparar( atacante ) ? (Dungeon.modoFacil() ? APARA_FACIL : APARA_MORTAL) : 0f;
	}

	@Override
	public int defenseSkillSemSorteio( Char enemy ){
		return super.defenseSkill( enemy );
	}

	@Override
	public void damage( int dmg, Object src ){
		//crab blocks all wand damage from the hero if it sees them.
		//Direct damage is negated, but add-on effects and environmental effects go through as normal.
		if (enemySeen
				&& state != SLEEPING
				&& paralysed == 0
				&& (src instanceof Wand || src instanceof ClericSpell)
				&& enemy == Dungeon.hero
				&& enemy.invisible == 0
				&& Random.Float() < chanceDeBloqueio( enemy )){
			GLog.n( Messages.get(this, "noticed") );
			sprite.showStatus( CharSprite.NEUTRAL, Messages.get(this, "def_verb") );
			Sample.INSTANCE.play( Assets.Sounds.HIT_PARRY, 1, Random.Float(0.96f, 1.05f));
			Statistics.questScores[0] -= 50;
		} else {
			super.damage( dmg, src );
		}
	}

	@Override
	public int defenseSkill( Char enemy ) {
		//crab blocks all melee attacks from its current target
		if (podeAparar( enemy ) && Random.Float() < chanceDeBloqueio( enemy )){
			if (sprite != null && sprite.visible) {
				Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1, Random.Float(0.96f, 1.05f));
				GLog.n( Messages.get(this, "noticed") );
			}
			if (enemy == Dungeon.hero){
				Statistics.questScores[0] -= 50;
			}
			return INFINITE_EVASION;
		}
		return super.defenseSkill( enemy );
	}

	@Override
	public void die( Object cause ) {
		super.die( cause );

		Ghost.Quest.process();
	}

	protected class Wandering extends Mob.Wandering{
		@Override
		protected int randomDestination() {
			//of two potential wander positions, picks the one closest to the hero
			int pos1 = super.randomDestination();
			int pos2 = super.randomDestination();
			PathFinder.buildDistanceMap(Dungeon.hero.pos, Dungeon.level.passable);
			if (PathFinder.distance[pos2] < PathFinder.distance[pos1]){
				return pos2;
			} else {
				return pos1;
			}
		}
	}
}
