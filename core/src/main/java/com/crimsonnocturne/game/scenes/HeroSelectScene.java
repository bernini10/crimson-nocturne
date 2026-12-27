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

import com.crimsonnocturne.game.Badges;
import com.crimsonnocturne.game.CNTeste;
import com.crimsonnocturne.game.Challenges;
import com.crimsonnocturne.game.Chrome;
import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.GamesInProgress;
import com.crimsonnocturne.game.Rankings;
import com.crimsonnocturne.game.CNSettings;
import com.crimsonnocturne.game.CrimsonNocturne;
import com.crimsonnocturne.game.actors.hero.HeroClass;
import com.crimsonnocturne.game.journal.Journal;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.ui.ActionIndicator;
import com.crimsonnocturne.game.ui.CheckBox;
import com.crimsonnocturne.game.ui.ExitButton;
import com.crimsonnocturne.game.ui.IconButton;
import com.crimsonnocturne.game.ui.Icons;
import com.crimsonnocturne.game.ui.OptionSlider;
import com.crimsonnocturne.game.ui.RedButton;
import com.crimsonnocturne.game.ui.RenderedTextBlock;
import com.crimsonnocturne.game.ui.StyledButton;
import com.crimsonnocturne.game.ui.Window;
import com.crimsonnocturne.game.utils.DungeonSeed;
import com.crimsonnocturne.game.windows.WndChallenges;
import com.crimsonnocturne.game.windows.WndHeroInfo;
import com.crimsonnocturne.game.windows.WndKeyBindings;
import com.crimsonnocturne.game.windows.WndMessage;
import com.crimsonnocturne.game.windows.WndOptions;
import com.crimsonnocturne.game.windows.WndTextInput;
import com.crimsonnocturne.game.windows.WndTitledMessage;
import com.crimsonnocturne.game.windows.WndVictoryCongrats;
import com.crimsonnocturne.motor.gltextures.TextureCache;
import com.crimsonnocturne.game.CNAction;
import com.crimsonnocturne.motor.input.KeyBindings;
import com.crimsonnocturne.motor.input.ControllerHandler;
import com.crimsonnocturne.motor.input.GameAction;
import com.crimsonnocturne.motor.input.KeyEvent;
import com.crimsonnocturne.motor.input.PointerEvent;
import com.crimsonnocturne.motor.utils.Signal;
import com.badlogic.gdx.Input;
import com.crimsonnocturne.motor.noosa.Camera;
import com.crimsonnocturne.motor.noosa.ColorBlock;
import com.crimsonnocturne.motor.noosa.Game;
import com.crimsonnocturne.motor.noosa.Image;
import com.crimsonnocturne.motor.noosa.NinePatch;
import com.crimsonnocturne.motor.noosa.PointerArea;
import com.crimsonnocturne.motor.noosa.SkinnedBlock;
import com.crimsonnocturne.motor.noosa.tweeners.Tweener;
import com.crimsonnocturne.motor.noosa.ui.Component;
import com.crimsonnocturne.motor.utils.DeviceCompat;
import com.crimsonnocturne.motor.utils.GameMath;
import com.crimsonnocturne.motor.utils.PlatformSupport;
import com.crimsonnocturne.motor.utils.PointF;
import com.crimsonnocturne.motor.utils.Random;
import com.crimsonnocturne.motor.utils.RectF;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class HeroSelectScene extends PixelScene {

	private Image background;
	private Image fadeLeft, fadeRight;
	private IconButton btnFade; //only on landscape

	//fading UI elements
	private RenderedTextBlock title;
	//build-25: carrossel de cacadores (substitui a fileira de botoes pequenos)
	private Carrossel carrossel;
	//cacador bloqueado em foco no carrossel (null quando o foco e um cacador liberado)
	private HeroClass focoBloqueado = null;
	private Signal.Listener<KeyEvent> teclasCarrossel;
	private RenderedTextBlock heroName; //only on landscape
	private RenderedTextBlock heroDesc; //only on landscape
	private StyledButton startBtn;
	private IconButton infoButton;
	private IconButton btnOptions;
	private GameOptions optionsPane;
	private IconButton btnExit;

	private RectF insets;

	private static boolean heroWasRandomized = true;
	private static boolean chalWasRandomized = false;

	@Override
	public void create() {
		super.create();

		Dungeon.hero = null;

		Badges.loadGlobal();
		Journal.loadGlobal();

		insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK).scale(1f/defaultZoom);

		float w = (Camera.main.width - insets.left - insets.right);
		float h = (Camera.main.height - insets.top - insets.bottom);

		background = new Image(TextureCache.createSolid(0xFF2d2f31), 0, 0, 800, 450){
			@Override
			public void update() {
				if (focoBloqueado != null) {
					//cacador bloqueado no centro: arte escurecida
					rm = 0.35f; gm = bm = 0.3f;
				} else if (GamesInProgress.selectedClass != null) {
					if (rm > 1f) {
						rm -= Game.elapsed;
						gm = bm = rm;
					} else {
						rm = gm = bm = 1;
					}
				}
			}
		};
		background.scale.set(Camera.main.height/background.height);

		background.x = (Camera.main.width - background.width())/2f;
		background.y = (Camera.main.height - background.height())/2f;
		PixelScene.align(background);
		add(background);

		fadeLeft = new Image(TextureCache.createGradient(0xFF000000, 0xFF000000, 0x00000000));
		fadeLeft.x = background.x-2;
		fadeLeft.scale.set(3, background.height());
		add(fadeLeft);

		fadeRight = new Image(fadeLeft);
		fadeRight.x = background.x + background.width() + 2;
		fadeRight.y = background.y + background.height();
		fadeRight.angle = 180;
		add(fadeRight);

		title = PixelScene.renderTextBlock(Messages.get(this, "title"), 12);
		title.hardlight(Window.TITLE_COLOR);
		PixelScene.align(title);
		add(title);

		startBtn = new StyledButton(Chrome.Type.GREY_BUTTON_TR, ""){
			@Override
			protected void onClick() {
				super.onClick();

				if (focoBloqueado != null){
					CrimsonNocturne.scene().addToFront( new WndMessage(focoBloqueado.unlockMsg()));
					return;
				}
				if (GamesInProgress.selectedClass == null) return;

				//build-17: escolha do modo da cacada (mortal ou a luz de velas, com ponto de retorno)
				//item 11: quarta opcao, Cacada Sem Fim (fora da demo, que termina no andar 5)
				int rec = CNSettings.recordeSemFim();
				String recorde = rec >= com.crimsonnocturne.game.CNSemFim.ANDAR_INICIO
						? Messages.get(HeroSelectScene.class, "modo_recorde", rec) : "";
				String[] opcoes = com.crimsonnocturne.game.CNEdicao.DEMO
						? new String[]{ Messages.get(HeroSelectScene.class, "modo_mortal"),
								Messages.get(HeroSelectScene.class, "modo_velas"),
								Messages.get(HeroSelectScene.class, "modo_breve") }
						: new String[]{ Messages.get(HeroSelectScene.class, "modo_mortal"),
								Messages.get(HeroSelectScene.class, "modo_velas"),
								Messages.get(HeroSelectScene.class, "modo_breve"),
								Messages.get(HeroSelectScene.class, "modo_sem_fim") };
				CrimsonNocturne.scene().addToFront(new WndOptions(
						Icons.get(Icons.ENTER),
						Messages.get(HeroSelectScene.class, "modo_title"),
						Messages.get(HeroSelectScene.class, com.crimsonnocturne.game.CNEdicao.DEMO ? "modo_msg_demo" : "modo_msg") + recorde,
						opcoes){
					@Override
					protected void onSelect(int index) {
						Dungeon.modoVelasEscolhido = index == 1;
						Dungeon.modoBreveEscolhido = index == 2;
						Dungeon.modoSemFimEscolhido = index == 3;
						Dungeon.hero = null;
						Dungeon.daily = Dungeon.dailyReplay = false;
						Dungeon.initSeed();
						ActionIndicator.clearAction();
						InterlevelScene.mode = InterlevelScene.Mode.DESCEND;

						Game.switchScene( InterlevelScene.class );
					}
				});
			}
		};
		startBtn.icon(Icons.get(Icons.ENTER));
		startBtn.setSize(80, 21);
		startBtn.textColor(Window.TITLE_COLOR);
		add(startBtn);
		startBtn.visible = startBtn.active = false;

		infoButton = new IconButton(Icons.get(Icons.INFO)){
			@Override
			protected void onClick() {
				super.onClick();
				HeroClass cls = GamesInProgress.selectedClass;
				if (cls != null) {
					Window info = new WndHeroInfo(GamesInProgress.selectedClass);
					if (landscape()) {
						info.offset((int)(w / 6), 0);
					}
					CrimsonNocturne.scene().addToFront(info);
				}
			}

			@Override
			protected String hoverText() {
				return Messages.titleCase(Messages.get(WndKeyBindings.class, "hero_info"));
			}
		};
		infoButton.visible = infoButton.active = false;
		infoButton.setSize(20, 21);
		add(infoButton);

		//build-25: ao abrir, o primeiro cacador (ou o ultimo escolhido) ja vem selecionado
		ArrayList<HeroClass> lista = new ArrayList<>(java.util.Arrays.asList(HeroClass.values()));
		if (GamesInProgress.selectedClass == null
				|| !lista.contains(GamesInProgress.selectedClass)
				|| !GamesInProgress.selectedClass.isUnlocked()){
			GamesInProgress.selectedClass = null;
			for (HeroClass cl : lista){
				if (cl.isUnlocked()){
					GamesInProgress.selectedClass = cl;
					break;
				}
			}
		}
		carrossel = new Carrossel(lista);
		add(carrossel);

		optionsPane = new GameOptions();
		optionsPane.visible = optionsPane.active = false;
		optionsPane.layout();
		add(optionsPane);

		btnOptions = new IconButton(Icons.get(Icons.PREFS)){
			@Override
			protected void onClick() {
				super.onClick();
				optionsPane.visible = !optionsPane.visible;
				optionsPane.active = !optionsPane.active;
			}

			@Override
			protected void onPointerDown() {
				super.onPointerDown();
			}

			@Override
			protected void onPointerUp() {
				updateOptionsColor();
			}

			@Override
			protected String hoverText() {
				return Messages.get(HeroSelectScene.class, "options");
			}
		};
		updateOptionsColor();
		btnOptions.visible = false;

		if(!CNSettings.intro()){
			add(btnOptions);
		}

		if (!Badges.isUnlocked(Badges.Badge.VICTORY) && !CNTeste.liberado()){
			Dungeon.challenges = 0;
			CNSettings.challenges(0);
			CNSettings.customSeed("");
		}

		if (landscape()){
			float leftArea = Math.max(100, w/3f);
			float uiHeight = Math.min(h-20, 300);
			float uiSpacing = (uiHeight-120)/2f;

			if (uiHeight >= 160) uiSpacing -= 5;
			if (uiHeight >= 180) uiSpacing -= 6;

			background.x += insets.left + leftArea/6f;

			float fadeLeftScale = 47 * (leftArea - background.x)/leftArea;
			fadeLeft.scale = new PointF(3 + Math.max(0, fadeLeftScale), background.height());

			title.setPos(insets.left + (leftArea - title.width())/2f, (h-uiHeight)/2f);
			align(title);

			//area que antes era ocupada por duas fileiras de botoes pequenos
			float alturaFileiras = 2*24 + 1 + (uiHeight >= 180 ? 12 : 0);
			float alturaLivre = alturaFileiras + Math.max(0, uiSpacing - 8);
			carrossel.escala = escalaCarrossel(leftArea, alturaLivre);
			float extra = Math.max(0, carrossel.alturaPedida() - alturaFileiras);
			carrossel.setRect(insets.left, title.bottom() + Math.max(4, uiSpacing - extra), leftArea, carrossel.alturaPedida());

			heroName = renderTextBlock(9);
			heroName.setPos(insets.left, carrossel.bottom()+5);
			add(heroName);

			if (uiHeight >= 160){
				heroDesc = renderTextBlock(6);
			} else {
				heroDesc = renderTextBlock(5);
			}
			heroDesc.align(RenderedTextBlock.CENTER_ALIGN);
			heroDesc.setPos(insets.left, heroName.bottom()+5);
			add(heroDesc);

			startBtn.text(Messages.titleCase(Messages.get(this, "start")));
			startBtn.setSize(startBtn.reqWidth()+8, 21);
			startBtn.setPos(insets.left + (leftArea - startBtn.width())/2f, title.top() + uiHeight - startBtn.height());
			align(startBtn);

			btnFade = new IconButton(Icons.CHEVRON.get()){
				@Override
				protected void onClick() {
					enable(false);
					parent.add(new Tweener(parent, 0.5f) {
						@Override
						protected void updateValues(float progress) {
							uiAlpha = 1 - progress;
							updateFade();
						}
					});
				}
			};
			btnFade.icon().originToCenter();
			btnFade.icon().angle = 270f;
			btnFade.visible = btnFade.active = false;
			btnFade.setRect(startBtn.left()-20, startBtn.top(), 20, 21);
			align(btnFade);
			add(btnFade);

			btnOptions.setRect(startBtn.right(), startBtn.top(), 20, 21);
			optionsPane.setPos(btnOptions.right(), btnOptions.top() - optionsPane.height() - 2);
			align(optionsPane);
		} else {
			background.visible = false;

			//build-25: carrossel grande no rodape, dentro da area segura em qualquer tela
			carrossel.escala = escalaCarrossel(w, h*0.24f);
			float alturaC = carrossel.alturaPedida();
			carrossel.setRect(insets.left, insets.top + h - alturaC - 4, w, alturaC);

			//add a darkening bar along bottom
			if (insets.bottom > 0){
				SkinnedBlock bar = new SkinnedBlock(Camera.main.width, insets.bottom, TextureCache.createSolid(0xAA000000));
				bar.y = h + insets.top;
				add(bar);

				PointerArea blocker = new PointerArea(0, Camera.main.width - insets.bottom, Camera.main.width, insets.bottom);
				add(blocker);
			}

			title.setPos(insets.left + (w - title.width()) / 2f, carrossel.top() - title.height() - 4);

			btnOptions.setRect(insets.left + 16, carrossel.top() - 21 - 4, 20, 21);
			optionsPane.setPos(insets.left + 2, 0);
		}

		btnExit = new ExitButton();
		int ofs = PixelScene.landscape() ? 0 : 4;
		btnExit.setPos( Camera.main.width - btnExit.width() - ofs, ofs );
		add( btnExit );
		btnExit.visible = btnExit.active = !CNSettings.intro();

		PointerArea fadeResetter = new PointerArea(0, 0, Camera.main.width, Camera.main.height){
			@Override
			public boolean onSignal(PointerEvent event) {
				if (event != null && event.type == PointerEvent.Type.UP){
					if (uiAlpha == 0 && landscape()){
						parent.add(new Tweener(parent, 0.5f) {
							@Override
							protected void updateValues(float progress) {
								uiAlpha = progress;
								updateFade();
							}

							@Override
							protected void onComplete() {
								resetFade();
							}
						});
					} else {
						resetFade();
					}
				}
				return false;
			}
		};
		add(fadeResetter);
		resetFade();

		if (GamesInProgress.selectedClass != null){
			setSelectedHero(GamesInProgress.selectedClass);
			carrossel.focar(GamesInProgress.selectedClass);
		}

		//teclado (setas, A/D) e controle (direcional) giram o carrossel
		KeyEvent.addKeyListener(teclasCarrossel = new Signal.Listener<KeyEvent>() {
			@Override
			public boolean onSignal(KeyEvent event) {
				if (!event.pressed) return false;
				for (Object v : members){
					if (v instanceof Window) return false;
				}
				int dir = 0;
				GameAction a = KeyBindings.getActionForKey(event);
				if (a == CNAction.W || event.code == Input.Keys.DPAD_LEFT
						|| event.code == Input.Keys.DPAD_LEFT + ControllerHandler.DPAD_KEY_OFFSET){
					dir = -1;
				} else if (a == CNAction.E || event.code == Input.Keys.DPAD_RIGHT
						|| event.code == Input.Keys.DPAD_RIGHT + ControllerHandler.DPAD_KEY_OFFSET){
					dir = 1;
				}
				if (dir == 0) return false;
				resetFade();
				carrossel.mover(dir);
				return true;
			}
		});

		if (Badges.isUnlocked(Badges.Badge.VICTORY) && !CNSettings.victoryNagged()) {
			CNSettings.victoryNagged(true);
			add(new WndVictoryCongrats());
		}

		fadeIn();

	}

	private void updateOptionsColor(){
		if (!CNSettings.customSeed().isEmpty()){
			btnOptions.icon().hardlight(1f, 1.5f, 0.67f);
		} else if (CNSettings.challenges() != 0){
			btnOptions.icon().hardlight(2f, 1.33f, 0.5f);
		} else {
			btnOptions.icon().resetColor();
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		if (teclasCarrossel != null) KeyEvent.removeKeyListener(teclasCarrossel);
	}

	//build-25: chamado pelo carrossel quando um cacador vai para o centro
	private void focarCacador(HeroClass cl){
		if (cl.isUnlocked()){
			focoBloqueado = null;
			startBtn.textColor(Window.TITLE_COLOR);
			setSelectedHero(cl);
			return;
		}
		//bloqueado: mostra quem e e como liberar, sem permitir comecar a cacada
		focoBloqueado = cl;
		try {
			background.texture(cl.splashArt());
		} catch (Exception e){
			Game.reportException(e);
			background.texture(TextureCache.createSolid(0xFF2d2f31));
			background.frame(0, 0, 800, 450);
		}
		background.visible = true;
		background.hardlight(0.35f, 0.3f, 0.3f);
		startBtn.textColor(0x888888);
		infoButton.visible = infoButton.active = false;
		float leftPortion = Math.max(100, (Camera.main.width - insets.left - insets.right)/3f);
		if (landscape()){
			heroName.text(Messages.titleCase(cl.title()));
			heroName.hardlight(0x888888);
			heroName.setPos(insets.left + (leftPortion - heroName.width())/2f, heroName.top());
			align(heroName);
			heroDesc.text(Messages.get(HeroClass.class, cl.name()+"_unlock"));
			heroDesc.maxWidth(80);
			heroDesc.setPos(insets.left +(leftPortion - heroDesc.width())/2f, heroName.bottom() + 5);
			align(heroDesc);
			while(startBtn.top() < heroDesc.bottom() && heroDesc.maxWidth() < leftPortion){
				heroDesc.maxWidth(heroDesc.maxWidth()+10);
				heroDesc.setPos(Math.max(insets.left, (leftPortion - heroDesc.width())/2f), heroName.bottom() + 5);
				align(heroDesc);
			}
		} else {
			startBtn.text(Messages.titleCase(cl.title()));
			startBtn.setSize(startBtn.reqWidth() + 8, 21);
			startBtn.setPos((Camera.main.width - startBtn.width())/2f, carrossel.top() - startBtn.height() - 3);
			PixelScene.align(startBtn);
			btnOptions.setPos(startBtn.left()-btnOptions.width(), startBtn.top());
		}
	}

	private void setSelectedHero(HeroClass cl){
		focoBloqueado = null;
		startBtn.textColor(Window.TITLE_COLOR);
		GamesInProgress.selectedClass = cl;
		GamesInProgress.randomizedClass = false;

		try {
			//loading these big jpgs fails sometimes, so we have a catch for it
			background.texture(cl.splashArt());
		} catch (Exception e){
			Game.reportException(e);
			background.texture(TextureCache.createSolid(0xFF2d2f31));
			background.frame(0, 0, 800, 450);
		}
		background.visible = true;
		background.hardlight(1.5f,1.5f,1.5f);

		float leftPortion = Math.max(100, (Camera.main.width - insets.left - insets.right)/3f);

		if (landscape()) {

			heroName.text(Messages.titleCase(cl.title()));
			heroName.hardlight(Window.TITLE_COLOR);
			heroName.setPos(insets.left + (leftPortion - heroName.width() - 20)/2f, heroName.top());
			align(heroName);

			heroDesc.text(cl.shortDesc());
			heroDesc.maxWidth(80);
			heroDesc.setPos(insets.left +(leftPortion - heroDesc.width())/2f, heroName.bottom() + 5);
			align(heroDesc);

			while(startBtn.top() < heroDesc.bottom()){
				heroDesc.maxWidth(heroDesc.maxWidth()+10);
				heroDesc.setPos(Math.max(insets.left, (leftPortion - heroDesc.width())/2f), heroName.bottom() + 5);
				align(heroDesc);
			}

			btnFade.visible = btnFade.active = true;

			startBtn.visible = startBtn.active = true;

			infoButton.visible = infoButton.active = true;
			infoButton.setPos(heroName.right(), heroName.top() + (heroName.height() - infoButton.height())/2f);
			align(infoButton);

			btnOptions.visible = btnOptions.active = !CNSettings.intro();

		} else {
			title.visible = false;

			startBtn.visible = startBtn.active = true;
			startBtn.text(Messages.titleCase(cl.title()));
			startBtn.setSize(startBtn.reqWidth() + 8, 21);

			startBtn.setPos((Camera.main.width - startBtn.width())/2f, carrossel.top() - startBtn.height() - 3);
			PixelScene.align(startBtn);

			infoButton.visible = infoButton.active = true;
			infoButton.setPos(startBtn.right(), startBtn.top());

			btnOptions.visible = btnOptions.active = !CNSettings.intro();
			btnOptions.setPos(startBtn.left()-btnOptions.width(), startBtn.top());

			optionsPane.setPos((Camera.main.width - optionsPane.width())/2f, startBtn.top() - optionsPane.height() - 2);
			align(optionsPane);
		}

		updateOptionsColor();
	}

	private float uiAlpha;

	@Override
	public void update() {
		super.update();
		if (CNSettings.intro() && Rankings.INSTANCE.totalNumber > 0){
			CNSettings.intro(false);
		}
		btnExit.visible = btnExit.active = !CNSettings.intro();
		//do not fade when a window is open
		for (Object v : members){
			if (v instanceof Window) resetFade();
		}
		//build-26: a interface nao some mais sozinha em retrato
	}

	private void updateFade(){
		float alpha = GameMath.gate(0f, uiAlpha, 1f);
		title.alpha(alpha);
		carrossel.uiAlpha = alpha;
		//o carrossel continua aceitando arrasto mesmo apagado (retrato): o gesto ja gira e acende a tela
		carrossel.active = true;
		if (heroName != null){
			heroName.alpha(alpha);
			heroDesc.alpha(alpha);
			btnFade.enable(alpha != 0);
			btnFade.icon().alpha(alpha);
		}
		startBtn.enable(alpha != 0);
		startBtn.alpha(alpha);
		btnExit.enable(btnExit.visible && alpha != 0);
		btnExit.icon().alpha(alpha);
		optionsPane.active = optionsPane.visible && alpha != 0;
		optionsPane.alpha(alpha);
		btnOptions.enable(alpha != 0);
		btnOptions.icon().alpha(alpha);
		infoButton.enable(alpha != 0);
		infoButton.icon().alpha(alpha);

		if (landscape()){

			int w = (int)(Camera.main.width - insets.left - insets.right);

			background.x = insets.left + (w - background.width())/2f;

			float leftPortion = Math.max(100, w/3f);

			background.x += (leftPortion/2f)*alpha;

			float fadeLeftScale = 47 * (leftPortion - (background.x - insets.left))/leftPortion;
			fadeLeft.scale.x = 3 + Math.max(fadeLeftScale, 0)*alpha;
			fadeLeft.x = background.x-4;
			fadeRight.x = background.x + background.width() + 4;
		}

		fadeLeft.x = background.x-5;
		fadeRight.x = background.x + background.width() + 5;

		fadeLeft.visible = background.x > 0 || (alpha > 0 && landscape());
		fadeRight.visible = background.x + background.width() < Camera.main.width;
	}

	private void resetFade(){
		//starts fading after 4 seconds, fades over 4 seconds.
		uiAlpha = 2f;
		updateFade();
	}

	@Override
	protected void onBackPressed() {
		if (btnExit.active){
			CrimsonNocturne.switchScene(TitleScene.class);
		} else {
			super.onBackPressed();
		}
	}

	//build-25: carrossel de cacadores. O escolhido fica grande no centro; os vizinhos
	//aparecem dos lados como sombras. Gira por toque (arrastar ou tocar no vizinho),
	//pelas setas, pelo teclado (setas, A/D) e pelo controle (direcional e alavanca).
	//maior escala do carrossel que cabe numa largura e numa altura, deixando os
	//vizinhos ao menos 60% visiveis (no minimo o dobro do icone antigo, no maximo 5x)
	private static int escalaCarrossel(float largura, float altura){
		int porLargura = (int)Math.floor((largura - 58) / 22.36f);
		int porAltura = (int)Math.floor((altura - 8) / 15f);
		return (int)GameMath.gate(2, Math.min(porLargura, porAltura), 5);
	}

	private class Carrossel extends Component {

		//escala inteira do retrato do centro (12x15 pixels na arte)
		int escala = 3;
		float uiAlpha = 1f;

		private final ArrayList<HeroClass> classes;
		private final ArrayList<NinePatch> molduras = new ArrayList<>();
		private final ArrayList<Image> retratos = new ArrayList<>();
		private IconButton setaEsq, setaDir;
		private PointerArea toque;

		//posicao atual (animada) e alvo; o alvo nao da a volta, o indice sim
		private float pos = 0;
		private int alvo = 0;
		private float arrasto = 0;
		private boolean foiArrasto = false;
		private boolean estavaApagado = false;
		private float xInicio;
		private float esperaAlavanca = 0;

		static final int SETA = 14;
		static final int FOLGA = 4;

		Carrossel(ArrayList<HeroClass> classes){
			super();
			this.classes = classes;
			for (HeroClass cl : classes){
				NinePatch m = Chrome.get(Chrome.Type.GREY_BUTTON_TR);
				add(m);
				molduras.add(m);
				Image r = new Image(cl.spritesheet(), 0, 90, 12, 15);
				add(r);
				retratos.add(r);
			}

			toque = new PointerArea(0, 0, 0, 0){
				@Override
				protected void onPointerDown(PointerEvent event) {
					xInicio = Camera.main.screenToCamera((int)event.current.x, (int)event.current.y).x;
					arrasto = 0;
					foiArrasto = false;
					estavaApagado = uiAlpha < 0.05f;
				}

				@Override
				protected void onDrag(PointerEvent event) {
					float x = Camera.main.screenToCamera((int)event.current.x, (int)event.current.y).x;
					arrasto = x - xInicio;
					if (Math.abs(arrasto) > 6) foiArrasto = true;
				}

				@Override
				protected void onPointerUp(PointerEvent event) {
					if (foiArrasto){
						int passos = Math.round(-arrasto / passo());
						if (passos == 0) passos = arrasto < 0 ? 1 : -1;
						//a animacao parte de onde o dedo deixou
						pos = pos - arrasto / passo();
						arrasto = 0;
						mover(passos);
					}
					arrasto = 0;
				}

				@Override
				protected void onClick(PointerEvent event) {
					//com a tela apagada, um toque simples so acende a interface
					if (foiArrasto || estavaApagado) return;
					float x = Camera.main.screenToCamera((int)event.current.x, (int)event.current.y).x;
					float cx = Carrossel.this.x + width/2f;
					float dx = x - cx;
					float meia = larguraMoldura(escala)/2f;
					if (Math.abs(dx) <= meia){
						tocarCentro();
					} else {
						int passos = dx > 0 ? 1 : -1;
						if (Math.abs(dx) > meia + FOLGA + larguraMoldura(escalaVizinho()) + FOLGA/2f) passos *= 2;
						mover(passos);
					}
				}
			};
			add(toque);

			setaEsq = new IconButton(Icons.CHEVRON.get()){
				@Override
				protected void onClick() {
					super.onClick();
					mover(-1);
				}
			};
			setaEsq.icon().originToCenter();
			setaEsq.icon().angle = 90f;
			add(setaEsq);

			setaDir = new IconButton(Icons.CHEVRON.get()){
				@Override
				protected void onClick() {
					super.onClick();
					mover(1);
				}
			};
			setaDir.icon().originToCenter();
			setaDir.icon().angle = 270f;
			add(setaDir);
		}

		float alturaPedida(){
			return 15*escala + 8;
		}

		float escalaVizinho(){
			return escala * 0.72f;
		}

		float larguraMoldura(float esc){
			return 12*esc + 10;
		}

		float passo(){
			return larguraMoldura(escala)/2f + FOLGA + larguraMoldura(escalaVizinho())/2f;
		}

		int indice(){
			int n = classes.size();
			return ((alvo % n) + n) % n;
		}

		void focar(HeroClass cl){
			int i = classes.indexOf(cl);
			if (i < 0) return;
			alvo = i;
			pos = i;
			arrumar();
		}

		void mover(int passos){
			if (passos == 0 || classes.size() < 2) return;
			//o arrasto ja deslocou a vista: a animacao continua dali
			alvo += passos;
			if (Math.abs(alvo - pos) > classes.size()){
				pos = alvo - Math.signum(passos) * Math.min(Math.abs(passos), 2);
			}
			resetFade();
			focarCacador(classes.get(indice()));
		}

		void tocarCentro(){
			HeroClass cl = classes.get(indice());
			if (!cl.isUnlocked()){
				CrimsonNocturne.scene().addToFront( new WndMessage(cl.unlockMsg()));
			} else {
				Window w = new WndHeroInfo(cl);
				if (landscape()){
					w.offset(Camera.main.width/6, 0);
				}
				CrimsonNocturne.scene().addToFront(w);
			}
		}

		@Override
		protected void layout() {
			toque.x = x + SETA;
			toque.y = y;
			toque.width = Math.max(0, width - 2*SETA);
			toque.height = height;
			setaEsq.setRect(x, y + (height - 21)/2f, SETA, 21);
			setaDir.setRect(x + width - SETA, y + (height - 21)/2f, SETA, 21);
			arrumar();
		}

		@Override
		public void update() {
			super.update();

			//alavanca esquerda do controle
			float ax = ControllerHandler.leftStickPosition.x;
			if (Math.abs(ax) > 0.6f){
				esperaAlavanca -= Game.elapsed;
				if (esperaAlavanca <= 0){
					mover(ax > 0 ? 1 : -1);
					esperaAlavanca = 0.35f;
				}
			} else {
				esperaAlavanca = 0;
			}

			float antes = pos;
			pos += (alvo - pos) * Math.min(1f, Game.elapsed * 12f);
			if (Math.abs(alvo - pos) < 0.002f) pos = alvo;
			if (pos != antes || arrasto != 0) arrumar();
			else aplicarAlpha();
		}

		private float[] alphas;

		private void arrumar(){
			int n = classes.size();
			if (n == 0 || width <= 0) return;
			if (alphas == null) alphas = new float[n];
			float cx = x + width/2f;
			float cy = y + height/2f;
			float vista = pos - arrasto / passo();
			float off1 = passo();
			float off2 = off1 + larguraMoldura(escalaVizinho()) + FOLGA;
			float esqUtil = x + SETA;
			float dirUtil = x + width - SETA;
			int sel = indice();

			for (int i = 0; i < n; i++){
				float d = i - vista;
				d = d - n * (float)Math.floor((d + n/2f) / n);
				float t = Math.abs(d);

				float esc = t >= 1 ? escalaVizinho() : escala - t*(escala - escalaVizinho());
				float off;
				if (t <= 1)      off = t*off1;
				else if (t <= 2) off = off1 + (t-1)*(off2-off1);
				else             off = off2 + (t-2)*(off2-off1);
				float px = cx + Math.signum(d)*off;

				float fw = larguraMoldura(esc);
				float fh = 15*esc + 8;
				NinePatch m = molduras.get(i);
				Image r = retratos.get(i);
				m.size(fw, fh);
				m.x = px - fw/2f;
				m.y = cy - fh/2f;
				r.scale.set(esc);
				r.x = px - 6*esc;
				r.y = cy - 7.5f*esc;
				if (t < 0.002f){
					PixelScene.align(m);
					PixelScene.align(r);
				}

				//luz: centro aceso, vizinhos em sombra
				float luz = Math.min(1f, t);
				HeroClass cl = classes.get(i);
				if (t < 0.5f && cl.isUnlocked()){
					float b = 1f - luz*1.6f;
					r.rm = r.gm = r.bm = Math.max(0.1f, b);
				} else if (t < 0.5f){
					r.rm = r.gm = r.bm = 0.1f;
				} else {
					//sombra com um leve tom de sangue
					r.rm = 0.16f; r.gm = 0.06f; r.bm = 0.08f;
				}
				r.ra = r.ga = r.ba = 0;
				m.rm = m.gm = m.bm = 1f - 0.45f*luz;

				float a;
				if (t <= 1)        a = 1f;
				else if (t <= 2)   a = 1f - (t-1)*0.45f;
				else               a = Math.max(0, 0.55f - (t-2)*1.1f);

				//corta o que passa da area util (setas) para nao invadir a arte do fundo
				float esq = m.x, dir = m.x + fw;
				float dentro = (Math.min(dir, dirUtil) - Math.max(esq, esqUtil)) / fw;
				dentro = GameMath.gate(0, dentro, 1);
				if (dentro < 0.999f) a *= Math.max(0, (dentro - 0.35f) / 0.65f);
				//os segundos vizinhos so aparecem inteiros
				if (t > 1.5f && dentro < 0.999f) a = 0;
				alphas[i] = a;
			}
			aplicarAlpha();
		}

		private void aplicarAlpha(){
			if (alphas == null) return;
			for (int i = 0; i < alphas.length; i++){
				float a = alphas[i] * uiAlpha;
				molduras.get(i).alpha(a);
				retratos.get(i).alpha(a);
				molduras.get(i).visible = retratos.get(i).visible = a > 0.01f;
			}
			setaEsq.icon().alpha(uiAlpha);
			setaDir.icon().alpha(uiAlpha);
			setaEsq.enable(uiAlpha != 0 && classes.size() > 1);
			setaDir.enable(uiAlpha != 0 && classes.size() > 1);
		}
	}

	private class GameOptions extends Component {

		private NinePatch bg;

		private ArrayList<StyledButton> buttons;
		private ArrayList<ColorBlock> spacers;

		protected StyledButton challengeButton;

		@Override
		protected void createChildren() {

			bg = Chrome.get(Chrome.Type.GREY_BUTTON_TR);
			add(bg);

			buttons = new ArrayList<>();
			spacers = new ArrayList<>();
			StyledButton seedButton = new StyledButton(Chrome.Type.BLANK, Messages.get(HeroSelectScene.class, "custom_seed"), 6){
				@Override
				protected void onClick() {
					if (!Badges.isUnlocked(Badges.Badge.VICTORY) && !CNTeste.liberado()){
						CrimsonNocturne.scene().addToFront( new WndTitledMessage(
								Icons.get(Icons.SEED),
								Messages.get(HeroSelectScene.class, "custom_seed"),
								Messages.get(HeroSelectScene.class, "custom_seed_nowin"))
						);
						return;
					}

					String existingSeedtext = CNSettings.customSeed();
					CrimsonNocturne.scene().addToFront( new WndTextInput(Messages.get(HeroSelectScene.class, "custom_seed_title"),
							Messages.get(HeroSelectScene.class, "custom_seed_desc"),
							existingSeedtext,
							20,
							false,
							Messages.get(HeroSelectScene.class, "custom_seed_set"),
							Messages.get(HeroSelectScene.class, "custom_seed_clear")){
						@Override
						public void onSelect(boolean positive, String text) {
							text = DungeonSeed.formatText(text);
							long seed = DungeonSeed.convertFromText(text);

							if (positive && seed != -1){

								for (GamesInProgress.Info info : GamesInProgress.checkAll()){
									if (info.customSeed.isEmpty() && info.seed == seed){
										CNSettings.customSeed("");
										icon.resetColor();
										CrimsonNocturne.scene().addToFront(new WndMessage(Messages.get(HeroSelectScene.class, "custom_seed_duplicate")));
										return;
									}
								}

								CNSettings.customSeed(text);
								icon.hardlight(1f, 1.5f, 0.67f);
							} else {
								CNSettings.customSeed("");
								icon.resetColor();
							}
							updateOptionsColor();
						}
					});
				}
			};
			seedButton.leftJustify = true;
			seedButton.icon(Icons.get(Icons.SEED));
			if (!CNSettings.customSeed().isEmpty()) seedButton.icon().hardlight(1f, 1.5f, 0.67f);;
			buttons.add(seedButton);
			add(seedButton);

			StyledButton dailyButton = new StyledButton(Chrome.Type.BLANK, Messages.get(HeroSelectScene.class, "daily"), 6){

				private static final long SECOND = 1000;
				private static final long MINUTE = 60 * SECOND;
				private static final long HOUR = 60 * MINUTE;
				private static final long DAY = 24 * HOUR;

				@Override
				protected void onClick() {
					super.onClick();

					if (!Badges.isUnlocked(Badges.Badge.VICTORY) && !CNTeste.liberado()){
						CrimsonNocturne.scene().addToFront( new WndTitledMessage(
								Icons.get(Icons.CALENDAR),
								Messages.get(HeroSelectScene.class, "daily"),
								Messages.get(HeroSelectScene.class, "daily_nowin"))
						);
						return;
					}

					long diff = (CNSettings.lastDaily() + DAY) - Game.realTime;
					if (diff > 24*HOUR){
						CrimsonNocturne.scene().addToFront(new WndMessage(Messages.get(HeroSelectScene.class, "daily_unavailable_long", (diff / DAY)+1)));
						return;
					}

					for (GamesInProgress.Info game : GamesInProgress.checkAll()){
						if (game.daily){
							CrimsonNocturne.scene().addToFront(new WndMessage(Messages.get(HeroSelectScene.class, "daily_existing")));
							return;
						}
					}

					Image icon = Icons.get(Icons.CALENDAR);
					if (diff <= 0)  icon.hardlight(0.5f, 1f, 2f);
					else            icon.hardlight(1f, 0.5f, 2f);
					CrimsonNocturne.scene().addToFront(new WndOptions(
							icon,
							Messages.get(HeroSelectScene.class, "daily"),
							diff > 0 ?
								Messages.get(HeroSelectScene.class, "daily_repeat") :
								Messages.get(HeroSelectScene.class, "daily_desc"),
							Messages.get(HeroSelectScene.class, "daily_yes"),
							Messages.get(HeroSelectScene.class, "daily_no")){
						@Override
						protected void onSelect(int index) {
							if (index == 0){
								if (diff <= 0) {
									long time = Game.realTime - (Game.realTime % DAY);

									//earliest possible daily for v4.0 is Apr 01 2026
									//which is 20,544 days after Jan 1 1970
									time = Math.max(time, 20_544 * DAY);

									CNSettings.lastDaily(time);
									Dungeon.dailyReplay = false;
								} else {
									Dungeon.dailyReplay = true;
								}

								Dungeon.hero = null;
								Dungeon.daily = true;
								Dungeon.initSeed();
								ActionIndicator.clearAction();
								InterlevelScene.mode = InterlevelScene.Mode.DESCEND;

								Game.switchScene( InterlevelScene.class );
							}
						}
					});
				}

				private long timeToUpdate = 0;

				private final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss", Locale.ROOT);
				{
					dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
				}

				@Override
				public void update() {
					super.update();

					if (Game.realTime > timeToUpdate && visible){
						long diff = (CNSettings.lastDaily() + DAY) - Game.realTime;

						if (diff > 0){
							if (diff > 30*HOUR){
								text("30:00:00+");
							} else {
								text(dateFormat.format(new Date(diff)));
							}
							timeToUpdate = Game.realTime + SECOND;
						} else {
							text(Messages.get(HeroSelectScene.class, "daily"));
							timeToUpdate = Long.MAX_VALUE;
						}
					}

				}
			};
			dailyButton.leftJustify = true;
			dailyButton.icon(Icons.get(Icons.CALENDAR));
			add(dailyButton);
			buttons.add(dailyButton);

			challengeButton = new StyledButton(Chrome.Type.BLANK, Messages.get(WndChallenges.class, "title"), 6){
				@Override
				protected void onClick() {
					if (!Badges.isUnlocked(Badges.Badge.VICTORY) && !CNTeste.liberado()){
						CrimsonNocturne.scene().addToFront( new WndTitledMessage(
								Icons.get(Icons.CHALLENGE_GREY),
								Messages.get(WndChallenges.class, "title"),
								Messages.get(HeroSelectScene.class, "challenges_nowin")
						));
						return;
					}

					CrimsonNocturne.scene().addToFront(new WndChallenges(CNSettings.challenges(), true) {
						public void onBackPressed() {
							super.onBackPressed();
							icon(Icons.get(CNSettings.challenges() > 0 ? Icons.CHALLENGE_COLOR : Icons.CHALLENGE_GREY));
							updateOptionsColor();
						}
					} );
				}
			};
			challengeButton.leftJustify = true;
			challengeButton.icon(Icons.get(CNSettings.challenges() > 0 ? Icons.CHALLENGE_COLOR : Icons.CHALLENGE_GREY));
			add(challengeButton);
			buttons.add(challengeButton);

			int unlockedCount = 0;
			for (HeroClass cls : HeroClass.values()){
				if (cls.isUnlocked()) unlockedCount++;
			}

			if (unlockedCount >= 2) {
				StyledButton randomButton = new StyledButton(Chrome.Type.BLANK, Messages.get(HeroSelectScene.class, "randomize"), 6) {
					@Override
					protected void onClick() {

						if (Badges.isUnlocked(Badges.Badge.VICTORY) || CNTeste.liberado()){
							CrimsonNocturne.scene().addToFront(new WndRandomize());
						} else {

							HeroClass randomCls;
							do {
								randomCls = Random.oneOf(HeroClass.values());
							} while (!randomCls.isUnlocked());
							setSelectedHero(randomCls);
							GamesInProgress.randomizedClass = true;
						}
					}
				};
				randomButton.leftJustify = true;
				randomButton.icon(Icons.SHUFFLE.get());
				buttons.add(randomButton);
				add(randomButton);
			}

			for (int i = 1; i < buttons.size(); i++){
				ColorBlock spc = new ColorBlock(1, 1, 0xFF000000);
				add(spc);
				spacers.add(spc);
			}
		}

		private class WndRandomize extends Window {

			CheckBox chkHero;
			CheckBox chkChals;
			OptionSlider optChals;

			public WndRandomize(){
				super();

				chkHero = new CheckBox(Messages.get(HeroSelectScene.class, "randomize_hero")){
					@Override
					public void checked(boolean value) {
						super.checked(value);
						heroWasRandomized = value;
					}
				};
				chkHero.setRect(0, 0, 120, 16);
				chkHero.checked(heroWasRandomized);
				add(chkHero);

				chkChals = new CheckBox(Messages.get(HeroSelectScene.class, "randomize_chals")){
					@Override
					public void checked(boolean value) {
						super.checked(value);
						optChals.enable(value);
						chalWasRandomized = value;
					}
				};
				chkChals.setRect(0, 20, 120, 16);
				add(chkChals);

				int max = Challenges.MAX_CHALS;
				optChals = new OptionSlider(Messages.get(HeroSelectScene.class, "randomize_chals_title"), "0", Integer.toString(max), 0, max) {
					@Override
					protected void onChange() {
						//do nothing immediately
					}
				};
				optChals.enable(false);
				optChals.setSelectedValue(Challenges.activeChallenges(CNSettings.challenges()));
				optChals.setRect(0, 38, 120, 22);
				add(optChals);

				chkChals.checked(chalWasRandomized);

				RedButton btnCancel = new RedButton(Messages.get(HeroSelectScene.class, "randomize_cancel")){
					@Override
					protected void onClick() {
						super.onClick();
						hide();
					}
				};
				btnCancel.setRect(61, 64, 60, 16);
				add(btnCancel);

				RedButton btnConfirm = new RedButton(Messages.get(HeroSelectScene.class, "randomize_confirm")){
					@Override
					protected void onClick() {
						super.onClick();
						hide();

						if (chkChals.checked()){
							int chals = optChals.getSelectedValue();
							ArrayList<Integer> chalMasks = new ArrayList<>();
							for (int i = 0; i < Challenges.MAX_CHALS; i++){
								chalMasks.add((int)Math.pow(2, i));
							}
							Random.shuffle(chalMasks);
							int mask = 0;
							for (int i = 0; i < chals; i++){
								mask += chalMasks.remove(0);
							}
							CNSettings.challenges(mask);
							challengeButton.icon(Icons.get(CNSettings.challenges() > 0 ? Icons.CHALLENGE_COLOR : Icons.CHALLENGE_GREY));
							CrimsonNocturne.scene().addToFront(new WndChallenges(mask, false));
						}

						if (chkHero.checked()){
							HeroClass randomCls;
							do {
								randomCls = Random.oneOf(HeroClass.values());
							} while (!randomCls.isUnlocked());
							setSelectedHero(randomCls);
							GamesInProgress.randomizedClass = true;
						} else {
							setSelectedHero(GamesInProgress.selectedClass);
						}
					}
				};
				btnConfirm.setRect(0, 64, 60, 16);
				add(btnConfirm);

				resize(120, (int)btnConfirm.bottom());

			}

		}

		@Override
		protected void layout() {
			super.layout();

			bg.x = x;
			bg.y = y;

			int width = 0;
			for (StyledButton btn : buttons){
				if (width < btn.reqWidth()) width = (int)btn.reqWidth();
			}
			width += bg.marginHor();

			int top = (int)y + bg.marginTop() - 1;
			int i = 0;
			for (StyledButton btn : buttons){
				btn.setRect(x+bg.marginLeft(), top, width - bg.marginHor(), 16);
				top = (int)btn.bottom();
				if (i < spacers.size()) {
					spacers.get(i).size(btn.width(), 1);
					spacers.get(i).x = btn.left();
					spacers.get(i).y = PixelScene.align(btn.bottom()-0.5f);
					i++;
				}
			}

			this.width = width;
			this.height = top+bg.marginBottom()-y-1;
			bg.size(this.width, this.height);

		}

		private void alpha( float value ){
			bg.alpha(value);

			for (StyledButton btn : buttons){
				btn.alpha(value);
			}

			for (ColorBlock spc : spacers){
				spc.alpha(value);
			}
		}
	}

}
