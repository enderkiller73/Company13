package Screens;

import Engine.GraphicsHandler;
import Engine.Key;
import Engine.Keyboard;
import Engine.KeyLocker;
import Engine.Screen;
import Engine.ScreenManager;
import Game.GameState;
import Game.ScreenCoordinator;
import GameObject.GameObject;
import Level.Map;
import Level.Player;
import Level.PlayerListener;
import Level.TileType;
import Maps.*;
import Players.Rose;
import Utils.SpeedrunTimer;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.util.function.Supplier;
import LevelLoader.LinkedList;
import LevelLoader.LinkedList.Node;
import EnhancedMapTiles.GnomeCollectable;

// This class is for when the platformer game is actually being played
public class PlayLevelScreen extends Screen implements PlayerListener {
  private static final int SPAWN_INTRO_FRAMES = 150;
  private static final int SPOTLIGHT_HOLD_FRAMES = 45;
  private static final float SPAWN_START_ZOOM = 2.6f;
  private static final String LEVEL_TITLE_TEXT = "Haunted Hills";
  private static final Font LEVEL_TITLE_FONT = new Font("Georgia", Font.BOLD, 28);
  private static final int LEVEL_TITLE_HOLD_FRAMES = 60;
  private static final int LEVEL_TITLE_FADE_FRAMES = 30;
  private int levelTitleTimer;
  private static final Font SPEEDRUN_FONT = new Font(Font.MONOSPACED, Font.BOLD, 18);
  private final SpeedrunTimer speedrunTimer = new SpeedrunTimer();
  private final KeyLocker speedrunKeyLocker = new KeyLocker();
  private boolean speedrunTimerVisible;
  private int completedCounter = 0;
  private int MAXGNOMES = 3;
  private int gnomesCollected = GnomeCollectable.getGnomeCollectable();

  // Level route: each node holds a recipe that builds a fresh Map
  private LinkedList<Supplier<Map>> levelList;
  private Node<Supplier<Map>> currentNode;
  private Node<Supplier<Map>> bonusReturnNode; // main level to return to after the bonus track
  private boolean bonusRequested; // set by a level (door, pickup) before it completes
  private boolean returnedFromBonus; // stops the bonus from being entered twice
  private int secretLevelsCompleted;
  private boolean finalBonusApplied;
  // Spooky Lights stuff (my commment quality is rapildy degrading)
  private static final float SPOOKY_LIGHT_FOLLOW = 0.07f;
  private float spookyLightX; // world position of the spooky light
  private float spookyLightY;

  private DeathCutsceneScreen deathCutsceneScreen;
  private RankScreen rankScreen;
  protected ScreenCoordinator screenCoordinator;
  protected Map map;
  protected Player player;
  protected int screenTimer;
  protected int currentLevel = 0; // index of the MAIN level; bonus maps don't change it
  protected LevelClearedScreen levelClearedScreen;
  protected LevelLoseScreen levelLoseScreen;
  protected boolean levelCompletedStateChangeStart;
  protected int spawnIntroTimer;
  protected GameObject gameObject;
  protected float scaleX = 1f;
  protected float scaleY = 1f;

  // This enum represents the different states this screen can be in
  private enum PlayLevelScreenState {
    LEVEL_INTRO, RUNNING, LEVEL_COMPLETED, LEVEL_LOSE, DEATH_CUTSCENE, RANK_SCREEN
  }

  private PlayLevelScreenState playLevelScreenState;

  public PlayLevelScreen(ScreenCoordinator screenCoordinator) {
    this.screenCoordinator = screenCoordinator;
  }

  public void initialize() {
    speedrunTimer.reset();
    speedrunTimerVisible = false;
    speedrunKeyLocker.lockKey(Key.T);
    if (gameObject != null) {
      gameObject.setScaleX(scaleX);
      gameObject.setScaleY(scaleY);
    }

    levelList = new LinkedList<>();
    
    levelList.add(TutorialMap::new);
    levelList.add(LevelTwo::new);
    levelList.add(Level_Three::new);
    levelList.add(Level_Four::new);
    levelList.add(Level_Five::new);
    levelList.add(Level_Six::new);
    levelList.add(Level_Seven::new);
    levelList.add(Level_Eight::new);
    levelList.add(Level_Nine::new);
    //levelList.add(Level_Ten::new);
    // Bonus hanging off level two (index 1):
    Node<Supplier<Map>> secret1 = new Node<>(SecretLevel_One::new);
    Node<Supplier<Map>> secret2 = new Node<>(SecretLevel_Two::new);
    Node<Supplier<Map>> secret3 = new Node<>(SecretLevel_Three::new);
    levelList.addBonus(secret1, 0);
    levelList.addBonus(secret2, 3);
    levelList.addBonus(secret3, 4);

    currentNode = levelList.get(0);
    bonusReturnNode = null;
    currentLevel = 0;
    bonusRequested = false;
    returnedFromBonus = false;
    secretLevelsCompleted = 0;
    finalBonusApplied = false;
    loadLevel();
  }

  private void loadLevel() {
    map = createLevelMap();

    player = new Rose(map.getPlayerStartPosition().x, map.getPlayerStartPosition().y, scaleX, scaleY);
    player.setMap(map);
    player.addListener(this);
    map.update(player);
    levelClearedScreen = new LevelClearedScreen();
    levelLoseScreen = new LevelLoseScreen(this);
    rankScreen = null;
    spawnIntroTimer = 0;
    levelTitleTimer = 0;
    levelCompletedStateChangeStart = false;
    playLevelScreenState = PlayLevelScreenState.LEVEL_INTRO;
    screenCoordinator.startLevelMusic(currentLevel);
    spookyLightX = player.getX() + player.getWidth() / 2f;
    spookyLightY = player.getY() + player.getHeight() / 2f;
  }

  // Calls the recipe, so every load gets a brand-new Map (fresh camera, enemies,
  // etc.)
  private Map createLevelMap() {
    return currentNode.data.get();
  }

  // True for every node while travelling along a bonus track.
  private boolean isBonusNode() {
      return currentNode.parent != null;
  }

  private boolean isSecretLevel() {
    return isBonusNode()
        || map instanceof SecretLevel_One
        || map instanceof SecretLevel_Two
        || map instanceof SecretLevel_Three;
  }

  private boolean isLastLevel() {
    return !isBonusNode() && currentNode.next == null;
  }

  // Called by a level (hidden door, collectible, etc.) before it completes
  public void requestBonus() {
    if (currentNode.bonus != null) {
      bonusRequested = true;
    }
  }

  // Decides where to go after a level is cleared
  private void advance() {
    if ((bonusRequested || isBonusNode()) && currentNode.bonus != null) {
            bonusRequested = false;
            currentNode = currentNode.bonus;
            loadLevel();
            return;
        }

        bonusRequested = false;

        while (currentNode.parent != null) {
            currentNode = currentNode.parent;
            returnedFromBonus = true;
        }
    // Normal main-level progression
    if (currentNode.next == null) {
      rankScreen = new RankScreen(
          screenCoordinator,
          this::goBackToMenu,
          speedrunTimer.getElapsedMillis(),
          speedrunTimer.getFormattedTime(),
          secretLevelsCompleted,
          speedrunTimer.getBonusMillis(),
          speedrunTimer.getRawElapsedMillis());
      rankScreen.initialize();
      playLevelScreenState = PlayLevelScreenState.RANK_SCREEN;
    } else {
      currentNode = currentNode.next;
      currentLevel++;
      returnedFromBonus = false;
      loadLevel();
    }
  }

  private void drawSpookyLighting(GraphicsHandler graphicsHandler) {
    int screenWidth = ScreenManager.getScreenWidth();
    int screenHeight = ScreenManager.getScreenHeight();
    float zoom = map.getZoom();
    float lightX = spookyLightX - map.getCamera().getX();
    float lightY = spookyLightY - map.getCamera().getY();
    float focusX = screenWidth / 2f + (lightX - screenWidth / 2f) * zoom;
    float focusY = screenHeight / 2f + (lightY - screenHeight / 2f) * zoom;
    float radius = Math.max(player.getWidth(), player.getHeight()) * 2.5f * 2f * zoom;

    Graphics2D overlay = (Graphics2D) graphicsHandler.getGraphics().create();
    overlay.setPaint(new RadialGradientPaint(
        new Point2D.Float(focusX, focusY),
        Math.max(radius, 1f),
        new float[] { 0f, 0.35f, 1f },
        new Color[] {
            new Color(0, 0, 0, 0),
            new Color(0, 0, 0, 77),
            new Color(0, 0, 0, 220)
        }));
    overlay.fillRect(0, 0, screenWidth, screenHeight);
    overlay.dispose();
  }

  public void update() {
    if (playLevelScreenState == PlayLevelScreenState.DEATH_CUTSCENE) {
      deathCutsceneScreen.update();
      return;
    }
    if (playLevelScreenState == PlayLevelScreenState.RANK_SCREEN) {
      rankScreen.update();
      return;
    }

    // if (map instanceof Level_Nine && playLevelScreenState == PlayLevelScreenState.LEVEL_COMPLETED) {
    //   if (gnomesCollected != MAXGNOMES) {
    //     levelList.remove(Level_Ten::new);
    //   }
    // }
        
    if (Keyboard.isKeyUp(Key.T)) {
      speedrunKeyLocker.unlockKey(Key.T);
    } else if (!speedrunKeyLocker.isKeyLocked(Key.T)) {
      speedrunTimerVisible = !speedrunTimerVisible;
      speedrunKeyLocker.lockKey(Key.T);
    }
    if (currentLevel == 0 && playLevelScreenState == PlayLevelScreenState.RUNNING
        && levelTitleTimer < LEVEL_TITLE_HOLD_FRAMES + LEVEL_TITLE_FADE_FRAMES) {
      levelTitleTimer++;
    }
    switch (playLevelScreenState) {
      case LEVEL_INTRO:
        spawnIntroTimer++;
        if (spawnIntroTimer >= SPAWN_INTRO_FRAMES) {
          playLevelScreenState = PlayLevelScreenState.RUNNING;
          speedrunTimer.start();
        }
        break;
      case RUNNING:
        player.update();
        map.update(player);
        spookyLightX += (player.getX() + player.getWidth() / 2f - spookyLightX) * SPOOKY_LIGHT_FOLLOW;
        spookyLightY += (player.getY() + player.getHeight() / 2f - spookyLightY) * SPOOKY_LIGHT_FOLLOW;
        if (player.getCurrentMapTile().getTileType() == TileType.BONUS) {
          requestBonus();
          player.completeLevel();
        }
        break;
      case LEVEL_COMPLETED:
        if (levelCompletedStateChangeStart) {
          screenTimer = 130;
          levelCompletedStateChangeStart = false;
        } else {
          levelClearedScreen.update();
          screenTimer--;
          if (screenTimer == 0) {
            advance();
          }
        }
        break;
      case LEVEL_LOSE:
        levelLoseScreen.update();
        break;
      case DEATH_CUTSCENE:
        break;
      default:
        break;
    }
  }

  public void draw(GraphicsHandler graphicsHandler) {
    // based on screen state, draw appropriate graphics
    switch (playLevelScreenState) {
      case LEVEL_INTRO:
        drawSpawnIntro(graphicsHandler);
        break;
      case RUNNING:
        graphicsHandler.beginZoom(map.getZoom(), ScreenManager.getScreenWidth() / 2f,
            ScreenManager.getScreenHeight() / 2f);
        map.draw(graphicsHandler);
        player.draw(graphicsHandler);
        graphicsHandler.endZoom();
        if (map.hasSpookyLighting()) {
          drawSpookyLighting(graphicsHandler);
        }
        drawLevelTitle(graphicsHandler);
        break;
      case LEVEL_COMPLETED:
        levelClearedScreen.draw(graphicsHandler);
        break;
      case LEVEL_LOSE:
        levelLoseScreen.draw(graphicsHandler);
        break;
      case DEATH_CUTSCENE:
        deathCutsceneScreen.draw(graphicsHandler);
        return;
      case RANK_SCREEN:
        rankScreen.draw(graphicsHandler);
        return;
    }
    if (speedrunTimerVisible) {
      String text = speedrunTimer.getFormattedTime();
      int textWidth = graphicsHandler.getGraphics().getFontMetrics(SPEEDRUN_FONT).stringWidth(text);
      int x = ScreenManager.getScreenWidth() - textWidth - 20;
      graphicsHandler.drawFilledRectangle(x - 8, 12, textWidth + 16, 30, new Color(0, 0, 0, 180));
      graphicsHandler.drawString(text, x, 34, SPEEDRUN_FONT, Color.WHITE);
    }
  }

  private void drawLevelTitle(GraphicsHandler graphicsHandler) {
    if (currentLevel != 0 || spawnIntroTimer < SPAWN_INTRO_FRAMES
        || levelTitleTimer >= LEVEL_TITLE_HOLD_FRAMES + LEVEL_TITLE_FADE_FRAMES) {
      return;
    }
    float opacity = 1f - Math.max(0, levelTitleTimer - LEVEL_TITLE_HOLD_FRAMES)
        / (float) LEVEL_TITLE_FADE_FRAMES;
    Graphics2D overlay = (Graphics2D) graphicsHandler.getGraphics().create();
    overlay.setComposite(AlphaComposite.SrcOver.derive(opacity));
    overlay.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    overlay.setFont(LEVEL_TITLE_FONT);
    int textWidth = overlay.getFontMetrics().stringWidth(LEVEL_TITLE_TEXT);
    int textX = (ScreenManager.getScreenWidth() - textWidth) / 2;
    int textY = ScreenManager.getScreenHeight() * 2 / 5 + overlay.getFontMetrics().getAscent();
    overlay.setColor(new Color(245, 233, 213));
    overlay.drawString(LEVEL_TITLE_TEXT, textX, textY);
    overlay.dispose();
  }

  private void drawSpawnIntro(GraphicsHandler graphicsHandler) {
    float progress = Math.max(0f, Math.min(1f,
        (spawnIntroTimer - SPOTLIGHT_HOLD_FRAMES) / (float) (SPAWN_INTRO_FRAMES - SPOTLIGHT_HOLD_FRAMES)));
    progress = progress * progress * (3f - 2f * progress);

    float focusX = player.getCalibratedXLocation() + player.getWidth() / 2f;
    float focusY = player.getCalibratedYLocation() + player.getHeight() / 2f;
    float zoom = map.getZoom() * (SPAWN_START_ZOOM - (SPAWN_START_ZOOM - 1f) * progress);

    graphicsHandler.beginZoom(zoom, focusX, focusY);
    map.draw(graphicsHandler);
    player.draw(graphicsHandler);
    graphicsHandler.endZoom();

    int screenWidth = ScreenManager.getScreenWidth();
    int screenHeight = ScreenManager.getScreenHeight();
    float startRadius = Math.max(player.getWidth(), player.getHeight()) * 2.5f;
    float screenRadius = (float) Math.hypot(screenWidth, screenHeight);
    float radius = startRadius + (screenRadius - startRadius) * progress;
    int darkness = Math.round(220f * (1f - progress));

    Graphics2D overlay = (Graphics2D) graphicsHandler.getGraphics().create();
    overlay.setPaint(new RadialGradientPaint(
        new Point2D.Float(focusX, focusY),
        Math.max(radius, 1f),
        new float[] { 0f, 0.35f, 1f },
        new Color[] {
            new Color(0, 0, 0, 0),
            new Color(0, 0, 0, Math.round(darkness * 0.35f)),
            new Color(0, 0, 0, darkness)
        }));
    overlay.fillRect(0, 0, screenWidth, screenHeight);
    overlay.dispose();
  }

  public PlayLevelScreenState getPlayLevelScreenState() {
    return playLevelScreenState;
  }

  public boolean isRunning() {
    return playLevelScreenState == PlayLevelScreenState.RUNNING;
  }

  public void pauseSpeedrunTimer() {
    speedrunTimer.pause();
  }

  public void resumeSpeedrunTimer() {
    speedrunTimer.resume();
  }

  @Override
  public void onLevelCompletionTriggered() {
    if (isLastLevel()) {
      speedrunTimer.finish();
    }
    if ((!isBonusNode() && (currentLevel == 1 || currentLevel == 3)) || isLastLevel()) {
      screenCoordinator.stopLevelMusic();
    }
  }

  @Override
  public void onLevelCompleted() {
    if (playLevelScreenState != PlayLevelScreenState.LEVEL_COMPLETED) {
      if (isSecretLevel()) {
        secretLevelsCompleted++;
        levelClearedScreen.setBonusMessage(
            "Secret Level Bonus: -" + SpeedrunTimer.formatMillis(SpeedrunTimer.SECRET_LEVEL_BONUS_MILLIS));
      }
      if (isLastLevel()) {
        speedrunTimer.finish();
        if (!finalBonusApplied && secretLevelsCompleted > 0) {
          speedrunTimer.applyBonusMillis(secretLevelsCompleted * SpeedrunTimer.SECRET_LEVEL_BONUS_MILLIS);
          finalBonusApplied = true;
        }
        levelClearedScreen.setSpeedrunTime(speedrunTimer.getFormattedTime());
        if (speedrunTimer.getBonusMillis() > 0) {
          levelClearedScreen.setBonusMessage(
              "Secret Bonus: -" + SpeedrunTimer.formatMillis(speedrunTimer.getBonusMillis()));
        }
        screenCoordinator.startVictoryMusic();
      }
      playLevelScreenState = PlayLevelScreenState.LEVEL_COMPLETED;
      levelCompletedStateChangeStart = true;
    }
  }

  public void onDeath() {
    if (playLevelScreenState != PlayLevelScreenState.RUNNING) {
      return;
    }
    int randomthingyfrfr = (int) (Math.random() * 100) + 1;
    System.out.print(randomthingyfrfr);
    if (randomthingyfrfr == 100) {
      speedrunTimer.finish();
      playLevelScreenState = PlayLevelScreenState.DEATH_CUTSCENE;
      deathCutsceneScreen = new DeathCutsceneScreen(screenCoordinator, this::goBackToMenu);
      deathCutsceneScreen.initialize();
    } else {
      playLevelScreenState = PlayLevelScreenState.LEVEL_LOSE;
    }
  }

  public void resetLevel() {
    loadLevel();
  }

  public void goBackToMenu() {
    if (deathCutsceneScreen != null) {
      deathCutsceneScreen.close();
    }
    if (rankScreen != null) {
      rankScreen.close();
    }
    speedrunTimer.finish();
    screenCoordinator.stopVictoryMusic();
    screenCoordinator.setGameState(GameState.MENU);
  }

}
