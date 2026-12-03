# SER225 Platformer Game

## What is this?
This is a game created for Quinnipiac's SER225 Agile Development class.
Students will be paired up in teams for an entire semester, and will utilize agile development to work further on this game.
This usually involves adding features and fixing bugs (I'm sure there are bugs...)

## How to run this project?
You can clone this repo and run it with Java (minimum version 8). I recommend using a tool such as Visual Studio Code or IntelliJ to run the game.

The main method for the game is in the `Game` package > `Game.java` file. The game opens with "Company 13 Presents," followed by the ASCII "Powered By The Engine Of All Time" screen while the "2012 New Valve Intro" WAV plays. After the music finishes, the game transitions to the main menu. Press Space to skip the intro.<br>
The main method for the map editor is in the `MapEditor` package > `MapEditor.java` file.

## Playing music
Put `.wav` files in the `Music` folder and create a `MusicPlayer` with the file name. For example:

```java
MusicPlayer music = new MusicPlayer("level.wav");
music.play(true); // loop continuously
music.pause();
music.resume();
music.setVolume(0.5f); // range: 0.0 to 1.0
music.stop();
music.close();
```

The constructor can throw `IOException`, `UnsupportedAudioFileException`, and `LineUnavailableException` if the file cannot be loaded or audio is unavailable.

## Adjusting game audio
Choose **VOLUME SETTINGS** from the main menu to adjust music and sound-effect volume independently. Use **W/S** to choose a slider, **A/D** to change its volume, and **Space** or **Escape** to return to the menu.

## Speedrun timer
The speedrun timer is hidden by default; press **T** during play to show or hide it. Timing starts when you gain control in the first level, includes retries and transitions between levels, excludes the pause menu, and stops when you reach the final goal. The final time appears on the last level-cleared screen. Starting a new game resets the timer.

## Death sequence
Each death has a 50% chance to show the death image and play the full special sound clip before returning to the main menu. This sequence cannot be skipped or paused; muting sound does not shorten it. Otherwise, the normal retry screen appears.

## Documentation
This project includes a GitHub pages website in the `docs` folder where the documentation resides.<br>
It can be accessed at [https://a-r-t.github.io/SER-225-Game-Platformer/](https://a-r-t.github.io/SER-225-Game-Platformer/).

Changes to content in the `docs` folder will not show up on the website unless they are pushed to the `master` branch.

## Credits
**Alex Thimineur**: Programmed the initial game and engine.

**Kenneth Pappert**: Programmed the enemies, float, some levels, and made the art.
**Michael Marino**: Programmed the dash, music, and Speedrun Timer.
**Robert Yawson**: Programmed the platforms and movement, along with many other back-end tasks.
**William Merwin**: Worked on some maps along with concepts for the game.
