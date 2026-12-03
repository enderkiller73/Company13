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
public class WarningSign extends NPC {

    public WarningSign(Point location) {
        super(location.x, location.y, new SpriteSheet(ImageLoader.load("WarningSignNPC.png"), 31, 31), "SIGN");
        isInteractable = true;
        talkedToTime = 200;
        textbox.setText("A caution sign, better be careful!");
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
        currentAnimationName = "SIGN";
        super.update(player);
    }

    @Override
    public HashMap<String, Frame[]> loadAnimations(SpriteSheet spriteSheet) {
        return new HashMap<String, Frame[]>() {{
           put("SIGN", new Frame[] {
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