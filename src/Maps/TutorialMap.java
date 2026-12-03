package Maps;

import Level.*;
import NPCs.BugEatingGuy;
import NPCs.WarningSign;
import Tilesets.GrassLevelsTileset;
import Utils.Direction;
import EnhancedMapTiles.*;
import GameObject.Rectangle;
import Engine.ImageLoader;

import java.util.ArrayList;

import Enemies.*;

// Represents a test map to be used in a level
public class TutorialMap extends Map {

    public TutorialMap() {
        super("tutorial_map.txt", new GrassLevelsTileset());
        this.playerStartPosition = getMapTile(1, 16).getLocation();
    }
    @Override
    public ArrayList<Enemy> loadEnemies() {
         ArrayList<Enemy> enemies = new ArrayList<>();
        // FakeRose fakeRose = new FakeRose(getMapTile(40, 15).getLocation().subtractY(25), Direction.LEFT);
        // enemies.add(fakeRose);

        // EvilFlower evFl = new EvilFlower(getMapTile(6, 12).getLocation().subtractY(25), Direction.LEFT);
        // enemies.add(evFl);

        // BuddingFlower bf = new BuddingFlower(getMapTile(6, 15).getLocation().addY(2), getMapTile(22, 1).getLocation().addY(2), Direction.RIGHT);
        // enemies.add(bf);

        // SporeFlower spFl = new SporeFlower(getMapTile(6, 12).getLocation().subtractY(25), Direction.LEFT);
        // enemies.add(spFl);

        // CaterpillarBoss ctBs = new CaterpillarBoss(getMapTile(6, 12).getLocation().subtractY(25), Direction.LEFT);
        // enemies.add(ctBs);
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

                // // enhancedMapTiles.add(new EndLevelBox(getMapTile(49, 10).getLocation()));

                // GnomeCollectable gnomeCollectable = new GnomeCollectable(getMapTile(6, 15).getLocation());
                // enhancedMapTiles.add(gnomeCollectable);

            return enhancedMapTiles;
    }

    @Override
    public ArrayList<NPC> loadNPCs() {
        ArrayList<NPC> npcs = new ArrayList<>();

        WarningSign Signg = new WarningSign(getMapTile(53, 10).getLocation().subtractY(14));
        npcs.add(Signg);

        return npcs;
    }
}