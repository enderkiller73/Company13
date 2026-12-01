package Screens;

import Engine.GraphicsHandler;
import Engine.Screen;
import Engine.ScreenManager;
import SpriteFont.SpriteFont;

import java.awt.*;

// This class is for the level cleared screen
public class LevelClearedScreen extends Screen {
    protected SpriteFont winMessage;
    private String speedrunTime;
    private String bonusMessage;
    private static final Font SPEEDRUN_FONT = new Font(Font.MONOSPACED, Font.BOLD, 24);
    private static final Font BONUS_FONT = new Font(Font.MONOSPACED, Font.BOLD, 18);

    public LevelClearedScreen() {
        initialize();
    }

    @Override
    public void initialize() {
        winMessage = new SpriteFont("Level Cleared", 320, 239, "Arial", 30, Color.white);
    }

    @Override
    public void update() {

    }

    public void setSpeedrunTime(String speedrunTime) {
        this.speedrunTime = speedrunTime;
    }

    public void setBonusMessage(String bonusMessage) {
        this.bonusMessage = bonusMessage;
    }

    public void draw(GraphicsHandler graphicsHandler) {
        // paint entire screen black and dislpay level cleared text
        graphicsHandler.drawFilledRectangle(0, 0, ScreenManager.getScreenWidth(), ScreenManager.getScreenHeight(), Color.black);
        winMessage.draw(graphicsHandler);
        if (speedrunTime != null) {
            String text = "Speedrun: " + speedrunTime;
            int width = graphicsHandler.getGraphics().getFontMetrics(SPEEDRUN_FONT).stringWidth(text);
            graphicsHandler.drawString(text, (ScreenManager.getScreenWidth() - width) / 2,
                    295, SPEEDRUN_FONT, Color.WHITE);
        }
        if (bonusMessage != null) {
            int width = graphicsHandler.getGraphics().getFontMetrics(BONUS_FONT).stringWidth(bonusMessage);
            int y = speedrunTime != null ? 330 : 295;
            graphicsHandler.drawString(bonusMessage, (ScreenManager.getScreenWidth() - width) / 2,
                    y, BONUS_FONT, new Color(255, 215, 0));
        }
    }
}
