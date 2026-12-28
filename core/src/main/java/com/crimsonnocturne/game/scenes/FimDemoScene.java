/*
 * Crimson Nocturne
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

import com.badlogic.gdx.Input;
import com.crimsonnocturne.game.Assets;
import com.crimsonnocturne.game.Badges;
import com.crimsonnocturne.game.CNAction;
import com.crimsonnocturne.game.Chrome;
import com.crimsonnocturne.game.CrimsonNocturne;
import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.GamesInProgress;
import com.crimsonnocturne.game.effects.BannerSprites;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.ui.Icons;
import com.crimsonnocturne.game.ui.RenderedTextBlock;
import com.crimsonnocturne.game.ui.StyledButton;
import com.crimsonnocturne.game.ui.TitleBackground;
import com.crimsonnocturne.game.ui.Window;
import com.crimsonnocturne.motor.glwrap.Blending;
import com.crimsonnocturne.motor.input.ControllerHandler;
import com.crimsonnocturne.motor.input.GameAction;
import com.crimsonnocturne.motor.input.KeyBindings;
import com.crimsonnocturne.motor.input.KeyEvent;
import com.crimsonnocturne.motor.noosa.Camera;
import com.crimsonnocturne.motor.noosa.Game;
import com.crimsonnocturne.motor.noosa.Image;
import com.crimsonnocturne.motor.noosa.NinePatch;
import com.crimsonnocturne.motor.noosa.audio.Music;
import com.crimsonnocturne.motor.noosa.ui.Component;
import com.crimsonnocturne.motor.utils.RectF;
import com.crimsonnocturne.motor.utils.Signal;

//build-31: tela inteira de fim da demo, aberta ao sair do andar do chefe da primeira regiao.
//Substitui a janela antiga (que era criada na thread dos atores e fechava o jogo).
//Arte que ja existe: fundo e logo do titulo. Sem pedido de lista de desejos e sem link externo.
//Mouse/toque: clique nos botoes. Teclado: setas/WASD escolhem, Enter/Espaco confirmam, Esc volta ao titulo.
//Controle: direcional escolhe, A confirma, Start volta ao titulo; o cursor do controle (R2) tambem clica.
public class FimDemoScene extends PixelScene {

	private static final int BTN_HEIGHT = 22;
	private static final int GAP = 3;

	private Botao[] botoes;
	private int escolhido = 0;

	@Override
	public void create() {
		super.create();

		//a caçada da demo termina aqui: o save do slot sai, como antes ao escolher "voltar ao titulo"
		if (GamesInProgress.curSlot > 0) {
			Dungeon.deleteGame( GamesInProgress.curSlot, true );
		}
		Badges.saveGlobal();

		Music.INSTANCE.play( Assets.Music.THEME_FINALE, true );

		uiCamera.visible = false;

		int w = Camera.main.width;
		int h = Camera.main.height;
		RectF insets = getCommonInsets();

		TitleBackground BG = new TitleBackground(w, h);
		add(BG);

		w -= insets.left + insets.right;
		h -= insets.top + insets.bottom;

		boolean paisagem = landscape();
		int largura = paisagem ? 240 : Math.min(220, w - 8);

		//logo do titulo, menor, no alto
		final Image logo = BannerSprites.get( paisagem ? BannerSprites.Type.TITLE_LAND : BannerSprites.Type.TITLE_PORT );
		float cabe = Math.min( (h * (paisagem ? 0.30f : 0.26f)) / logo.height, (w - 8) / logo.width );
		//pixel art: amplia so em passos inteiros (ate 2x); se nao couber, reduz
		float escala = cabe >= 1f ? Math.min(2f, (float)Math.floor(cabe)) : cabe;
		logo.scale.set(escala);
		logo.x = insets.left + (w - logo.width()) / 2f;
		logo.y = insets.top + 4;
		align(logo);
		add(logo);

		Image brilho = new Image(BannerSprites.get( paisagem ? BannerSprites.Type.TITLE_GLOW_LAND : BannerSprites.Type.TITLE_GLOW_PORT)){
			private float tempo = 0;
			@Override
			public void update() {
				super.update();
				am = Math.max(0f, (float)Math.sin( tempo += Game.elapsed ));
				if (tempo >= 1.5f*Math.PI) tempo = 0;
			}
			@Override
			public void draw() {
				Blending.setLightMode();
				super.draw();
				Blending.setNormalMode();
			}
		};
		brilho.scale.set(escala);
		brilho.x = logo.x + (logo.width() - brilho.width())/2f;
		brilho.y = logo.y;
		add(brilho);

		Painel painel = new Painel();
		painel.setSize(largura, 0);
		add(painel);

		Botao deNovo = new Botao(Messages.get(this, "de_novo"), Icons.get(Icons.ENTER)){
			@Override
			protected void onClick() {
				super.onClick();
				cacarDeNovo();
			}
		};
		Botao titulo = new Botao(Messages.get(this, "voltar"), Icons.get(Icons.EXIT)){
			@Override
			protected void onClick() {
				super.onClick();
				voltarAoTitulo();
			}
		};
		botoes = new Botao[]{ deNovo, titulo };

		float altBotoes;
		if (paisagem) {
			float lb = (largura - GAP) / 2f;
			deNovo.setSize(lb, BTN_HEIGHT);
			titulo.setSize(lb, BTN_HEIGHT);
			deNovo.caberNaLargura();
			titulo.caberNaLargura();
			float alt = Math.max(deNovo.height(), titulo.height());
			deNovo.setSize(lb, alt);
			titulo.setSize(lb, alt);
			altBotoes = alt;
		} else {
			deNovo.setSize(largura, BTN_HEIGHT);
			titulo.setSize(largura, BTN_HEIGHT);
			deNovo.caberNaLargura();
			titulo.caberNaLargura();
			altBotoes = deNovo.height() + GAP + titulo.height();
		}
		add(deNovo);
		add(titulo);

		//painel e botoes centrados no espaco abaixo do logo
		float topoLivre = logo.y + logo.height() + 2;
		float total = painel.height() + GAP + altBotoes;
		float topo = Math.max(topoLivre, topoLivre + (insets.top + h - topoLivre - total) / 2f);
		float esq = insets.left + (w - largura) / 2f;

		painel.setPos(esq, topo);
		align(painel);

		if (paisagem) {
			deNovo.setPos(esq, painel.bottom() + GAP);
			titulo.setPos(deNovo.right() + GAP, painel.bottom() + GAP);
		} else {
			deNovo.setPos(esq, painel.bottom() + GAP);
			titulo.setPos(esq, deNovo.bottom() + GAP);
		}
		align(deNovo);
		align(titulo);

		realcar();

		KeyEvent.addKeyListener(teclas);

		fadeIn();
	}

	@Override
	public void destroy() {
		KeyEvent.removeKeyListener(teclas);
		super.destroy();
	}

	private void cacarDeNovo(){
		CrimsonNocturne.switchScene( HeroSelectScene.class );
	}

	private void voltarAoTitulo(){
		CrimsonNocturne.switchScene( TitleScene.class );
	}

	@Override
	protected void onBackPressed() {
		voltarAoTitulo();
	}

	private void realcar(){
		for (int i = 0; i < botoes.length; i++){
			botoes[i].realce(i == escolhido);
		}
	}

	private final Signal.Listener<KeyEvent> teclas = new Signal.Listener<KeyEvent>() {
		@Override
		public boolean onSignal(KeyEvent ev) {
			if (!ev.pressed || botoes == null) return false;
			int c = ev.code;
			GameAction a = KeyBindings.getActionForKey(ev);
			int dpad = ControllerHandler.DPAD_KEY_OFFSET;
			if (c == Input.Keys.DPAD_LEFT + dpad || c == Input.Keys.DPAD_UP + dpad
					|| a == CNAction.W || a == CNAction.N){
				escolhido = (escolhido + botoes.length - 1) % botoes.length;
				realcar();
				return true;
			}
			if (c == Input.Keys.DPAD_RIGHT + dpad || c == Input.Keys.DPAD_DOWN + dpad
					|| a == CNAction.E || a == CNAction.S || c == Input.Keys.TAB){
				escolhido = (escolhido + 1) % botoes.length;
				realcar();
				return true;
			}
			if (c == Input.Keys.ENTER || c == Input.Keys.NUMPAD_ENTER || c == Input.Keys.SPACE
					|| c == Input.Keys.BUTTON_A || a == CNAction.WAIT_OR_PICKUP){
				if (escolhido == 0) cacarDeNovo();
				else voltarAoTitulo();
				return true;
			}
			return false;
		}
	};

	private static class Botao extends StyledButton {

		public Botao(String texto, Image icone){
			super(Chrome.Type.RED_BUTTON, texto);
			icon(icone);
		}

		void realce(boolean sim){
			if (sim){
				bg.brightness(1.6f);
				textColor(Window.TITLE_COLOR);
			} else {
				bg.resetColor();
				bg.brightness(0.8f);
				textColor(Window.WHITE);
			}
		}
	}

	private static class Painel extends Component {

		NinePatch bg;
		RenderedTextBlock titulo, continua, texto;

		@Override
		protected void createChildren() {
			bg = Chrome.get(Chrome.Type.WINDOW);
			add(bg);

			titulo = PixelScene.renderTextBlock(Messages.get(FimDemoScene.class, "title"), 9);
			titulo.hardlight(Window.TITLE_COLOR);
			add(titulo);

			continua = PixelScene.renderTextBlock(Messages.get(FimDemoScene.class, "continua"), 7);
			continua.hardlight(0xFF6A5A);
			add(continua);

			texto = PixelScene.renderTextBlock(Messages.get(FimDemoScene.class, "texto"), 6);
			add(texto);
		}

		@Override
		protected void layout() {
			bg.x = x;
			bg.y = y;

			int mw = (int)width - bg.marginHor() - 4;
			titulo.maxWidth(mw);
			titulo.align(RenderedTextBlock.CENTER_ALIGN);
			continua.maxWidth(mw);
			continua.align(RenderedTextBlock.CENTER_ALIGN);
			texto.maxWidth(mw);

			titulo.setPos(x + (width - titulo.width()) / 2f, y + bg.marginTop() + 2);
			continua.setPos(x + (width - continua.width()) / 2f, titulo.bottom() + 4);
			texto.setPos(x + bg.marginLeft() + 2, continua.bottom() + 5);

			height = (texto.bottom() + 4) - y;
			height += bg.marginBottom();

			bg.size(width, height);
		}
	}
}
