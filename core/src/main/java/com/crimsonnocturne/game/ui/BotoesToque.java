/*
 * Crimson Nocturne
 * Copyright (C) 2026 Crimson Nocturne
 *
 * Este programa e software livre: voce pode redistribui-lo e/ou modifica-lo
 * sob os termos da GNU General Public License, versao 3 ou posterior.
 */

package com.crimsonnocturne.game.ui;

import com.badlogic.gdx.graphics.Pixmap;
import com.crimsonnocturne.game.CNAction;
import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.items.Item;
import com.crimsonnocturne.game.items.KindOfWeapon;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.scenes.PixelScene;
import com.crimsonnocturne.game.sprites.ItemSprite;
import com.crimsonnocturne.game.sprites.ItemSpriteSheet;
import com.crimsonnocturne.motor.gltextures.SmartTexture;
import com.crimsonnocturne.motor.gltextures.TextureCache;
import com.crimsonnocturne.motor.glwrap.Texture;
import com.crimsonnocturne.motor.input.GameAction;
import com.crimsonnocturne.motor.input.KeyBindings;
import com.crimsonnocturne.motor.input.KeyEvent;
import com.crimsonnocturne.motor.noosa.BitmapText;
import com.crimsonnocturne.motor.noosa.Image;
import com.crimsonnocturne.motor.noosa.ui.Component;
import com.crimsonnocturne.motor.utils.Signal;

//Crimson Nocturne (build-23): botoes de acao na tela, do lado oposto ao direcional.
//- ATACAR (grande): golpeia o inimigo mais proximo, ou anda ate ele (AcoesRapidas.atacar).
//- CURA (menor): bebe o consumivel de vida conhecido; mostra quantos ha e fica apagado com 0.
//- Semitransparentes; aparecem e somem junto com o direcional (Ajustes > Interface).
//- O teclado (Q e G) e o controle (A e clique do analogico direito) chamam as mesmas acoes,
//  mesmo com os botoes escondidos: o ouvinte de teclas fica ativo sempre.
//- Desenho gerado aqui no codigo; os icones sao os do proprio jogo (arma equipada e frasco).
public class BotoesToque extends Component {

	public static final int ATAQUE = 40;
	public static final int CURA = 30;
	public static final int GAP = 4;

	//caixa ocupada pelos dois botoes (para o registro de mensagens nao ficar por baixo)
	public static final int LARGURA = ATAQUE + GAP + CURA;
	public static final int ALTURA = ATAQUE + 6;

	private static final float ALFA = 0.6f;
	private static final float ALFA_TOCANDO = 0.9f;
	private static final float ALFA_DESLIGADO = 0.3f;

	private Botao ataque;
	private Botao cura;
	private BitmapText qtd;

	private Signal.Listener<KeyEvent> teclas;

	private float relogio = 0;
	private int ultimaQtd = -1;
	private Item ultimoItemCura = null;
	private KindOfWeapon ultimaArma = null;
	private boolean iconeArmaFeito = false;

	public BotoesToque(){
		super();
		//teclado e controle: valem mesmo com os botoes escondidos (PC)
		KeyEvent.addKeyListener( teclas = new Signal.Listener<KeyEvent>() {
			@Override
			public boolean onSignal( KeyEvent event ) {
				GameAction a = KeyBindings.getActionForKey( event );
				if (a != CNAction.TAG_ATTACK && a != CNAction.CURA_RAPIDA) return false;
				if (com.crimsonnocturne.game.scenes.GameScene.interfaceBlockingHero()) return false;
				if (event.pressed){
					if (a == CNAction.TAG_ATTACK) AcoesRapidas.atacar();
					else AcoesRapidas.curar();
				}
				return true;
			}
		});
	}

	@Override
	protected void createChildren() {
		ataque = new Botao( ATAQUE, "cn_botao_ataque" ){
			@Override
			protected void onClick() {
				AcoesRapidas.atacar();
			}
			@Override
			protected String hoverText() {
				return Messages.titleCase( Messages.get( BotoesToque.class, "atacar" ) );
			}
		};
		add( ataque );

		cura = new Botao( CURA, "cn_botao_cura" ){
			@Override
			protected void onClick() {
				AcoesRapidas.curar();
			}
			@Override
			protected String hoverText() {
				return Messages.titleCase( Messages.get( BotoesToque.class, "curar" ) );
			}
		};
		add( cura );

		qtd = new BitmapText( PixelScene.pixelFont );
		add( qtd );

		width = LARGURA;
		height = ALTURA;
	}

	@Override
	protected void layout() {
		//ataque embaixo, do lado de fora; cura ao lado, um pouco acima (arco, como o polegar alcanca)
		boolean ataqueADireita = !com.crimsonnocturne.game.CNSettings.flipTags();
		float ax = ataqueADireita ? x + width - ATAQUE : x;
		float cx = ataqueADireita ? x : x + width - CURA;
		ataque.setRect( ax, y + height - ATAQUE, ATAQUE, ATAQUE );
		cura.setRect( cx, y, CURA, CURA );
		posicionarQtd();
	}

	private void posicionarQtd(){
		qtd.measure();
		qtd.x = cura.right() - qtd.width() - 3;
		qtd.y = cura.bottom() - qtd.baseLine() - 3;
		PixelScene.align( qtd );
	}

	@Override
	public void update() {
		super.update();
		if (!visible || Dungeon.hero == null) return;
		relogio -= com.crimsonnocturne.motor.noosa.Game.elapsed;
		if (relogio > 0) return;
		relogio = 0.2f;

		//icone do ataque: a arma equipada (ou o punho, se nao houver)
		KindOfWeapon arma = Dungeon.hero.belongings.weapon();
		if (!iconeArmaFeito || arma != ultimaArma){
			ultimaArma = arma;
			iconeArmaFeito = true;
			ataque.icone( arma != null ? new ItemSprite( arma ) : new ItemSprite( ItemSpriteSheet.WEAPON_HOLDER ) );
		}
		ataque.ligado( AcoesRapidas.alvo() != null );

		//cura: quantidade e o frasco que sera bebido
		int n = AcoesRapidas.quantidadeDeCura();
		Item it = AcoesRapidas.itemDeCura();
		if (n != ultimaQtd || it != ultimoItemCura){
			ultimaQtd = n;
			ultimoItemCura = it;
			cura.icone( it != null ? new ItemSprite( it ) : new ItemSprite( ItemSpriteSheet.POTION_HOLDER ) );
			qtd.text( Integer.toString( n ) );
			qtd.hardlight( n > 0 ? 0xFFFFFF : 0xFF6060 );
			posicionarQtd();
			bringToFront( qtd );
		}
		cura.ligado( n > 0 );
	}

	@Override
	public synchronized void destroy() {
		super.destroy();
		KeyEvent.removeKeyListener( teclas );
	}

	//---- botao redondo ----

	private static class Botao extends Button {

		private final int tam;
		private final String tex;
		private Image base;
		private ItemSprite icone;
		private boolean ligado = true;
		private boolean apertado = false;

		Botao( int tam, String tex ){
			super();
			this.tam = tam;
			this.tex = tex;
			base = new Image( textura( tex, tam ) );
			add( base );
			setSize( tam, tam );
			pintar();
		}

		void icone( ItemSprite s ){
			if (icone != null) icone.killAndErase();
			icone = s;
			float maior = Math.max( s.width(), s.height() );
			float alvo = tam * 0.55f;
			if (maior > alvo) s.scale.set( alvo / maior );
			add( icone );
			layout();
			pintar();
		}

		void ligado( boolean v ){
			if (v == ligado) return;
			ligado = v;
			pintar();
		}

		private void pintar(){
			float a = !ligado ? ALFA_DESLIGADO : (apertado ? ALFA_TOCANDO : ALFA);
			base.alpha( a );
			if (icone != null) icone.alpha( !ligado ? ALFA_DESLIGADO : Math.min( 1f, a + 0.3f ) );
		}

		@Override
		protected void onPointerDown() {
			apertado = true;
			pintar();
		}

		@Override
		protected void onPointerUp() {
			apertado = false;
			pintar();
		}

		@Override
		protected void layout() {
			super.layout();
			if (base != null){
				base.x = x;
				base.y = y;
			}
			if (icone != null){
				icone.x = x + (width - icone.width()) / 2f;
				icone.y = y + (height - icone.height()) / 2f;
				PixelScene.align( icone );
			}
		}
	}

	private static int rgba( int rgb, int a ){
		return (rgb << 8) | (a & 0xFF);
	}

	private static SmartTexture textura( String nome, int t ){
		if (TextureCache.contains( nome )) return TextureCache.get( nome );
		SmartTexture tx = TextureCache.create( nome, t, t );
		Pixmap p = tx.bitmap;
		p.setBlending( Pixmap.Blending.None );
		p.setColor( 0 );
		p.fill();
		int c = t / 2;
		int r = t / 2 - 1;
		//mesmo estilo do direcional: aro carmesim, fundo escuro
		p.setColor( rgba( 0x8A1C2B, 230 ) );
		p.fillCircle( c, c, r );
		p.setColor( rgba( 0x120A10, 190 ) );
		p.fillCircle( c, c, r - 2 );
		tx.bitmap( p );
		tx.filter( Texture.NEAREST, Texture.NEAREST );
		return tx;
	}
}
