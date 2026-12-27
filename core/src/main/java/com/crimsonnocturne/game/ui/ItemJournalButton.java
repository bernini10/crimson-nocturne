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

package com.crimsonnocturne.game.ui;

import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.items.EquipableItem;
import com.crimsonnocturne.game.items.Item;
import com.crimsonnocturne.game.items.trinkets.Trinket;
import com.crimsonnocturne.game.items.wands.Wand;
import com.crimsonnocturne.game.journal.Notes;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.scenes.GameScene;
import com.crimsonnocturne.game.windows.WndInfoItem;
import com.crimsonnocturne.game.windows.WndTextInput;
import com.crimsonnocturne.game.windows.WndTitledMessage;
import com.crimsonnocturne.game.windows.WndUseItem;

public class ItemJournalButton extends IconButton {

	Item item;
	Window parentWnd;

	public ItemJournalButton(Item item, Window parentWnd){
		super(Icons.JOURNAL.get());
		this.item = item;
		this.parentWnd = parentWnd;
		width = 16;
		height = 16;
	}

	@Override
	protected void onClick() {

		customNote();

	}

	private void customNote(){
		Notes.CustomRecord note = null;
		if (item instanceof EquipableItem || item instanceof Wand || item instanceof Trinket){
			note = Notes.findCustomRecord(item.customNoteID);
		} else {
			note = Notes.findCustomRecord(item.getClass());
		}
		if (note == null){
			if (Notes.getRecords(Notes.CustomRecord.class).size() >= Notes.customRecordLimit()){
				GameScene.show(new WndTitledMessage(Icons.INFO.get(),
						Messages.get(CustomNoteButton.class, "limit_title"),
						Messages.get(CustomNoteButton.class, "limit_text")));
			} else {

				if (item instanceof EquipableItem || item instanceof Wand || item instanceof Trinket) {
					note = new Notes.CustomRecord(item, "", "");
					note.assignID();
					item.customNoteID = note.ID();
				} else {
					note = new Notes.CustomRecord(item.getClass(), "", "");
					note.assignID();
				}

				String title;
				if (Dungeon.hero != null && Dungeon.hero.belongings.contains(item)){
					title = Messages.get(CustomNoteButton.class, "new_inv");
				} else {
					title = Messages.get(CustomNoteButton.class, "new_type");
				}

				addNote(parentWnd, note, title,
						Messages.get(CustomNoteButton.class, "new_item_title", Messages.titleCase(item.name())));
			}
		} else {
			GameScene.show(new CustomNoteButton.CustomNoteWindow(note, parentWnd));
		}
	}

	private static void addNote(Window parentWindow, Notes.CustomRecord note, String promptTitle, String prompttext){
		GameScene.show(new WndTextInput(promptTitle,
				prompttext,
				"",
				50,
				false,
				Messages.get(CustomNoteButton.CustomNoteWindow.class, "confirm"),
				Messages.get(CustomNoteButton.CustomNoteWindow.class, "cancel")){
			@Override
			public void onSelect(boolean positive, String text) {
				if (positive && !text.isEmpty()){
					Notes.add(note);
					note.editText(text, "");
					if (parentWindow != null) {
						parentWindow.hide();
					}

					hide();
					if (parentWindow instanceof WndUseItem){
						GameScene.show(new WndUseItem(((WndUseItem) parentWindow).owner, ((WndUseItem) parentWindow).item));
					} else if (parentWindow instanceof WndInfoItem){
						GameScene.show(new WndInfoItem(((WndInfoItem) parentWindow).item));
					}
				}
			}
		});
	}
}
