/*
 * Crimson Nocturne
 * Copyright (C) 2026 Crimson Nocturne
 *
 * Este programa e software livre: voce pode redistribui-lo e/ou modifica-lo
 * sob os termos da GNU General Public License, versao 3 ou posterior.
 */

package com.crimsonnocturne.game.windows;

import com.crimsonnocturne.game.CNDicas;
import com.crimsonnocturne.game.CNSettings;
import com.crimsonnocturne.game.Dungeon;
import com.crimsonnocturne.game.items.Item;
import com.crimsonnocturne.game.items.Waterskin;
import com.crimsonnocturne.game.items.Dewdrop;
import com.crimsonnocturne.game.items.armor.LeatherArmor;
import com.crimsonnocturne.game.items.potions.PotionOfHealing;
import com.crimsonnocturne.game.items.potions.PotionOfStrength;
import com.crimsonnocturne.game.items.scrolls.ScrollOfUpgrade;
import com.crimsonnocturne.game.messages.Messages;
import com.crimsonnocturne.game.scenes.GameScene;
import com.crimsonnocturne.game.scenes.PixelScene;
import com.crimsonnocturne.game.sprites.ItemSprite;
import com.crimsonnocturne.game.ui.Icons;
import com.crimsonnocturne.game.ui.RedButton;
import com.crimsonnocturne.game.ui.RenderedTextBlock;
import com.crimsonnocturne.game.ui.Window;
import com.crimsonnocturne.motor.utils.DeviceCompat;

/** build-28: uma dica do tutorial guiado (CNDicas). */
public class WndDica extends Window {

	private static final int GAP = 2;
	private static final int BTN_HEIGHT = 18;

	//dicas que reaproveitam as paginas do Guia do Cacador; * = texto proprio para PC e toque
	private static String guia( String id ){
		switch (id){
			case "mover":       return "mover*";
			case "monstro":     return "atacar*";
			case "identificar": return "identificar";
			case "vasculhar":   return "vasculhar";
			default:            return null;
		}
	}

	private static String n( Class<?> c ){
		return Messages.get(c, "name");
	}

	public static String titulo( String id ){
		String g = guia(id);
		if (g != null) return Messages.get(WndGuiaCacador.class, g.replace("*", "") + "_title");
		return Messages.get(WndDica.class, id + "_title");
	}

	public static String texto( String id ){
		String plataforma = DeviceCompat.isDesktop() ? "_desktop" : "_mobile";
		String g = guia(id);
		if (g != null){
			if (g.endsWith("*")) return Messages.get(WndGuiaCacador.class, g.replace("*", "") + plataforma);
			return Messages.get(WndGuiaCacador.class, g);
		}
		switch (id){
			case "vida":
				int turnos = Dungeon.modoFacil() ? Math.round(10 * Dungeon.REGEN_FACIL) : 10;
				return Messages.get(WndDica.class, "vida" + plataforma, turnos,
						n(PotionOfHealing.class), n(Dewdrop.class), n(Waterskin.class));
			case "vida_baixa":
				return Messages.get(WndDica.class, "vida_baixa" + plataforma, n(PotionOfHealing.class), n(Waterskin.class));
			case "evoluir":
				return Messages.get(WndDica.class, "evoluir", n(ScrollOfUpgrade.class), n(PotionOfStrength.class));
			//build-29: andar 3 (como ficar mais forte) e o mascate (comprar e vender)
			case "forte":
				return Messages.get(WndDica.class, "forte",
						Messages.capitalize(n(ScrollOfUpgrade.class)), Messages.capitalize(n(PotionOfStrength.class)));
			case "mercador":
				return Messages.get(WndDica.class, "mercador", n(PotionOfHealing.class), n(LeatherArmor.class));
			case "inicio": case "nivel": case "escada":
				return Messages.get(WndDica.class, id + plataforma);
			default:
				return Messages.get(WndDica.class, id);
		}
	}

	public WndDica( String id, Item item, boolean leitura ){
		super();
		int width = PixelScene.landscape() ? 200 : 135;

		IconTitle titulo;
		String corpo;
		if (item != null){
			titulo = new IconTitle(new ItemSprite(item), Messages.titleCase(item.name()));
			corpo = Messages.get(WndDica.class, "cat_" + CNDicas.categoria(item)) + "\n\n" + item.desc();
		} else {
			titulo = new IconTitle(Icons.get(Icons.INFO), titulo(id));
			corpo = texto(id);
		}
		titulo.setRect(0, 0, width, 0);
		add(titulo);

		RenderedTextBlock rotulo = PixelScene.renderTextBlock(Messages.get(WndDica.class, "rotulo"), 6);
		rotulo.hardlight(0x999999);

		RenderedTextBlock txt = PixelScene.renderTextBlock(corpo, 6);
		txt.maxWidth(width);
		txt.setPos(0, titulo.bottom() + 2*GAP);
		add(txt);

		float y = txt.bottom() + 2*GAP;
		if (leitura){
			RedButton voltar = new RedButton(Messages.get(WndDica.class, "voltar")){
				@Override
				protected void onClick() {
					hide();
					GameScene.show(new WndDicas());
				}
			};
			voltar.setRect(0, y, width, BTN_HEIGHT);
			add(voltar);
			resize(width, (int)voltar.bottom());
		} else {
			rotulo.setPos(0, y);
			add(rotulo);
			y = rotulo.bottom() + GAP;
			float bw = (width - GAP) / 2f;
			RedButton desligar = new RedButton(Messages.get(WndDica.class, "desligar")){
				@Override
				protected void onClick() {
					CNSettings.dicas(false);
					hide();
				}
			};
			desligar.setRect(0, y, bw, BTN_HEIGHT);
			add(desligar);
			RedButton ok = new RedButton(Messages.get(WndDica.class, "entendi")){
				@Override
				protected void onClick() {
					hide();
				}
			};
			ok.textColor(Window.TITLE_COLOR);
			ok.setRect(desligar.right() + GAP, y, width - desligar.right() - GAP, BTN_HEIGHT);
			add(ok);
			resize(width, (int)ok.bottom());
		}
	}
}
