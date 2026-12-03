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
    private float movementSpeed = 4f;
    private int walkingTime;
    private int idleTime;
    private int sproutTime = 20;
    private int coinFlip;
    private Direction startFacingDirection;
    private Direction facingDirection;
    private AirGroundState airGroundState;
    private Random rand = new Random();
    protected Point location;
    private int shootTimer;
    private int shootWaitTimer;
    private SpikeState spikeState;
    private SpikeState prevSpikeState;

    public CaterpillarBoss(Point location, Direction facingDirection) {
        super(location.x, location.y, new SpriteSheet(ImageLoader.load("Caterpillar.png"), 63, 63), "IDLE_RIGHT");
        this.location = location;
        this.startFacingDirection = facingDirection;
        this.initialize();
    }

    @Override
   public void initialize() {
        super.initialize();
        facingDirection = startFacingDirection;

        if (facingDirection == Direction.RIGHT) {
            spikeState = SpikeState.IDLE;
            currentAnimationName = "IDLE_RIGHT";
        } else if (facingDirection == Direction.LEFT) {
            spikeState = SpikeState.IDLE;
            currentAnimationName = "IDLE_LEFT";
        } 
        
        airGroundState = AirGroundState.GROUND;

        prevSpikeState = spikeState;
        facingDirection = startFacingDirection;
        airGroundState = AirGroundState.GROUND;

        // every certain number of frames, the fireball will be shot out
        shootWaitTimer = 60;
    }

    @Override
    public void update(Player player) {
        float moveAmountX = 0;
        float moveAmountY = 0;

        // add gravity (if in air, this will cause bug to fall)
        moveAmountY = fallAmount * (gravity + 1);

        // if on ground, walk forward based on facing direction

        if (spikeState == SpikeState.WALKING) {
            if (airGroundState == AirGroundState.GROUND) {
                if (facingDirection == Direction.RIGHT) {
                    currentAnimationName = "WALK_RIGHT";
                    spikeState = SpikeState.WALKING;
                    moveXHandleCollision(moveAmountX);
                    
                    moveAmountX += movementSpeed;
                } else if (facingDirection == Direction.LEFT) {
                    currentAnimationName = "WALK_LEFT";
                    moveAmountX -= movementSpeed;
                    spikeState = SpikeState.WALKING;
                    moveXHandleCollision(moveAmountX);
                }
            }
        }

        moveYHandleCollision(moveAmountY);

        if (shootWaitTimer == 0 && spikeState != SpikeState.SHOOT) {
            spikeState = SpikeState.SHOOT;
            shootWaitTimer = 120;
        }
        else {
            shootWaitTimer--;
        }
            if ((spikeState == SpikeState.SHOOT) && (shootTimer == 50)) {
                currentAnimationName = facingDirection == Direction.RIGHT ? "SHOOT_RIGHT" : "SHOOT_LEFT";
                spikeState = SpikeState.SHOOT;
                moveAmountX = 0;
            }
            else {
                shootTimer --;
                if (shootTimer <= 0) {
                    spikeState = SpikeState.WALKING;
                    shootTimer = 50;
                }
            }
            

        if (spikeState == SpikeState.SHOOT) {
            int sporeY;
            float movementSpeed;

            currentAnimationName = facingDirection == Direction.RIGHT ? "SHOOT_RIGHT" : "SHOOT_LEFT";
            
            sporeY = Math.round(getY()) + getHeight() - 72;
            movementSpeed = -5f;
            
            int sporeX = Math.round(getX() + 32);

            BossAttack bossAttack = new BossAttack(new Point(sporeX, sporeY), movementSpeed, 999);

            map.addEnemy(bossAttack);

            spikeState = SpikeState.IDLE;

            shootWaitTimer = 120;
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

            put("WALK_RIGHT", new Frame[] {
                    new FrameBuilder(spriteSheet.getSprite(1, 0), 9)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(1, 1), 9)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(1, 2), 9)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(1, 3), 9)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .build()
            });

            put("WALK_LEFT", new Frame[] {
                    new FrameBuilder(spriteSheet.getSprite(1, 0), 9)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(1, 1), 9)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(1, 2), 9)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(1, 3), 9)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build()
            });

            put("SHOOT_LEFT", new Frame[] {
                    new FrameBuilder(spriteSheet.getSprite(2, 0), 10)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(2, 1), 15)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(2, 2), 20)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(2, 1), 15)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(2, 0), 10)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .withImageEffect(ImageEffect.FLIP_HORIZONTAL)
                            .build()
            });

            put("SHOOT_RIGHT", new Frame[] {
                    new FrameBuilder(spriteSheet.getSprite(2, 0), 10)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(2, 1), 15)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(2, 2), 20)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(2, 1), 15)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .build(),
                    new FrameBuilder(spriteSheet.getSprite(2, 0), 10)
                            .withScale(1)
                            .withBounds(7, 48, 56, 16)
                            .build()
            });
        }};
    }

    public enum SpikeState {
        IDLE, WALKING, SHOOT
    }
}