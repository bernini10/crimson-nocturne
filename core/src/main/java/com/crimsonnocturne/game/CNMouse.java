package com.crimsonnocturne.game;

import com.crimsonnocturne.game.actors.Actor;
import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.hero.Hero;
import com.crimsonnocturne.motor.utils.DeviceCompat;

/**
 * Crimson Nocturne (build-27): no PC o mouse NAO anda com o heroi.
 * O movimento fica so nos controles (teclado, controle, direcional na tela, que vao por
 * CellSelector.moveFromActions e nao passam por aqui). O clique serve para atacar quem o heroi
 * alcanca agora, interagir com quem esta ao lado, agir na propria casa (procurar, pegar o que esta
 * no chao) e para mirar itens (arremessar, varinhas, salmos: esses usam outro Listener e nao sao
 * filtrados). No tablet/celular (toque) nada muda.
 */
public class CNMouse {

	/** true = o clique na casa pode seguir para o heroi; false = seria so andar, entao e ignorado */
	public static boolean cliquePermitido( int cell ) {
		if (!DeviceCompat.isDesktop()) return true;          // toque: como sempre foi
		Hero hero = Dungeon.hero;
		if (hero == null || Dungeon.level == null) return true;
		if (cell == hero.pos) return true;                   // procurar / pegar / esperar
		if (cell < 0 || cell >= Dungeon.level.length()) return false;

		Char ch = Actor.findChar( cell );
		if (ch != null && ch != hero && hero.fieldOfView != null && hero.fieldOfView[cell]) {
			if (hero.canAttack( ch )) return true;           // ataque (inclui alcance de arma longa)
			if (Dungeon.level.adjacent( hero.pos, cell )) return true;  // conversar/interagir ao lado
		}
		return false;
	}
}
