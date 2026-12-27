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

import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.CNAction;
import com.crimsonnocturne.game.CNSettings;
import com.crimsonnocturne.game.actors.Actor;
import com.crimsonnocturne.game.actors.Char;
import com.crimsonnocturne.game.actors.mobs.Mob;
import com.crimsonnocturne.game.items.Heap;
import com.crimsonnocturne.game.tiles.DungeonTilemap;
import com.crimsonnocturne.motor.input.ControllerHandler;
import com.crimsonnocturne.motor.input.GameAction;
import com.crimsonnocturne.motor.input.KeyBindings;
import com.crimsonnocturne.motor.input.KeyEvent;
import com.crimsonnocturne.motor.input.PointerEvent;
import com.crimsonnocturne.motor.input.ScrollEvent;
import com.crimsonnocturne.motor.noosa.Camera;
import com.crimsonnocturne.motor.noosa.Game;
import com.crimsonnocturne.motor.noosa.ScrollArea;
import com.crimsonnocturne.motor.utils.GameMath;
import com.crimsonnocturne.motor.utils.Point;
import com.crimsonnocturne.motor.utils.PointF;
import com.crimsonnocturne.motor.utils.Signal;

public class CellSelector extends ScrollArea {

	public Listener listener = null;
	
	public boolean enabled;
	
	private float dragThreshold;
	
	public CellSelector( DungeonTilemap map ) {
		super( map );
		camera = map.camera();
		
		dragThreshold = PixelScene.defaultZoom * DungeonTilemap.SIZE / 2;
		//Crimson Nocturne: no toque o limite e fisico (~7 mm), para um toque nao arrastar o mapa
		if (!com.crimsonnocturne.motor.utils.DeviceCompat.isDesktop()){
			float ppi = com.badlogic.gdx.Gdx.graphics.getPpiX();
			if (ppi > 0){
				dragThreshold = Math.max( dragThreshold, ppi * com.crimsonnocturne.game.CNToque.ARRASTE_MINIMO_POLEGADAS );
			}
		}
		
		mouseZoom = camera.zoom;
		KeyEvent.addKeyListener( keyListener );
	}
	
	private float mouseZoom;
	
	@Override
	protected void onScroll( ScrollEvent event ) {
		float diff = event.amount/10f;
		
		//scale zoom difference so zooming is consistent
		diff /= ((camera.zoom+1)/camera.zoom)-1;
		diff = Math.min(1, diff);
		mouseZoom = GameMath.gate( PixelScene.minZoom, mouseZoom - diff, PixelScene.maxZoom );
		
		zoom( Math.round(mouseZoom) );
	}
	
	@Override
	protected void onClick( PointerEvent event ) {
		if (dragging) {
			
			dragging = false;
			
		} else {
			
			PointF p = Camera.main.screenToCamera( (int) event.current.x, (int) event.current.y );

			//Prioritizes a sprite if it and a tile overlap, so long as that sprite isn't more than 4 pixels into another tile.
			//The extra check prevents large sprites from blocking the player from clicking adjacent tiles

			//hero first
			if (Dungeon.hero.sprite != null && Dungeon.hero.sprite.overlapsPoint( p.x, p.y )){
				PointF c = DungeonTilemap.tileCenterToWorld(Dungeon.hero.pos);
				if (Math.abs(p.x - c.x) <= 12 && Math.abs(p.y - c.y) <= 12) {
					select(Dungeon.hero.pos, event.button);
					return;
				}
			}

			//then mobs
			for (Char mob : Dungeon.level.mobs.toArray(new Mob[0])){
				if (mob.sprite != null && mob.sprite.overlapsPoint( p.x, p.y )){
					PointF c = DungeonTilemap.tileCenterToWorld(mob.pos);
					if (Math.abs(p.x - c.x) <= 12 && Math.abs(p.y - c.y) <= 12) {
						select(mob.pos, event.button);
						return;
					}
				}
			}

			//then heaps
			for (Heap heap : Dungeon.level.heaps.valueList()){
				if (heap.sprite != null && heap.sprite.overlapsPoint( p.x, p.y)){
					PointF c = DungeonTilemap.tileCenterToWorld(heap.pos);
					if (Math.abs(p.x - c.x) <= 12 && Math.abs(p.y - c.y) <= 12) {
						select(heap.pos, event.button);
						return;
					}
				}
			}
			
			select( ((DungeonTilemap)target).screenToTile(
				(int) event.current.x,
				(int) event.current.y,
					true ), event.button );
		}
	}

	//usado pelo controle "Zoom do mapa" em Ajustes (build-17)
	public void ajustarZoom( float value ) {
		value = zoom( value );
		mouseZoom = value;
	}

	private float zoom( float value ) {

		value = GameMath.gate( PixelScene.minZoom, value, PixelScene.maxZoom );
		CNSettings.zoom(Math.round(value - PixelScene.zoomRecomendado));
		camera.zoom( value );

		//Resets char and item sprite positions with the new camera zoom
		//This is important as sprites are centered on a 16x16 tile, but may have any sprite size
		//This can lead to none-whole coordinate, which need to be aligned with the zoom
		for (Char c : Actor.chars()){
			if (c.sprite != null && !c.sprite.isMoving){
				c.sprite.point(c.sprite.worldToCamera(c.pos));
			}
		}
		if (Dungeon.level != null) {
			for (Heap heap : Dungeon.level.heaps.valueList()) {
				if (heap.sprite != null) {
					heap.sprite.point(heap.sprite.worldToCamera(heap.pos));
				}
			}
		}

		return value;
	}
	
	public void select( int cell, int button ) {
		if (enabled && Dungeon.hero.ready && !GameScene.interfaceBlockingHero()
				&& listener != null && cell != -1) {

			//Crimson Nocturne build-27: no PC o clique do mouse nao anda com o heroi (so ataca/usa itens)
			if (button != PointerEvent.RIGHT && GameScene.ouvintePadrao( listener )
					&& !com.crimsonnocturne.game.CNMouse.cliquePermitido( cell )) {
				return;
			}

			switch (button){
				default:
					listener.onSelect( cell );
					break;
				case PointerEvent.RIGHT:
					listener.onRightClick( cell );
					break;
			}
			GameScene.ready();
			
		} else {
			
			GameScene.cancel();
			
		}
	}
	
	private boolean pinching = false;
	private PointerEvent another;
	private float startZoom;
	private float startSpan;
	
	@Override
	protected void onPointerDown( PointerEvent event ) {
		camera.edgeScroll.set(-1);
		if (event != curEvent && another == null) {
					
			if (curEvent.type == PointerEvent.Type.UP) {
				curEvent = event;
				onPointerDown( event );
				return;
			}
			
			pinching = true;
			
			another = event;
			startSpan = PointF.distance( curEvent.current, another.current );
			startZoom = camera.zoom;

			dragging = false;
		} else if (event != curEvent) {
			reset();
		}
	}
	
	@Override
	protected void onPointerUp( PointerEvent event ) {
		camera.edgeScroll.set(1);
		if (pinching && (event == curEvent || event == another)) {
			
			pinching = false;
			
			zoom(Math.round( camera.zoom ));
			
			dragging = true;
			if (event == curEvent) {
				curEvent = another;
			}
			another = null;
			lastPos.set( curEvent.current );
		}
	}
	
	private boolean dragging = false;
	private PointF lastPos = new PointF();
	
	@Override
	protected void onDrag( PointerEvent event ) {

		if (pinching) {

			float curSpan = PointF.distance( curEvent.current, another.current );
			float zoom = (startZoom * curSpan / startSpan);
			camera.zoom( GameMath.gate(
				PixelScene.minZoom,
					zoom - (zoom % 0.1f),
				PixelScene.maxZoom ) );

		} else {
		
			if (!dragging && PointF.distance( event.current, event.start ) > dragThreshold) {
				
				dragging = true;
				lastPos.set( event.current );
				
			} else if (dragging) {
				camera.shift( PointF.diff( lastPos, event.current ).invScale( camera.zoom ) );
				lastPos.set( event.current );
			}
		}
		
	}

	//used for movement
	private GameAction heldAction1 = CNAction.NONE;
	private GameAction heldAction2 = CNAction.NONE;
	//not used for movement, but helpful if the player holds 3 keys briefly
	private GameAction heldAction3 = CNAction.NONE;

	private float heldDelay = 0f;
	private boolean delayingForRelease = false;

	private static float initialDelay(){
		switch (CNSettings.movementHoldSensitivity()){
			case 0:
				return Float.POSITIVE_INFINITY;
			case 1:
				return 0.13f;
			case 2:
				return 0.09f;
			//note that delay starts ticking down on the frame it is processed
			// so in most cases the actual default wait is 50-58ms
			case 3: default:
				return 0.06f;
			case 4:
				return 0.03f;
		}
	}
	
	private Signal.Listener<KeyEvent> keyListener = new Signal.Listener<KeyEvent>() {
		@Override
		public boolean onSignal(KeyEvent event) {
			GameAction action = KeyBindings.getActionForKey( event );
			if (!event.pressed){

				if (action == CNAction.ZOOM_IN){
					zoom( camera.zoom+1 );
					mouseZoom = camera.zoom;
					return true;

				} else if (action == CNAction.ZOOM_OUT){
					zoom( camera.zoom-1 );
					mouseZoom = camera.zoom;
					return true;
				}
				
				if (heldAction1 != CNAction.NONE && heldAction1 == action) {
					heldAction1 = CNAction.NONE;
					if (heldAction2 != CNAction.NONE){
						heldAction1 = heldAction2;
						heldAction2 = CNAction.NONE;
						if (heldAction3 != CNAction.NONE){
							heldAction2 = heldAction3;
							heldAction3 = CNAction.NONE;
						}
					}
				} else if (heldAction2 != CNAction.NONE && heldAction2 == action){
					heldAction2 = CNAction.NONE;
					if (heldAction3 != CNAction.NONE){
						heldAction2 = heldAction3;
						heldAction3 = CNAction.NONE;
					}
				} else if (heldAction3 != CNAction.NONE && heldAction3 == action){
					heldAction3 = CNAction.NONE;
				}

				//move from the action immediately if it was being delayed
				// and another key wasn't recently released
				if (heldDelay > 0f && !delayingForRelease){
					heldDelay = 0f;
					moveFromActions(action, heldAction1, heldAction2);
				}

				if (heldAction1 == GameAction.NONE && heldAction2 == GameAction.NONE) {
					resetKeyHold();
					return true;
				} else {
					delayingForRelease = true;
					//in case more keys are being released
					//note that this delay can tick down while the hero is moving
					heldDelay = initialDelay();
				}

			} else if (!directionFromAction(action).isZero()) {

				Dungeon.hero.resting = false;
				lastCellMoved = -1;
				if (heldAction1 == CNAction.NONE){
					heldAction1 = action;
					heldDelay = initialDelay();
					delayingForRelease = false;
				} else if (heldAction2 == CNAction.NONE){
					heldAction2 = action;
				} else {
					heldAction3 = action;
				}

				return true;
			} else if (Dungeon.hero != null && Dungeon.hero.resting){
				Dungeon.hero.resting = false;
				return true;
			}
			
			return false;
		}
	};

	private GameAction leftStickAction = CNAction.NONE;

	@Override
	public void update() {
		super.update();

		GameAction newLeftStick = actionFromStick(ControllerHandler.leftStickPosition.x,
				ControllerHandler.leftStickPosition.y);
		//Crimson Nocturne: o direcional na tela funciona como o analogico do controle
		boolean doAnalogico = newLeftStick != CNAction.NONE;
		if (newLeftStick == CNAction.NONE){
			newLeftStick = com.crimsonnocturne.game.ui.DirecionalToque.acao;
		}
		//build-26: lembra se a direcao segurada vem do direcional na tela (passo mais lento)
		if (newLeftStick != CNAction.NONE) stickDoDirecional = !doAnalogico;
		//build-23: toque rapido no direcional (encostou e soltou antes deste quadro): um passo
		if (newLeftStick != CNAction.NONE){
			com.crimsonnocturne.game.ui.DirecionalToque.passoPendente = CNAction.NONE;
		} else if (com.crimsonnocturne.game.ui.DirecionalToque.passoPendente != CNAction.NONE
				&& leftStickAction == CNAction.NONE && heldAction1 == CNAction.NONE){
			GameAction passo = com.crimsonnocturne.game.ui.DirecionalToque.passoPendente;
			com.crimsonnocturne.game.ui.DirecionalToque.passoPendente = CNAction.NONE;
			if (!GameScene.interfaceBlockingHero()){
				lastCellMoved = -1;
				moverMarcando(true, passo);
			}
			return;
		}

		//skip logic here if there's no input, or if input is blocked
		if ((newLeftStick == leftStickAction
				&& leftStickAction == GameAction.NONE
					&& heldAction1 == CNAction.NONE)
					|| GameScene.interfaceBlockingHero()){
			return;
		}

		if (newLeftStick != leftStickAction){
			if (leftStickAction == CNAction.NONE){
				heldDelay = initialDelay();
				Dungeon.hero.resting = false;
			} else if (newLeftStick == CNAction.NONE && heldDelay > 0f){
				heldDelay = 0f;
				moverMarcando(stickDoDirecional, leftStickAction);
			}
			leftStickAction = newLeftStick;
		}

		if (heldDelay > 0){
			heldDelay -= Game.elapsed;
		}

		if ((heldAction1 == CNAction.NONE && leftStickAction == CNAction.NONE)){
			lastCellMoved = -1;
		} else if (Dungeon.hero.ready){
			processKeyHold();
		}
	}

	//prevents repeated inputs when the hero isn't moving
	private int lastCellMoved = 0;

	//build-26: a direcao do "analogico" atual veio do direcional na tela
	private boolean stickDoDirecional = false;

	//marca o passo antes de mover (o heroi pode andar na outra thread logo em seguida)
	private boolean moverMarcando(boolean doDirecional, GameAction... actions){
		com.crimsonnocturne.game.CNToque.passoDoDirecional = doDirecional;
		boolean ok = moveFromActions(actions);
		if (!ok) com.crimsonnocturne.game.CNToque.passoDoDirecional = false;
		return ok;
	}

	private boolean moveFromActions(GameAction... actions){
		if (Dungeon.hero == null || !Dungeon.hero.ready){
			return false;
		}

		if (GameScene.cancelCellSelector()){
			return false;
		}

		Point direction = new Point();
		for (GameAction action : actions) {
			direction.offset(directionFromAction(action));
		}
		int cell = Dungeon.hero.pos;
		//clamp to adjacent values (-1 to +1)
		cell += GameMath.gate(-1, direction.x, +1);
		cell += GameMath.gate(-1, direction.y, +1) * Dungeon.level.width();

		if (cell != Dungeon.hero.pos && cell != lastCellMoved){
			lastCellMoved = cell;
			if (Dungeon.hero.handle( cell )) {
				Dungeon.hero.next();
			}
			return true;

		} else {
			return false;
		}

	}

	private Point directionFromAction(GameAction action){
		if (action == CNAction.N)  return new Point( 0, -1);
		if (action == CNAction.NE) return new Point(+1, -1);
		if (action == CNAction.E)  return new Point(+1,  0);
		if (action == CNAction.SE) return new Point(+1, +1);
		if (action == CNAction.S)  return new Point( 0, +1);
		if (action == CNAction.SW) return new Point(-1, +1);;
		if (action == CNAction.W)  return new Point(-1,  0);
		if (action == CNAction.NW) return new Point(-1, -1);
		else                        return new Point();
	}

	//~80% deadzone
	private GameAction actionFromStick(float x, float y){
		if (x > 0.5f){
			if (y < -0.5f){
				return CNAction.NE;
			} else if (y > 0.5f){
				return CNAction.SE;
			} else if (x > 0.8f){
				return CNAction.E;
			}
		} else if (x < -0.5f){
			if (y < -0.5f){
				return CNAction.NW;
			} else if (y > 0.5f){
				return CNAction.SW;
			} else if (x < -0.8f){
				return CNAction.W;
			}
		} else if (y > 0.8f){
			return CNAction.S;
		} else if (y < -0.8f){
			return CNAction.N;
		}
		return CNAction.NONE;
	}

	public void processKeyHold() {
		//prioritize moving by controller stick over moving via keys
		if (!directionFromAction(leftStickAction).isZero() && heldDelay < 0) {
			enabled = Dungeon.hero.ready = true;
			Dungeon.observe();
			if (moverMarcando(stickDoDirecional, leftStickAction)) {
				Dungeon.hero.ready = false;
			}
		} else if (!(directionFromAction(heldAction1).offset(directionFromAction(heldAction2)).isZero())
				&& heldDelay <= 0){
			enabled = Dungeon.hero.ready = true;
			Dungeon.observe();
			if (moveFromActions(heldAction1, heldAction2)) {
				Dungeon.hero.ready = false;
			}
		}
	}
	
	public void resetKeyHold(){
		heldAction1 = heldAction2 = heldAction3 = CNAction.NONE;
	}
	
	public void cancel() {
		
		if (listener != null) {
			listener.onSelect( null );
		}
		
		GameScene.ready();
	}

	@Override
	public void reset() {
		super.reset();
		another = null;
		if (pinching){
			pinching = false;

			zoom( Math.round( camera.zoom ) );
		}
	}

	public void enable(boolean value){
		if (enabled != value){
			enabled = value;
		}
	}
	
	@Override
	public void destroy() {
		super.destroy();
		KeyEvent.removeKeyListener( keyListener );
	}
	
	public static abstract class Listener {
		public abstract void onSelect( Integer cell );

		public void onRightClick( Integer cell ){} //do nothing by default

		public abstract String prompt();
	}
}
