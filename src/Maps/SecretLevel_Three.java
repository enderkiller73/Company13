package Maps;

import Enemies.BugEnemy;
import Enemies.DinosaurEnemy;
import Engine.ImageLoader;
import EnhancedMapTiles.EndLevelBox;
import EnhancedMapTiles.GnomeCollectable;
import EnhancedMapTiles.HorizontalMovingPlatform;
import GameObject.Rectangle;
import Level.*;
import NPCs.Walrus;
import Tilesets.GrassLevelsTileset;
import Tilesets.SecretTileset;
import Tilesets.SecretTileset2;
import Tilesets.SecretTileset3;
import Utils.Direction;
import java.util.ArrayList;


// Represents a test map to be used in a level
public class SecretLevel_Three extends Map {
    public SecretLevel_Three() {
        super("SecretLevel_Three.txt", new SecretTileset3());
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
        
            GnomeCollectable gnomeCollectable = new GnomeCollectable(getMapTile(196, 16).getLocation());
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

}
