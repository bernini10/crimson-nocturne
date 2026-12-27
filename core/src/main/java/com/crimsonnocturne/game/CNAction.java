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

import com.badlogic.gdx.Input;
import com.crimsonnocturne.motor.input.ControllerHandler;
import com.crimsonnocturne.motor.input.GameAction;
import com.crimsonnocturne.motor.input.KeyBindings;
import com.crimsonnocturne.motor.input.KeyEvent;
import com.crimsonnocturne.motor.utils.Bundle;
import com.crimsonnocturne.motor.utils.FileUtils;

import java.io.IOException;
import java.util.LinkedHashMap;

public class CNAction extends GameAction {

	protected CNAction( String name ){
		super( name );
	}

	//--New references to existing actions from GameAction
	public static final GameAction NONE  = GameAction.NONE;
	public static final GameAction BACK  = GameAction.BACK;

	public static final GameAction LEFT_CLICK   = GameAction.LEFT_CLICK;
	public static final GameAction RIGHT_CLICK  = GameAction.RIGHT_CLICK;
	public static final GameAction MIDDLE_CLICK = GameAction.MIDDLE_CLICK;
	//--

	public static final GameAction N            = new CNAction("n");
	public static final GameAction W            = new CNAction("w");
	public static final GameAction S            = new CNAction("s");
	public static final GameAction E            = new CNAction("e");
	public static final GameAction NW           = new CNAction("nw");
	public static final GameAction NE           = new CNAction("ne");
	public static final GameAction SW           = new CNAction("sw");
	public static final GameAction SE           = new CNAction("se");
	public static final GameAction WAIT_OR_PICKUP   = new CNAction("wait_or_pickup");

	public static final GameAction INVENTORY    = new CNAction("inventory");
	public static final GameAction INVENTORY_SELECTOR   = new CNAction("inventory_selector");
	public static final GameAction QUICKSLOT_SELECTOR   = new CNAction("quickslot_selector");
	public static final GameAction QUICKSLOT_1  = new CNAction("quickslot_1");
	public static final GameAction QUICKSLOT_2  = new CNAction("quickslot_2");
	public static final GameAction QUICKSLOT_3  = new CNAction("quickslot_3");
	public static final GameAction QUICKSLOT_4  = new CNAction("quickslot_4");
	public static final GameAction QUICKSLOT_5  = new CNAction("quickslot_5");
	public static final GameAction QUICKSLOT_6  = new CNAction("quickslot_6");

	public static final GameAction BAG_1        = new CNAction("bag_1");
	public static final GameAction BAG_2        = new CNAction("bag_2");
	public static final GameAction BAG_3        = new CNAction("bag_3");
	public static final GameAction BAG_4        = new CNAction("bag_4");
	public static final GameAction BAG_5        = new CNAction("bag_5");

	public static final GameAction EXAMINE      = new CNAction("examine");
	public static final GameAction WAIT         = new CNAction("wait");
	public static final GameAction REST         = new CNAction("rest");

	public static final GameAction TAG_ATTACK   = new CNAction("tag_attack");
	//build-23: cura rapida (bebe o consumivel de vida conhecido, sem abrir o alforje)
	public static final GameAction CURA_RAPIDA  = new CNAction("cura_rapida");
	public static final GameAction TAG_ACTION   = new CNAction("tag_action");
	public static final GameAction TAG_LOOT     = new CNAction("tag_loot");
	public static final GameAction TAG_RESUME   = new CNAction("tag_resume");

	public static final GameAction CYCLE        = new CNAction("cycle");

	public static final GameAction HERO_INFO    = new CNAction("hero_info");
	public static final GameAction JOURNAL      = new CNAction("journal");

	public static final GameAction ZOOM_IN      = new CNAction("zoom_in");
	public static final GameAction ZOOM_OUT     = new CNAction("zoom_out");

	private static final LinkedHashMap<Integer, GameAction> defaultBindings = new LinkedHashMap<>();
	static {
		defaultBindings.put( Input.Keys.ESCAPE,         CNAction.BACK );
		defaultBindings.put( Input.Keys.BACKSPACE,      CNAction.BACK );

		defaultBindings.put( Input.Keys.W,              CNAction.N );
		defaultBindings.put( Input.Keys.A,              CNAction.W );
		defaultBindings.put( Input.Keys.S,              CNAction.S );
		defaultBindings.put( Input.Keys.D,              CNAction.E );
		defaultBindings.put( Input.Keys.SPACE,          CNAction.WAIT_OR_PICKUP);

		defaultBindings.put( Input.Keys.UP,             CNAction.N );
		defaultBindings.put( Input.Keys.LEFT,           CNAction.W );
		defaultBindings.put( Input.Keys.DOWN,           CNAction.S );
		defaultBindings.put( Input.Keys.RIGHT,          CNAction.E );

		defaultBindings.put( Input.Keys.NUMPAD_8,       CNAction.N );
		defaultBindings.put( Input.Keys.NUMPAD_4,       CNAction.W );
		defaultBindings.put( Input.Keys.NUMPAD_2,       CNAction.S );
		defaultBindings.put( Input.Keys.NUMPAD_6,       CNAction.E );
		defaultBindings.put( Input.Keys.NUMPAD_7,       CNAction.NW );
		defaultBindings.put( Input.Keys.NUMPAD_9,       CNAction.NE );
		defaultBindings.put( Input.Keys.NUMPAD_1,       CNAction.SW );
		defaultBindings.put( Input.Keys.NUMPAD_3,       CNAction.SE );
		defaultBindings.put( Input.Keys.NUMPAD_5,       CNAction.WAIT_OR_PICKUP );
		//diagonais para teclados sem bloco numerico (laptops)
		defaultBindings.put( Input.Keys.HOME,           CNAction.NW );
		defaultBindings.put( Input.Keys.PAGE_UP,        CNAction.NE );
		defaultBindings.put( Input.Keys.END,            CNAction.SW );
		defaultBindings.put( Input.Keys.PAGE_DOWN,      CNAction.SE );

		defaultBindings.put( Input.Keys.F,              CNAction.INVENTORY );
		defaultBindings.put( Input.Keys.I,              CNAction.INVENTORY );
		defaultBindings.put( Input.Keys.NUM_1,          CNAction.QUICKSLOT_1 );
		defaultBindings.put( Input.Keys.NUM_2,          CNAction.QUICKSLOT_2 );
		defaultBindings.put( Input.Keys.NUM_3,          CNAction.QUICKSLOT_3 );
		defaultBindings.put( Input.Keys.NUM_4,          CNAction.QUICKSLOT_4 );
		defaultBindings.put( Input.Keys.NUM_5,          CNAction.QUICKSLOT_5 );
		defaultBindings.put( Input.Keys.NUM_6,          CNAction.QUICKSLOT_6 );

		defaultBindings.put( Input.Keys.F1,             CNAction.BAG_1 );
		defaultBindings.put( Input.Keys.F2,             CNAction.BAG_2 );
		defaultBindings.put( Input.Keys.F3,             CNAction.BAG_3 );
		defaultBindings.put( Input.Keys.F4,             CNAction.BAG_4 );
		defaultBindings.put( Input.Keys.F5,             CNAction.BAG_5 );

		defaultBindings.put( Input.Keys.E,              CNAction.EXAMINE );
		defaultBindings.put( Input.Keys.Z,              CNAction.REST );

		defaultBindings.put( Input.Keys.Q,              CNAction.TAG_ATTACK );
		defaultBindings.put( Input.Keys.G,              CNAction.CURA_RAPIDA );
		defaultBindings.put( Input.Keys.TAB,            CNAction.CYCLE);
		defaultBindings.put( Input.Keys.X,              CNAction.TAG_ACTION );
		defaultBindings.put( Input.Keys.C,              CNAction.TAG_LOOT );
		defaultBindings.put( Input.Keys.ENTER,          CNAction.TAG_LOOT );
		defaultBindings.put( Input.Keys.R,              CNAction.TAG_RESUME );

		defaultBindings.put( Input.Keys.H,              CNAction.HERO_INFO );
		defaultBindings.put( Input.Keys.J,              CNAction.JOURNAL );

		defaultBindings.put( Input.Keys.PLUS,           CNAction.ZOOM_IN );
		defaultBindings.put( Input.Keys.EQUALS,         CNAction.ZOOM_IN );
		defaultBindings.put( Input.Keys.MINUS,          CNAction.ZOOM_OUT );
	}

	public static LinkedHashMap<Integer, GameAction> getDefaults() {
		return new LinkedHashMap<>(defaultBindings);
	}

	private static final LinkedHashMap<Integer, GameAction> defaultControllerBindings = new LinkedHashMap<>();
	static {
		defaultControllerBindings.put( Input.Keys.BUTTON_START,     CNAction.BACK );
		defaultControllerBindings.put( Input.Keys.BUTTON_SELECT,    CNAction.JOURNAL );

		defaultControllerBindings.put( Input.Keys.BUTTON_R2,        CNAction.LEFT_CLICK );
		//build-23: clicar o analogico direito vira cura rapida (o clique continua no R2)
		defaultControllerBindings.put( Input.Keys.BUTTON_THUMBR,    CNAction.CURA_RAPIDA );
		defaultControllerBindings.put( Input.Keys.BUTTON_L2,        CNAction.RIGHT_CLICK );

		defaultControllerBindings.put( Input.Keys.DPAD_UP+1000,     CNAction.TAG_ACTION );
		defaultControllerBindings.put( Input.Keys.DPAD_LEFT+1000,   CNAction.TAG_LOOT );
		defaultControllerBindings.put( Input.Keys.DPAD_DOWN+1000,   CNAction.TAG_RESUME );
		defaultControllerBindings.put( Input.Keys.DPAD_RIGHT+1000,  CNAction.CYCLE );

		defaultControllerBindings.put( Input.Keys.BUTTON_THUMBL,    CNAction.WAIT_OR_PICKUP );

		defaultControllerBindings.put( Input.Keys.BUTTON_R1,        CNAction.ZOOM_IN );
		defaultControllerBindings.put( Input.Keys.BUTTON_L1,        CNAction.ZOOM_OUT );

		defaultControllerBindings.put( Input.Keys.BUTTON_A,         CNAction.TAG_ATTACK );
		defaultControllerBindings.put( Input.Keys.BUTTON_B,         CNAction.EXAMINE );
		defaultControllerBindings.put( Input.Keys.BUTTON_X,         CNAction.QUICKSLOT_SELECTOR );
		defaultControllerBindings.put( Input.Keys.BUTTON_Y,         CNAction.INVENTORY_SELECTOR );
	}

	public static LinkedHashMap<Integer, GameAction> getControllerDefaults() {
		return new LinkedHashMap<>(defaultControllerBindings);
	}

	static {
		//hard bindings for android devices
		KeyBindings.addHardBinding( Input.Keys.BACK, CNAction.BACK );
		KeyBindings.addHardBinding( Input.Keys.MENU, CNAction.INVENTORY );

		//hard bindings for desktop fullscreen toggle
		//not bound to specific game actions, see PixelScene
		//Note that user-entered bindings can override these individually, and that's fine.
		KeyBindings.addHardBinding( Input.Keys.ALT_RIGHT, CNAction.NONE );
		KeyBindings.addHardBinding( Input.Keys.ENTER, CNAction.NONE );
	}

	//we only save/loads keys which differ from the default configuration.
	private static final String BINDINGS_FILE = "keybinds.dat";

	public static void loadBindings(){

		if (!KeyBindings.getAllBindings().isEmpty()){
			return;
		}

		try {
			Bundle b = FileUtils.bundleFromFile(BINDINGS_FILE);

			Bundle firstKeys = b.getBundle("first_keys");
			Bundle secondKeys = b.getBundle("second_keys");
			Bundle thirdKeys = b.getBundle("third_keys");

			LinkedHashMap<Integer, GameAction> defaults = getDefaults();
			LinkedHashMap<Integer, GameAction> merged = new LinkedHashMap<>();

			for (GameAction a : allActions()) {
				if (firstKeys.contains(a.name()) && KeyEvent.isKeyboardKey(firstKeys.getInt(a.name()))) {
					if (firstKeys.getInt(a.name()) == 0){
						continue; //we have no keys assigned to this action, move to the next one
					} else {
						merged.put(firstKeys.getInt(a.name()), a);
						//remove whatever the first default key was for this action, if any
						for (int i : defaults.keySet()) {
							if (defaults.get(i) == a) {
								defaults.remove(i);
								break;
							}
						}
					}
				} else {
					//if we have no custom key here, find the first one from defaults and merge it
					for (int i : defaults.keySet()){
						if (defaults.get(i) == a){
							merged.put(i, defaults.remove(i));
							break;
						}
					}
				}

				if (secondKeys.contains(a.name()) && KeyEvent.isKeyboardKey(secondKeys.getInt(a.name()))) {
					if (secondKeys.getInt(a.name()) == 0){
						continue; //we have no more keys assigned to this action, move to the next one
					} else {
						merged.put(secondKeys.getInt(a.name()), a);
						//remove whatever the second default key was for this action, if any
						for (int i : defaults.keySet()){
							if (defaults.get(i) == a){
								defaults.remove(i);
								break;
							}
						}
					}
				} else {
					//if we have no custom key here, find the next one from defaults and merge it
					for (int i : defaults.keySet()){
						if (defaults.get(i) == a){
							merged.put(i, defaults.remove(i));
							break;
						}
					}
				}

				if (thirdKeys.contains(a.name()) && KeyEvent.isKeyboardKey(thirdKeys.getInt(a.name()))) {
					if (thirdKeys.getInt(a.name()) == 0){
						continue; //we have no more keys assigned to this action, move to the next one
					} else {
						merged.put(thirdKeys.getInt(a.name()), a);
						//remove whatever the third default key was for this action, if any
						for (int i : defaults.keySet()){
							if (defaults.get(i) == a){
								defaults.remove(i);
								break;
							}
						}
					}
				} else {
					//if we have no custom key here, find the next one from defaults and merge it
					for (int i : defaults.keySet()){
						if (defaults.get(i) == a){
							merged.put(i, defaults.remove(i));
							break;
						}
					}
				}

			}

			KeyBindings.setAllBindings(merged);

			defaults = getControllerDefaults();
			merged.clear();

			Bundle firstButtons = b.getBundle("first_keys_controller");
			Bundle secondButtons = b.getBundle("second_keys_controller");
			Bundle thirdButtons = b.getBundle("third_keys_controller");

			for (GameAction a : allActions()) {
				if (firstButtons.contains(a.name()) && ControllerHandler.icControllerKey(firstButtons.getInt(a.name()))) {
					if (firstButtons.getInt(a.name()) == 0){
						continue; //we have no keys assigned to this action, move to the next one
					} else {
						merged.put(firstButtons.getInt(a.name()), a);
						//remove whatever the first default button was for this action, if any
						for (int i : defaults.keySet()) {
							if (defaults.get(i) == a) {
								defaults.remove(i);
								break;
							}
						}
					}
				} else {
					//if we have no custom key here, find the first one from defaults and merge it
					for (int i : defaults.keySet()){
						if (defaults.get(i) == a){
							merged.put(i, defaults.remove(i));
							break;
						}
					}
				}

				if (secondButtons.contains(a.name()) && ControllerHandler.icControllerKey(secondButtons.getInt(a.name()))) {
					if (secondButtons.getInt(a.name()) == 0){
						continue; //we have no more keys assigned to this action, move to the next one
					} else {
						merged.put(secondButtons.getInt(a.name()), a);
						//remove whatever the second default button was for this action, if any
						for (int i : defaults.keySet()) {
							if (defaults.get(i) == a) {
								defaults.remove(i);
								break;
							}
						}
					}
				} else {
					//if we have no custom key here, find the next one from defaults and merge it
					for (int i : defaults.keySet()){
						if (defaults.get(i) == a){
							merged.put(i, defaults.remove(i));
							break;
						}
					}
				}

				if (thirdButtons.contains(a.name()) && ControllerHandler.icControllerKey(thirdButtons.getInt(a.name()))) {
					if (thirdButtons.getInt(a.name()) == 0){
						continue; //we have no more keys assigned to this action, move to the next one
					} else {
						merged.put(thirdButtons.getInt(a.name()), a);
						//remove whatever the third default button was for this action, if any
						for (int i : defaults.keySet()) {
							if (defaults.get(i) == a) {
								defaults.remove(i);
								break;
							}
						}
					}
				} else {
					//if we have no custom key here, find the next one from defaults and merge it
					for (int i : defaults.keySet()){
						if (defaults.get(i) == a){
							merged.put(i, defaults.remove(i));
							break;
						}
					}
				}

			}

			KeyBindings.setAllControllerBindings(merged);

		} catch (Exception e){
			KeyBindings.setAllBindings(getDefaults());
			KeyBindings.setAllControllerBindings(getControllerDefaults());
		}

	}

	public static void saveBindings(){

		Bundle b = new Bundle();

		Bundle firstKeys = new Bundle();
		Bundle secondKeys = new Bundle();
		Bundle thirdKeys = new Bundle();

		for (GameAction a : allActions()){
			int firstCur = 0;
			int secondCur = 0;
			int thirdCur = 0;
			int firstDef = 0;
			int secondDef = 0;
			int thirdDef = 0;

			for (int i : defaultBindings.keySet()){
				if (defaultBindings.get(i) == a){
					if (firstDef == 0) {
						firstDef = i;
					} else if (secondDef == 0) {
						secondDef = i;
					} else {
						thirdDef = i;
					}
				}
			}

			LinkedHashMap<Integer, GameAction> curBindings = KeyBindings.getAllBindings();
			for (int i : curBindings.keySet()){
				if (curBindings.get(i) == a){
					if (firstCur == 0) {
						firstCur = i;
					} else if (secondCur == 0) {
						secondCur = i;
					} else {
						thirdCur = i;
					}
				}
			}

			if (firstCur != firstDef){
				firstKeys.put(a.name(), firstCur);
			}
			if (secondCur != secondDef){
				secondKeys.put(a.name(), secondCur);
			}
			if (thirdCur != thirdDef){
				thirdKeys.put(a.name(), thirdCur);
			}

		}

		b.put("first_keys", firstKeys);
		b.put("second_keys", secondKeys);
		b.put("third_keys", thirdKeys);

		Bundle firstButtons = new Bundle();
		Bundle secondButtons = new Bundle();
		Bundle thirdButtons = new Bundle();

		for (GameAction a : allActions()){
			int firstCur = 0;
			int secondCur = 0;
			int thirdCur = 0;
			int firstDef = 0;
			int secondDef = 0;
			int thirdDef = 0;

			for (int i : defaultControllerBindings.keySet()){
				if (defaultControllerBindings.get(i) == a){
					if (firstDef == 0) {
						firstDef = i;
					} else if (secondDef == 0) {
						secondDef = i;
					} else {
						thirdDef = i;
					}
				}
			}

			LinkedHashMap<Integer, GameAction> curBindings = KeyBindings.getAllControllerBindings();
			for (int i : curBindings.keySet()){
				if (curBindings.get(i) == a){
					if (firstCur == 0) {
						firstCur = i;
					} else if (secondCur == 0) {
						secondCur = i;
					} else {
						thirdCur = i;
					}
				}
			}

			if (firstCur != firstDef){
				firstButtons.put(a.name(), firstCur);
			}
			if (secondCur != secondDef){
				secondButtons.put(a.name(), secondCur);
			}
			if (thirdCur != thirdDef){
				thirdButtons.put(a.name(), thirdCur);
			}

		}

		b.put("first_keys_controller", firstButtons);
		b.put("second_keys_controller", secondButtons);
		b.put("third_keys_controller", thirdButtons);

		try {
			FileUtils.bundleToFile(BINDINGS_FILE, b);
		} catch (IOException e) {
			CrimsonNocturne.reportException(e);
		}

	}

}
