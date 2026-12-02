package Maps;


import Enemies.BugEnemy;
import Enemies.DinosaurEnemy;
import EnhancedMapTiles.EndLevelBox;
import EnhancedMapTiles.HorizontalMovingPlatform;
import GameObject.Rectangle;
import Level.*;
import NPCs.Walrus;
import Tilesets.GrassLevelsTileset;
import Tilesets.SecretTileset;
import Utils.Direction;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import java.io.IOException;
import java.util.ArrayList;
import Engine.*;
import SpriteFont.SpriteFont;
import java.awt.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

import EnhancedMapTiles.GnomeCollectable;


// Represents a test map to be used in a level
public class SecretLevel_One extends Map {
    private BufferedImage image;

    public SecretLevel_One() {
        try {
            image = ImageIO.read(new File(Config.RESOURCES_PATH, "SecretLevelBG.jpg"));
        } catch (IOException e) {
            System.err.println("Unable to load death cutscene image: " + e.getMessage());
        }
        super("SecretLevel_One.txt", new SecretTileset());
        this.playerStartPosition = getMapTile(1, 17).getLocation();
    }


    @Override
    public ArrayList<Enemy> loadEnemies() {
        ArrayList<Enemy> enemies = new ArrayList<>();


        // BugEnemy bugEnemy = new BugEnemy(getMapTile(6, 10).getLocation().subtractY(25), Direction.LEFT);
        // enemies.add(bugEnemy);


        // DinosaurEnemy dinosaurEnemy = new DinosaurEnemy(getMapTile(19, 1).getLocation().addY(2), getMapTile(22, 1).getLocation().addY(2), Direction.RIGHT);
        // enemies.add(dinosaurEnemy);


        return enemies;
    }


    @Override
    public ArrayList<EnhancedMapTile> loadEnhancedMapTiles() {
        ArrayList<EnhancedMapTile> enhancedMapTiles = new ArrayList<>();


        // HorizontalMovingPlatform hmp = new HorizontalMovingPlatform(
        //         ImageLoader.load("GreenPlatform.png"),
        //         getMapTile(24, 6).getLocation(),
        //         getMapTile(27, 6).getLocation(),
        //         TileType.JUMP_THROUGH_PLATFORM,
        //         3,
        //         new Rectangle(0, 6,16,4),
        //         Direction.RIGHT
        // );
        // enhancedMapTiles.add(hmp);


        // EndLevelBox endLevelBox = new EndLevelBox(getMapTile(32, 7).getLocation());
        // enhancedMapTiles.add(endLevelBox);

        GnomeCollectable gnomeCollectable = new GnomeCollectable(getMapTile(96, 16).getLocation());
        enhancedMapTiles.add(gnomeCollectable);


        return enhancedMapTiles;
    }


    @Override
    //
    public ArrayList<NPC> loadNPCs() {
        ArrayList<NPC> npcs = new ArrayList<>();


        // Walrus walrus = new Walrus(getMapTile(30, 10).getLocation().subtractY(13));
        // npcs.add(walrus);


        return npcs;
    }


// public static Map getMapByName(String mapName) {
//     switch(mapName) {
//         case "Level_Four":
//             return new TestMap();
//         case "TitleScreen":
//             return new TitleScreenMap();
//         case "MyMap":
//             return new MyMap();
//         default:
//             throw new RuntimeException("Unrecognized map name");
//     }
// }

    // public void draw(GraphicsHandler graphicsHandler) {
    //     int screenWidth = ScreenManager.getScreenWidth();
    //     int screenHeight = ScreenManager.getScreenHeight();
    //     graphicsHandler.drawFilledRectangle(0, 0, ScreenManager.getScreenWidth(), ScreenManager.getScreenHeight(), Color.black);
    //     if (image != null) {
    //         double scale = Math.min(screenWidth / (double) image.getWidth(), screenHeight / (double) image.getHeight());
    //         int width = (int) Math.round(image.getWidth() * scale);
    //         int height = (int) Math.round(image.getHeight() * scale);
    //         graphicsHandler.drawImage(image, (screenWidth - width) / 2, (screenHeight - height) / 2, width, height);
    //     }
    // }
}