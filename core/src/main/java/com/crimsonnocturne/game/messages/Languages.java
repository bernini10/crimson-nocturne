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

package com.crimsonnocturne.game.messages;

import java.util.Locale;

public enum Languages {
	ENGLISH("english",      "en", Status.O_COMPLETE, null, null),
	CHI_SMPL("简体中文",     "zh", Status.__UNREVIEW, null, null),
	KOREAN("한국어",         "ko", Status.__UNREVIEW, null, null),
	RUSSIAN("русский",      "ru", Status.__UNREVIEW, null, null),
	SPANISH("español",      "es", Status.__UNREVIEW, null, null),
	PORTUGUESE("português", "pt", Status.O_COMPLETE, null, null),
	FRENCH("français",      "fr", Status.__UNREVIEW, null, null),
	GERMAN("deutsch",       "de", Status.__UNREVIEW, null, null),
	CHI_TRAD("繁體中文","zh-hant", Status.__UNREVIEW, null, null),
	JAPANESE("日本語",       "ja", Status.__UNREVIEW, null, null),
	POLISH("polski",        "pl", Status.__UNREVIEW, null, null),
	ITALIAN("italiano",     "it", Status.__UNREVIEW, null, null),
	TURKISH("türkçe",       "tr", Status.__UNREVIEW, null, null),
	VIETNAMESE("tiếng việt","vi", Status.O_COMPLETE, null, null),
	UKRANIAN("українська",  "uk", Status.X_UNFINISH, null, null),
	INDONESIAN("indonesia", "in", Status.__UNREVIEW, null, null),
	ARABIC("العربية",       "ar", Status.__UNREVIEW, null, null),
	CZECH("čeština",        "cs", Status.__UNREVIEW, null, null),
	DUTCH("nederlands",     "nl", Status.O_COMPLETE, null, null),
	SWEDISH("svenska",      "sv", Status.__UNREVIEW, null, null),
	HUNGARIAN("magyar",     "hu", Status.O_COMPLETE, null, null),
	//FINNISH("suomi",      "fi", Status.X_UNFIN, null, null ),
	GREEK("ελληνικά",       "el", Status.X_UNFINISH, null, null),
	BELARUSIAN("беларуская","be", Status.X_UNFINISH, null, null),
	//CATALAN("català",     "ca", Status.X_UNFIN, null, null)
	//GALICIAN("galego",    "gl", Status.X_UNFIN, null, null),
	//BASQUE("euskara",     "eu", Status.X_UNFIN, null, null),
	ESPERANTO("esperanto",  "eo", Status.O_COMPLETE, null, null);

	public enum Status{
		//below 80% translated languages are not added or removed
		X_UNFINISH, //unfinished, ~80-99% translated
		__UNREVIEW, //unreviewed, but 100% translated
		O_COMPLETE, //complete, 100% reviewed
	}

	private String name;
	private String code;
	private Status status;
	private String[] reviewers;
	private String[] translators;

	Languages(String name, String code, Status status, String[] reviewers, String[] translators){
		this.name = name;
		this.code = code;
		this.status = status;
		this.reviewers = reviewers;
		this.translators = translators;
	}

	public String nativeName(){
		return name;
	}

	public String code(){
		return code;
	}

	public Status status(){
		return status;
	}

	public String[] reviewers() {
		if (reviewers == null) return null;
		else return reviewers.clone();
	}

	public String[] translators() {
		if (translators == null) return null;
		else return translators.clone();
	}

	public static Languages matchLocale(Locale locale){
		//special case for chinese traditional, which matches more specifically than other languages
		if (isLangSupported(CHI_TRAD) && locale.getLanguage().equals("zh") && locale.toString().contains("Hant")){
			return Languages.CHI_TRAD;
		}
		return matchCode(locale.getLanguage());
	}

	public static Languages matchCode(String code){
		for (Languages lang : Languages.values()){
			if (isLangSupported(lang) && lang.code().equals(code)) {
				return lang;
			}
		}
		return ENGLISH;
	}

	public static boolean requiresSmoothFont(Languages lang){
		return lang == Languages.CHI_SMPL || lang == Languages.CHI_TRAD
				|| lang == Languages.KOREAN || lang == Languages.JAPANESE || lang == ARABIC;
	}

	//Crimson Nocturne: the languages we ship. English and Portuguese were written and
	//reviewed for the game; the others were translated from the final English (tools/idiomas_cn.py) and still await
	//a native review, so they are marked as unreviewed.
	private static final java.util.EnumSet<Languages> SUPPORTED = java.util.EnumSet.of(
			ENGLISH, PORTUGUESE, CHI_SMPL, CHI_TRAD, JAPANESE, KOREAN,
			GERMAN, SPANISH, FRENCH, ITALIAN, POLISH, RUSSIAN, TURKISH);

	public static boolean isLangSupported(Languages lang){
		return SUPPORTED.contains(lang);
	}

}
