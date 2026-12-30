package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.TimeUtils;
import ru.samsung.gamestudio.GameResources;
import ru.samsung.gamestudio.GameSettings;

public class ShipObject extends GameObject {

    long lastShotTime;
    int livesLeft;
    long shieldEndTime;
    Texture bubbleTexture;

    public ShipObject(int x, int y, int width, int height, String texturePath, World world) {
        super(texturePath, x, y, width, height, GameSettings.SHIP_BIT, world);
        body.setLinearDamping(10);
        livesLeft = 3;
        bubbleTexture = new Texture(GameResources.BUBBLE_IMG_PATH);
    }


    public int getLiveLeft() {
        return livesLeft;
    }

    @Override
    public void draw(SpriteBatch batch) {
        putInFrame();
        super.draw(batch);
        if (hasShield()) {
            batch.draw(bubbleTexture,
                    getX() - (GameSettings.BUBBLE_SIZE / 2f),
                    getY() - (GameSettings.BUBBLE_SIZE / 2f),
                    GameSettings.BUBBLE_SIZE,
                    GameSettings.BUBBLE_SIZE);
        }
    }

    public void move(Vector3 vector3) {
        body.applyForceToCenter(new Vector2(
                        (vector3.x - getX()) * GameSettings.SHIP_FORCE_RATIO,
                        (vector3.y - getY()) * GameSettings.SHIP_FORCE_RATIO),
                true
        );
    }

    private void putInFrame() {
        if (getY() > (GameSettings.SCREEN_HEIGHT / 2f - height / 2f)) {
            setY((int) (GameSettings.SCREEN_HEIGHT / 2f - height / 2f));
        }
        if (getY() <= (height / 2f)) {
            setY(height / 2);
        }
        if (getX() < (-width / 2f)) {
            setX(GameSettings.SCREEN_WIDTH);
        }
        if (getX() > (GameSettings.SCREEN_WIDTH + width / 2f)) {
            setX(0);
        }
    }

    public boolean needToShoot() {
        if (TimeUtils.millis() - lastShotTime >= GameSettings.SHOOTING_COOL_DOWN) {
            lastShotTime = TimeUtils.millis();
            return true;
        }
        return false;
    }

    public void addLife() {
        if (livesLeft < GameSettings.MAX_LIVES) livesLeft += 1;
    }

    public void activateShield() {
        shieldEndTime = TimeUtils.millis() + GameSettings.SHIELD_DURATION;
    }

    public boolean hasShield() {
        return TimeUtils.millis() < shieldEndTime;
    }

    @Override
    public void hit() {
        if (!hasShield()) livesLeft -= 1;
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }
}
