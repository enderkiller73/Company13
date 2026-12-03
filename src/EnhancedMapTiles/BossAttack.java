package EnhancedMapTiles;

import Builders.FrameBuilder;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.SpriteSheet;
import Level.Enemy;
import Level.MapEntity;
import Level.MapEntityStatus;
import Level.MapTile;
import Level.Player;
import Level.TileType;
import Utils.Direction;
import Utils.Point;
import java.lang.Thread;

import java.util.HashMap;
import java.util.Map;

// This class is for the fireball enemy that the DinosaurEnemy class shoots out
// it will travel in a straight line (x axis) for a set time before disappearing
// it will disappear early if it collides with a solid map tile
public class BossAttack extends Enemy {
    private float movementSpeed;
    private int existenceFrames;

    public BossAttack(Point location, float movementSpeed, int existenceFrames) {
        super(location.x, location.y, new SpriteSheet(ImageLoader.load("spineProj.png"), 31, 31), "DEFAULT");
        this.movementSpeed = movementSpeed;

        // how long the fireball will exist for before disappearing
        this.existenceFrames = existenceFrames;

        initialize();
    }

    @Override
    public void update(Player player) {
        // if timer is up, set map entity status to REMOVED
        // the camera class will see this next frame and remove it permanently from the map
        if (existenceFrames == 0) {
            this.mapEntityStatus = MapEntityStatus.REMOVED;
        } else {
            // move fireball forward
            moveYHandleCollision(movementSpeed);
            super.update(player);
        }
        existenceFrames--;
    }

    @Override
    public void onEndCollisionCheckY(boolean hasCollided, Direction direction, MapEntity entityCollidedWith) {
        // if fireball collides with anything solid on the x axis, it is removed
        TileType savedTileType; 
        int frameLimit = 20;
        int i;
        if (hasCollided) {
            if (entityCollidedWith != null && entityCollidedWith instanceof MapTile) {
                // if (((MapTile)entityCollidedWith).getTileType() == TileType.NOT_PASSABLE) {
                //     savedTileType = ((MapTile)entityCollidedWith).getTileType();
                //     for (i = 0; i < 22; i++) {
                //         ((MapTile)entityCollidedWith).setTileType(TileType.PASSABLE);
                //         if (frameLimit == i) {

                //             ((MapTile)entityCollidedWith).setTileType(savedTileType);
                //             System.out.println("it works fn");
                //         } 
                //     }
                //     // ((MapTile)entityCollidedWith).setTileType(savedTileType);
                //     // System.out.println("it works fn");
                // }
                moveY(movementSpeed);
            }
        }
    }

    @Override
    public void touchedPlayer(Player player) {
        // if fireball touches player, it disappears
        super.touchedPlayer(player);
        this.mapEntityStatus = MapEntityStatus.REMOVED;
    }

    @Override
    public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        return new HashMap<String, Frame[]>() {{
            put("DEFAULT", new Frame[]{
                    new FrameBuilder(spriteSheet.getSprite(0, 0))
                            .withScale(1)
                            .withBounds(4, 4, 24, 28)
                            .build(),
            });
        }};
    }
}