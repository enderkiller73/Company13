package Engine;

import GameObject.Rectangle;
import javax.swing.*;
import java.awt.*;

/*
 * This is where the game loop process and render back buffer is setup
 */
public class GamePanel extends JPanel {
	private final GameWindow gameWindow;
	// loads Screens on to the JPanel
	// each screen has its own update and draw methods defined to handle a "section" of the game.
	private ScreenManager screenManager;

	// used to draw graphics to the panel
	private GraphicsHandler graphicsHandler;

	private KeyLocker keyLocker = new KeyLocker();
	private final Key fullscreenKey = Key.EQUALS;
	private Thread gameLoopProcess;

	private static final Font FPS_FONT = new Font(Font.MONOSPACED, Font.BOLD, 16);
	private static final Color FPS_BG_COLOR = new Color(0, 0, 0, 180);
	private static final Color FPS_GOOD_COLOR = new Color(134, 239, 172);
	private static final Color FPS_LOW_COLOR = new Color(252, 165, 165);

	private Key showFPSKey = Key.G;
	private boolean showFPS = true;
	private volatile int currentFPS;
	private volatile boolean doPaint;

	// The JPanel and various important class instances are setup here
	public GamePanel(GameWindow gameWindow) {
		super();
		this.gameWindow = gameWindow;
		this.setDoubleBuffered(true);
		this.setPreferredSize(new Dimension(Config.GAME_WINDOW_WIDTH, Config.GAME_WINDOW_HEIGHT));

		// attaches Keyboard class's keyListener to this JPanel
		this.addKeyListener(Keyboard.getKeyListener());

		graphicsHandler = new GraphicsHandler();

		screenManager = new ScreenManager();

		currentFPS = Config.TARGET_FPS;

		// this game loop code will run in a separate thread from the rest of the program
		// will continually update the game's logic and repaint the game's graphics
		GameLoop gameLoop = new GameLoop(this);
		gameLoopProcess = new Thread(gameLoop.getGameLoopProcess());
	}

	// this is called later after instantiation, and will initialize screenManager
	// this had to be done outside of the constructor because it needed to know the JPanel's width and height, which aren't available in the constructor
	public void setupGame() {
		setBackground(Color.BLACK);
		screenManager.initialize(new Rectangle(0, 0, Config.GAME_WINDOW_WIDTH, Config.GAME_WINDOW_HEIGHT));
	}

	// this starts the timer (the game loop is started here)
	public void startGame() {
		gameLoopProcess.start();
	}

	public ScreenManager getScreenManager() {
		return screenManager;
	}

	public void setCurrentFPS(int currentFPS) {
		this.currentFPS = currentFPS;
	}

	public void setDoPaint(boolean doPaint) {
		this.doPaint = doPaint;
	}

	public void update() {
		updateFullscreenState();
		updateShowFPSState();
		screenManager.update();
	}

	private void updateFullscreenState() {
		if (Keyboard.isKeyDown(fullscreenKey) && !keyLocker.isKeyLocked(fullscreenKey)) {
			keyLocker.lockKey(fullscreenKey);
			SwingUtilities.invokeLater(gameWindow::toggleFullscreen);
		}

		if (Keyboard.isKeyUp(fullscreenKey)) {
			keyLocker.unlockKey(fullscreenKey);
		}
	}

	private void updateShowFPSState() {
		if (Keyboard.isKeyDown(showFPSKey) && !keyLocker.isKeyLocked(showFPSKey)) {
			showFPS = !showFPS;
			keyLocker.lockKey(showFPSKey);
		}

		if (Keyboard.isKeyUp(showFPSKey)) {
			keyLocker.unlockKey(showFPSKey);
		}
	}

	public void draw() {
		screenManager.draw(graphicsHandler);

		if (showFPS) {
			drawFPSCounter(graphicsHandler);
		}
	}

	private void drawFPSCounter(GraphicsHandler graphicsHandler) {
		int fps = currentFPS;
		String text = "FPS: " + fps;
		int textWidth = graphicsHandler.getGraphics().getFontMetrics(FPS_FONT).stringWidth(text);
		Color textColor = fps >= Config.TARGET_FPS - 5 ? FPS_GOOD_COLOR : FPS_LOW_COLOR;
		graphicsHandler.drawFilledRectangle(12, 12, textWidth + 16, 28, FPS_BG_COLOR);
		graphicsHandler.drawString(text, 20, 32, FPS_FONT, textColor);
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		int panelWidth = getWidth();
		int panelHeight = getHeight();
		g.setColor(Color.BLACK);
		g.fillRect(0, 0, panelWidth, panelHeight);

		if (doPaint && panelWidth > 0 && panelHeight > 0) {
			double scale = Math.min(
				(double) panelWidth / Config.GAME_WINDOW_WIDTH,
				(double) panelHeight / Config.GAME_WINDOW_HEIGHT
			);
			int viewportWidth = (int) Math.round(Config.GAME_WINDOW_WIDTH * scale);
			int viewportHeight = (int) Math.round(Config.GAME_WINDOW_HEIGHT * scale);
			int offsetX = (panelWidth - viewportWidth) / 2;
			int offsetY = (panelHeight - viewportHeight) / 2;

			// Clip and translate to the centered 4:3 viewport so zoomed maps/screens cannot bleed into the bars
			Graphics2D viewportGraphics = (Graphics2D) g.create(offsetX, offsetY, viewportWidth, viewportHeight);
			viewportGraphics.scale(
				viewportWidth / (double) Config.GAME_WINDOW_WIDTH,
				viewportHeight / (double) Config.GAME_WINDOW_HEIGHT
			);
			graphicsHandler.setGraphics(viewportGraphics);
			draw();
			viewportGraphics.dispose();

			g.setColor(Color.BLACK);
			if (offsetX > 0) {
				g.fillRect(0, 0, offsetX, panelHeight);
				g.fillRect(offsetX + viewportWidth, 0, panelWidth - (offsetX + viewportWidth), panelHeight);
			}
			if (offsetY > 0) {
				g.fillRect(0, 0, panelWidth, offsetY);
				g.fillRect(0, offsetY + viewportHeight, panelWidth, panelHeight - (offsetY + viewportHeight));
			}
		}
	}
}
