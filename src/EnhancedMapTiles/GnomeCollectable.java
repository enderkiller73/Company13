package EnhancedMapTiles;

import Builders.FrameBuilder;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.SpriteSheet;
import Level.EnhancedMapTile;
import Level.Player;
import Level.TileType;
import Utils.Point;

import java.util.HashMap;

// This class is for the end level gold box tile
// when the player touches it, it will tell the player that the level has been completed
public class GnomeCollectable extends EnhancedMapTile {
    public static int gnomesCollected = 0;
    public int timer = -1;
    private boolean isIntersecting = false;

    public GnomeCollectable(Point location) {
        super(location.x, location.y, new SpriteSheet(ImageLoader.load("gnomeCollectable.png"), 63, 63), TileType.PASSABLE);
    }

    @Override
    public void update(Player player) {
        super.update(player);
        if (intersects(player)) {
            player.completeLevel();
            isIntersecting = true;
            timer = 10;
        }
        else {
            isIntersecting = false;
        }
        if (timer > 0) {
            for (int i = 0; timer > i; i++) {
                timer --;
            }
        }
        else if (timer == 0) {
            gnomesCollected ++;
            timer = -1;
        }
    }

    public static int getGnomeCollectable () {
        return gnomesCollected;
    }


    @Override
    public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        return new HashMap<String, Frame[]>() {{
            put("DEFAULT", new Frame[] {
                new FrameBuilder(spriteSheet.getSprite(0, 0), 40)
                        .withScale(1)
                        .withBounds(18, 1, 36, 63)
                        .build(),
                // new FrameBuilder(spriteSheet.getSprite(0, 1), 40)
                //         .withScale(3)
                //         .withBounds(1, 1, 14, 14)
                //         .build(),
                // new FrameBuilder(spriteSheet.getSprite(0, 2), 40)
                //         .withScale(3)
                //         .withBounds(1, 1, 14, 14)
                //         .build()
            });
        }};
    }
}