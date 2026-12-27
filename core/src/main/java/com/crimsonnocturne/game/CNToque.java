package com.crimsonnocturne.game;

import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.blobs.Blob;
import com.crimsonnocturne.game.actors.blobs.Blizzard;
import com.crimsonnocturne.game.actors.blobs.ConfusionGas;
import com.crimsonnocturne.game.actors.blobs.CorrosiveGas;
import com.crimsonnocturne.game.actors.blobs.Electricity;
import com.crimsonnocturne.game.actors.blobs.Fire;
import com.crimsonnocturne.game.actors.blobs.Inferno;
import com.crimsonnocturne.game.actors.blobs.ParalyticGas;
import com.crimsonnocturne.game.actors.blobs.ToxicGas;
import com.crimsonnocturne.game.actors.hero.Hero;
import com.crimsonnocturne.game.actors.hero.HeroAction;
import com.crimsonnocturne.game.actors.mobs.Mob;
import com.crimsonnocturne.game.actors.mobs.npcs.NPC;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.scenes.GameScene;
import com.crimsonnocturne.game.ui.Icons;
import com.crimsonnocturne.game.windows.WndOptions;
import com.crimsonnocturne.motor.input.ControllerHandler;
import com.crimsonnocturne.motor.utils.BArray;
import com.crimsonnocturne.motor.utils.DeviceCompat;
import com.crimsonnocturne.motor.utils.GameMath;
import com.crimsonnocturne.motor.utils.PathFinder;

/** Crimson Nocturne: ajustes do jogo por toque (celular e tablet). */
public class CNToque {

	//passo ao andar por toque (build-20): o mesmo passo calmo do PC (CharSprite.DEFAULT_MOVE_INTERVAL = 0,15s).
	//Antes era 0,09s: rapido demais no tablet, o heroi "pulava" de casa em casa.
	public static final float PASSO_TOQUE = 0.15f;

	//arrastar o mapa so depois de o dedo andar este tanto (em polegadas): um toque com o dedo
	//tremendo um pouco nao move mais a camera (build-20)
	public static final float ARRASTE_MINIMO_POLEGADAS = 0.3f;

	//jogando com o dedo: nao e PC e o controle nao esta em uso
	public static boolean porToque() {
		return !DeviceCompat.isDesktop() && !ControllerHandler.controllerActive;
	}

	//build-26: passo pelo direcional na tela, do mais lento (1) ao da build-25 (5, = PASSO_TOQUE)
	public static final float[] PASSO_DIRECIONAL = { 0.30f, 0.24f, 0.20f, 0.17f, 0.15f };

	//o proximo passo do heroi veio do direcional na tela (marcado pelo CellSelector)
	public static volatile boolean passoDoDirecional = false;

	public static float passoDirecional(){
		return PASSO_DIRECIONAL[(int)GameMath.gate(1, CNSettings.passoDirecional(), 5) - 1];
	}

	public static float intervaloPasso(Char ch, float padrao) {
		if (!(ch instanceof Hero)) return padrao;
		boolean doDirecional = passoDoDirecional;
		passoDoDirecional = false;
		float t = padrao;
		if (doDirecional && ((Hero) ch).curAction instanceof HeroAction.Move) {
			//passo dado pelo direcional na tela: ritmo escolhido em Ajustes > Interface
			t = passoDirecional();
		} else if (porToque() && ((Hero) ch).curAction instanceof HeroAction.Move) {
			t = PASSO_TOQUE;
		}
		//medida do ritmo (logcat/console): quando cada passo do heroi comeca e quanto dura
		com.badlogic.gdx.Gdx.app.log("CrimsonPasso", (doDirecional ? "direcional " : "outro ") + t);
		return t;
	}

	//ultimo destino ja confirmado: tocar de novo no mesmo lugar nao pergunta outra vez
	private static int confirmado = -1;

	/** Chamado no toque do mapa. Devolve true se abriu a pergunta (o toque fica esperando a resposta). */
	public static boolean perguntarSePerigo(final int cell, final Runnable seguir) {
		if (!porToque() || cell == confirmado) return false;
		if (!perigoNoCaminho(cell)) return false;
		GameScene.show(new WndOptions(Icons.get(Icons.WARNING),
				Messages.get("ui.cntoque.titulo"),
				Messages.get("ui.cntoque.texto"),
				Messages.get("ui.cntoque.sim"),
				Messages.get("ui.cntoque.nao")) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					confirmado = cell;
					seguir.run();
				}
			}
		});
		return true;
	}

	static boolean perigoNoCaminho(int cell) {
		Hero hero = Dungeon.hero;
		if (hero == null || Dungeon.level == null || cell < 0 || cell >= Dungeon.level.length() || cell == hero.pos) return false;
		boolean[] fov = Dungeon.level.heroFOV;

		//tocar num inimigo e atacar, nao andar
		Char alvo = com.crimsonnocturne.game.actors.Actor.findChar(cell);
		if (alvo != null && alvo != hero) return false;

		//celulas perigosas: ao lado de inimigos visiveis
		boolean[] perigo = new boolean[Dungeon.level.length()];
		boolean algum = false;
		for (Mob m : Dungeon.level.mobs) {
			if (m.alignment != Char.Alignment.ENEMY || m instanceof NPC || !fov[m.pos]) continue;
			//ja em luta: um inimigo encostado no heroi; nao fica perguntando a cada passo
			if (Dungeon.level.adjacent(m.pos, hero.pos)) return false;
			perigo[m.pos] = true;
			for (int n : PathFinder.NEIGHBOURS8) {
				int c = m.pos + n;
				if (c >= 0 && c < perigo.length) perigo[c] = true;
			}
			algum = true;
		}
		//e celulas com fogo, gas ou eletricidade que o heroi esta vendo
		Class<?>[] nocivos = {Fire.class, Inferno.class, Blizzard.class, ToxicGas.class, CorrosiveGas.class,
				ParalyticGas.class, ConfusionGas.class, Electricity.class};
		for (Blob b : Dungeon.level.blobs.values()) {
			boolean ruim = false;
			for (Class<?> k : nocivos) if (k.isInstance(b)) ruim = true;
			if (!ruim || b.volume <= 0 || b.cur == null) continue;
			for (int c = 0; c < perigo.length; c++) {
				if (b.cur[c] > 0 && fov[c]) { perigo[c] = true; algum = true; }
			}
		}
		if (!algum) return false;

		boolean[] conhecido = BArray.or(Dungeon.level.visited, Dungeon.level.mapped, null);
		boolean[] pass = BArray.and(Dungeon.level.passable, conhecido, null);
		PathFinder.Path p = Dungeon.findPath(hero, cell, pass, conhecido, true);
		if (p == null) return perigo[cell];
		for (int c : p) {
			if (perigo[c]) return true;
		}
		return false;
	}

	private CNToque() { }
}
