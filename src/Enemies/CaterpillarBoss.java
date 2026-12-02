package Enemies;

import Builders.FrameBuilder;
import Enemies.DinosaurEnemy.DinosaurState;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.ImageEffect;
import GameObject.SpriteSheet;
import Level.Enemy;
import Level.MapEntity;
import Level.Player;
import Level.PlayerState;
import Utils.AirGroundState;
import Utils.Direction;
import Utils.Point;

import java.util.HashMap;
import java.util.Random;

// This class is for the black bug enemy

public class CaterpillarBoss extends Enemy {
    private float gravity = .5f;
    private float fallAmount = 1.0f;
    private float movementSpeed = 2f;
    private int walkingTime;
    private int idleTime;
    private int sproutTime = 20;
    private int coinFlip;
    private Direction startFacingDirection;
    private Direction facingDirection;
    private AirGroundState airGroundState;
    private Random rand = new Random();
    protected Point startLocation;
    protected Point endLocation;
    private int shootTimer;
    private int shootWaitTimer;
    private SpikeState spikeState;
    private SpikeState prevSpikeState;

    public CaterpillarBoss(Point startLocation, Point endLocation, Direction facingDirection) {
        super(startLocation.x, startLocation.y, new SpriteSheet(ImageLoader.load("BuddingFlower.png"), 63, 63), "WALK_RIGHT");
        this.startLocation = startLocation;
        this.endLocation = endLocation;
        this.startFacingDirection = facingDirection;
        this.initialize();
    }

    @Override
   public void initialize() {
        super.initialize();
        facingDirection = startFacingDirection;
        if (facingDirection == Direction.RIGHT) {
            currentAnimationName = "WALK_RIGHT";
        } else if (facingDirection == Direction.LEFT) {
            currentAnimationName = "WALK_LEFT";
        }
        airGroundState = AirGroundState.GROUND;

        spikeState = SpikeState.IDLE;
        prevSpikeState = spikeState;
        facingDirection = startFacingDirection;
        currentAnimationName = "IDLE";
    
        airGroundState = AirGroundState.GROUND;

        // every certain number of frames, the fireball will be shot out
        shootWaitTimer = 60;
    }

    @Override
    public void update(Player player) {
        float moveAmountX = 0;
        float moveAmountY = 0;

        // add gravity (if in air, this will cause bug to fall)
        moveAmountY += gravity;

        // if on ground, walk forward based on facing direction
        if (airGroundState == AirGroundState.GROUND) {
            if (facingDirection == Direction.RIGHT) {
                moveAmountX += movementSpeed;
            } else {
                moveAmountX -= movementSpeed;
            }
        }

        

        moveAmountY += gravity;

        moveXHandleCollision(moveAmountX);
        moveYHandleCollision(moveAmountY);

        if (shootWaitTimer == 0 && spikeState != SpikeState.SHOOT) {
            spikeState = SpikeState.SHOOT;
        }
        else {
            shootWaitTimer--;
        }

        currentAnimationName = "IDLE";
            if (prevSpikeState == SpikeState.IDLE) {
                if (shootTimer != 65) {
                    shootTimer = 65;
                }
                currentAnimationName = "IDLE";
            } else if (shootTimer == 0) {
                currentAnimationName = "SPORE_SHOOT";
                spikeState = SpikeState.SHOOT;
            }
            else {
                shootTimer--;
            }

        // this is for actually having the dinosaur spit out the fireball
        if (spikeState == SpikeState.SHOOT) {
            // define where fireball will spawn on map (x location) relative to dinosaur enemy's location
            // and define its movement speed
            int sporeY;
            float movementSpeed;
            currentAnimationName = "SPORE_SHOOT";
            
            sporeY = Math.round(getY()) + getHeight() - 72;
            movementSpeed = -3f;
            

            // define where fireball will spawn on the map (y location) relative to dinosaur enemy's location
            int sporeX = Math.round(getX() + 32);

            SporeCloud sporeCloud = new SporeCloud(new Point(sporeX, sporeY), movementSpeed, 120);


            map.addEnemy(sporeCloud);

            spikeState = SpikeState.IDLE;

            shootWaitTimer = 240;
        }

        super.update(player);
    }

    @Override
    public void onEndCollisionCheckX(boolean hasCollided, Direction direction,  MapEntity entityCollidedWith) {
        // if bug has collided into something while walking forward,
        // it turns around (changes facing direction)
        if (hasCollided) {
            if (direction == Direction.RIGHT) {
                facingDirection = Direction.LEFT;
                currentAnimationName = "WALK_LEFT";
            } else {
                facingDirection = Direction.RIGHT;
                currentAnimationName = "WALK_RIGHT";
            }
        }
    }

    @Override
    public void onEndCollisionCheckY(boolean hasCollided, Direction direction, MapEntity entityCollidedWith) {
        // if bug is colliding with the ground, change its air ground state to GROUND
        // if it is not colliding with the ground, it means that it's currently in the air, so its air ground state is changed to AIR
        if (direction == Direction.DOWN) {
            if (hasCollided) {
                airGroundState = AirGroundState.GROUND;
            } else {
                airGroundState = AirGroundState.AIR;
            }
        }
    }
     public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        return new HashMap<String, Frame[]>() {{
            put("IDLE_RIGHT", new Frame[] {
                    new FrameBuilder(spriteSheet.getSprite(0, 0), 12)
                            .withScale(1)
                            .withBounds(7, 25, 56, 35)
                            .build(),
            new FrameBuilder(spriteSheet.getSprite(0, 1), 12)
                            .withScale(1)
                            .withBounds(7, 25, 56, 35)
                            .build()
            });

            put("IDLE_LEFT", new Frame[] {
                    new FrameBuilder(spriteSheet.getSprite(0, 0), 12)
                            .withScale(1)
                            .withBounds(7, 25, 56, 35)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build(),
            new FrameBuilder(spriteSheet.getSprite(0, 1), 12)
                            .withScale(1)
                            .withBounds(7, 25, 56, 35)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build()
            });

            put("SPORE_SHOOT", new Frame[] {
                    new FrameBuilder(spriteSheet.getSprite(1, 0), 20)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(1, 1), 30)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(1, 2), 20)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .build()
            });
        }};
    }

    public enum SpikeState {
        IDLE, SHOOT_WAIT, SHOOT
    }
}