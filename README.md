# Crimson Nocturne

A gothic roguelike beneath a cursed cathedral town. Six hunters, five cursed regions and their lords, turn-based and different every run. Guided tips for new players and a gentler easy mode.

Um roguelike gótico sob uma cidade-catedral amaldiçoada. Seis caçadores, cinco regiões amaldiçoadas e seus senhores, por turnos e diferente a cada partida. Dicas guiadas para quem está começando e um modo fácil mais brando.

## Build

Requires JDK 17; Android also needs the Android SDK.

- PC: `./gradlew desktop:release` → `desktop/build/libs/`
- Android: `./gradlew android:assembleDebug` → `android/build/outputs/apk/debug/`
- Edition: `-PcnEdicao=teste|venda|demo` (default `teste`, which opens every hunter and challenge from the start).

## Not included / Fora deste repositório

These parts of the released game are not in this repository, because their licenses do not allow redistribution or because they are sold separately:

- The music tracks. Without them the game is silent where music would play.
- The released sound pack and the hunters' and lords' voices. Without them the game uses the free sound effects in `core/src/main/assets/sounds` and has no voices.
- Optional extra content sold separately.

The PC and Android builds pick up a private pack from `../crimson-dados-sons/assets` only if that folder exists; it is not needed to build or run.

## License

Crimson Nocturne is free software under the GNU GPL v3 (`LICENSE.txt`). It is built on the open source code of Shattered Pixel Dungeon (Evan Debenham, GPLv3), which is based on Pixel Dungeon (Watabou, GPLv3), with libGDX ports by Edu Garcia and Kevin MacMartin. The original copyright notices are kept in the source files, as the GPL requires.

- Sound effects in `core/src/main/assets/sounds`: GPLv3, from Shattered Pixel Dungeon, with freesound.org samples credited in the game's About screen.
- Pixelify Sans font: SIL Open Font License (`core/src/main/assets/fonts/OFL_PixelifySans.txt`).

Copyright (c) 2026 bernini10.

Contact / Contato: crimsonnocturne@proton.me
