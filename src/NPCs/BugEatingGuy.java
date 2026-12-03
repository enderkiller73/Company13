package NPCs;

import Builders.FrameBuilder;
import Engine.GraphicsHandler;
import Engine.ImageLoader;
import GameObject.Frame;
import GameObject.ImageEffect;
import GameObject.SpriteSheet;
import Level.NPC;
import Level.Player;
import Utils.Point;

import java.util.HashMap;

// This class is for the walrus NPC
public class BugEatingGuy extends NPC {

    public BugEatingGuy(Point location) {
        super(location.x, location.y, new SpriteSheet(ImageLoader.load("DeadguyNPC.png"), 31, 31), "IDLE");
        isInteractable = true;
        talkedToTime = 200;
        textbox.setText("Looks like that fella found his dinner!");
        textboxOffsetX = -4;
        textboxOffsetY = -34;
    }

    public void update(Player player) {
        // while npc is being talked to, it raises its tail up (in excitement?)
        // if (talkedTo) {
        //     currentAnimationName = "TAIL_UP";
        // } else {
        //     currentAnimationName = "TAIL_DOWN";
        // }
        currentAnimationName = "IDLE";
        super.update(player);
    }

    @Override
    public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        return new HashMap<String, Frame[]>() {{
           put("IDLE", new Frame[] {
                   new FrameBuilder(spriteSheet.getSprite(0, 0))
                           .withScale(2)
                           .build()
           });
        }};
    }

    @Override
    public void draw(GraphicsHandler graphicsHandler) {
        super.draw(graphicsHandler);
    }
}