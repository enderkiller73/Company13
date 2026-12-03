package Maps;


import Enemies.BugEnemy;
import Enemies.CaterpillarBoss;
import Enemies.DinosaurEnemy;
import Engine.ImageLoader;
import EnhancedMapTiles.EndLevelBox;
import EnhancedMapTiles.HorizontalMovingPlatform;
import GameObject.Rectangle;
import Level.*;
import NPCs.Walrus;
import Tilesets.GrassLevelsTileset;
import Utils.Direction;
import java.util.ArrayList;


// Represents a test map to be used in a level
public class Level_Six extends Map {


    public Level_Six() {
        super("level_six.txt", new GrassLevelsTileset());
        this.playerStartPosition = getMapTile(1, 13).getLocation();
    }


    @Override
    public ArrayList<Enemy> loadEnemies() {
        ArrayList<Enemy> enemies = new ArrayList<>();
        
        CaterpillarBoss ctBs1 = new CaterpillarBoss(getMapTile(6, 19).getLocation().subtractY(25), Direction.LEFT);
        enemies.add(ctBs1);

        CaterpillarBoss ctBs2 = new CaterpillarBoss(getMapTile(12, 19).getLocation().subtractY(25), Direction.LEFT);
        enemies.add(ctBs2);

        CaterpillarBoss ctBs3 = new CaterpillarBoss(getMapTile(24, 19).getLocation().subtractY(25), Direction.LEFT);
        enemies.add(ctBs3);

        CaterpillarBoss ctBs4 = new CaterpillarBoss(getMapTile(48, 19).getLocation().subtractY(25), Direction.LEFT);
        enemies.add(ctBs4);

        CaterpillarBoss ctBs5 = new CaterpillarBoss(getMapTile(58, 19).getLocation().subtractY(25), Direction.LEFT);
        enemies.add(ctBs5);

         CaterpillarBoss ctBs6 = new CaterpillarBoss(getMapTile(58, 19).getLocation().subtractY(25), Direction.LEFT);
        enemies.add(ctBs6);

        CaterpillarBoss ctBsL = new CaterpillarBoss(getMapTile(104, 19).getLocation().subtractY(25), Direction.LEFT);
        enemies.add(ctBsL);
        // BugEnemy bugEnemy = new BugEnemy(getMapTile(16, 10).getLocation().subtractY(25), Direction.LEFT);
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
//         case "Level_Six":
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