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
import com.crimsonnocturne.game.CNSettings;
import com.crimsonnocturne.motor.gltextures.SmartTexture;
import com.crimsonnocturne.motor.gltextures.TextureCache;
import com.crimsonnocturne.motor.glwrap.Texture;
import com.crimsonnocturne.motor.input.GameAction;
import com.crimsonnocturne.motor.input.PointerEvent;
import com.crimsonnocturne.motor.noosa.Image;
import com.crimsonnocturne.motor.noosa.PointerArea;
import com.crimsonnocturne.motor.noosa.ui.Component;
import com.crimsonnocturne.motor.utils.PointF;

//Crimson Nocturne (build-20): direcional na tela para andar por toque.
//- Semitransparente, no canto de baixo, sem cobrir o mapa inteiro.
//- 8 direcoes (com diagonais). Tocar e soltar = um passo; segurar = anda sem parar.
//- O dedo pode deslizar para outra direcao sem soltar.
//- Usa o mesmo caminho do analogico do controle (CellSelector), entao respeita portas, armadilhas, etc.
//- Tocar no mapa continua funcionando como antes. Liga/desliga em Ajustes > Interface.
//- O desenho e gerado aqui no codigo (circulo e setas), sem arte de terceiros.
public class DirecionalToque extends Component {

	public static final int TAMANHO = 60;

	//direcao segurada agora (lida pelo CellSelector a cada quadro)
	public static volatile GameAction acao = CNAction.NONE;

	//build-23: toque rapido. Se o dedo encosta e solta no mesmo quadro, o CellSelector nunca ve "acao";
	//guardamos a direcao do toque aqui e ele da o passo depois.
	public static volatile GameAction passoPendente = CNAction.NONE;

	private static final String TEXTURA = "cn_direcional_base";
	private static final String TEXTURA_LUZ = "cn_direcional_luz";

	private Image base;
	private Image luz;
	private PointerArea area;

	private static final float ALFA_PARADO = 0.55f;
	private static final float ALFA_TOCANDO = 0.85f;

	@Override
	protected void createChildren() {
		base = new Image( texturaBase() );
		base.alpha( ALFA_PARADO );
		add( base );

		luz = new Image( texturaLuz() );
		luz.visible = false;
		add( luz );

		area = new PointerArea( 0, 0, TAMANHO, TAMANHO ){
			@Override
			protected void onPointerDown( PointerEvent event ) {
				mudar( event );
			}

			@Override
			protected void onDrag( PointerEvent event ) {
				mudar( event );
			}

			@Override
			protected void onPointerUp( PointerEvent event ) {
				if (event == curEvent || curEvent == null) soltar();
			}
		};
		add( area );

		width = height = TAMANHO;
	}

	@Override
	protected void layout() {
		base.x = x;
		base.y = y;
		area.x = x;
		area.y = y;
		area.width = width;
		area.height = height;
	}

	private void mudar( PointerEvent event ){
		PointF p = camera().screenToCamera( (int)event.current.x, (int)event.current.y );
		float dx = p.x - (x + width/2f);
		float dy = p.y - (y + height/2f);

		GameAction nova;
		if (dx*dx + dy*dy < (width*0.12f)*(width*0.12f)){
			nova = CNAction.NONE; //centro: zona morta
		} else {
			//8 setores de 45 graus; 0 = direita, sentido horario (y cresce para baixo)
			double ang = Math.toDegrees( Math.atan2( dy, dx ) );
			int setor = (int)Math.floor( ((ang + 360 + 22.5) % 360) / 45 );
			switch (setor){
				case 0: default: nova = CNAction.E; break;
				case 1: nova = CNAction.SE; break;
				case 2: nova = CNAction.S; break;
				case 3: nova = CNAction.SW; break;
				case 4: nova = CNAction.W; break;
				case 5: nova = CNAction.NW; break;
				case 6: nova = CNAction.N; break;
				case 7: nova = CNAction.NE; break;
			}
		}
		if (nova != CNAction.NONE && acao == CNAction.NONE) passoPendente = nova;
		acao = nova;
		mostrar( nova );
	}

	private void soltar(){
		acao = CNAction.NONE;
		mostrar( CNAction.NONE );
	}

	private void mostrar( GameAction a ){
		base.alpha( a == CNAction.NONE ? ALFA_PARADO : ALFA_TOCANDO );
		if (a == CNAction.NONE){
			luz.visible = false;
			return;
		}
		int cx = 0, cy = 0;
		if (a == CNAction.N || a == CNAction.NE || a == CNAction.NW) cy = -1;
		if (a == CNAction.S || a == CNAction.SE || a == CNAction.SW) cy = +1;
		if (a == CNAction.E || a == CNAction.NE || a == CNAction.SE) cx = +1;
		if (a == CNAction.W || a == CNAction.NW || a == CNAction.SW) cx = -1;
		float passo = width / 3f;
		luz.x = x + width/2f + cx*passo - luz.width()/2f;
		luz.y = y + height/2f + cy*passo - luz.height()/2f;
		luz.visible = true;
	}

	@Override
	public void update() {
		super.update();
		//seguranca: se o dedo saiu da tela e o "soltar" foi parar em outra janela, para de andar
		if (acao != CNAction.NONE && !com.badlogic.gdx.Gdx.input.isTouched()){
			area.reset();
			soltar();
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		acao = CNAction.NONE;
		passoPendente = CNAction.NONE;
	}

	public static boolean ligado(){
		return CNSettings.direcional();
	}

	//---- desenho (gerado em codigo) ----

	private static int rgba( int rgb, int a ){
		return (rgb << 8) | (a & 0xFF);
	}

	private static SmartTexture texturaBase(){
		if (TextureCache.contains( TEXTURA )) return TextureCache.get( TEXTURA );
		SmartTexture tx = TextureCache.create( TEXTURA, TAMANHO, TAMANHO );
		Pixmap p = tx.bitmap;
		p.setBlending( Pixmap.Blending.None );
		p.setColor( 0 );
		p.fill();
		int c = TAMANHO/2;
		int r = TAMANHO/2 - 1;

		//aro carmesim e fundo escuro
		p.setColor( rgba( 0x8A1C2B, 230 ) );
		p.fillCircle( c, c, r );
		p.setColor( rgba( 0x120A10, 170 ) );
		p.fillCircle( c, c, r - 2 );

		//setas: cardeais maiores, diagonais menores
		int claro = rgba( 0xEEDFC6, 240 );
		int sombra = rgba( 0x000000, 200 );
		int d = TAMANHO/3; //distancia do centro ate a seta
		int s = 6;         //meia largura da seta cardeal
		seta( p, c, c - d, 0, -1, s, claro, sombra );
		seta( p, c, c + d, 0, +1, s, claro, sombra );
		seta( p, c - d, c, -1, 0, s, claro, sombra );
		seta( p, c + d, c, +1, 0, s, claro, sombra );
		int dd = (int)Math.round( d * 0.72 );
		setaDiagonal( p, c + dd, c - dd, +1, -1, claro, sombra );
		setaDiagonal( p, c - dd, c - dd, -1, -1, claro, sombra );
		setaDiagonal( p, c + dd, c + dd, +1, +1, claro, sombra );
		setaDiagonal( p, c - dd, c + dd, -1, +1, claro, sombra );

		//pino central
		p.setColor( rgba( 0x8A1C2B, 230 ) );
		p.fillCircle( c, c, 4 );
		p.setColor( rgba( 0x3A1018, 230 ) );
		p.fillCircle( c, c, 2 );

		tx.bitmap( p );
		tx.filter( Texture.NEAREST, Texture.NEAREST );
		return tx;
	}

	//seta cardeal: ponta para (dx,dy)
	private static void seta( Pixmap p, int cx, int cy, int dx, int dy, int s, int cor, int sombra ){
		int px = cx + dx*s, py = cy + dy*s;           //ponta
		int bx = cx - dx*(s/2), by = cy - dy*(s/2);   //centro da base
		int ox = dy*s, oy = dx*s;                     //meia base (perpendicular)
		p.setColor( sombra );
		p.fillTriangle( px+1, py+1, bx+ox+1, by+oy+1, bx-ox+1, by-oy+1 );
		p.setColor( cor );
		p.fillTriangle( px, py, bx+ox, by+oy, bx-ox, by-oy );
	}

	//seta diagonal: um triangulo retangulo apontando para o canto (dx,dy)
	private static void setaDiagonal( Pixmap p, int cx, int cy, int dx, int dy, int cor, int sombra ){
		int t = 6;
		int px = cx + dx*(t/2), py = cy + dy*(t/2);
		p.setColor( sombra );
		p.fillTriangle( px+1, py+1, px - dx*t + 1, py + 1, px + 1, py - dy*t + 1 );
		p.setColor( cor );
		p.fillTriangle( px, py, px - dx*t, py, px, py - dy*t );
	}

	private static SmartTexture texturaLuz(){
		if (TextureCache.contains( TEXTURA_LUZ )) return TextureCache.get( TEXTURA_LUZ );
		int t = 20;
		SmartTexture tx = TextureCache.create( TEXTURA_LUZ, t, t );
		Pixmap p = tx.bitmap;
		p.setBlending( Pixmap.Blending.None );
		p.setColor( 0 );
		p.fill();
		p.setColor( rgba( 0xD8263C, 150 ) );
		p.fillCircle( t/2, t/2, t/2 - 1 );
		tx.bitmap( p );
		tx.filter( Texture.NEAREST, Texture.NEAREST );
		return tx;
	}
}
