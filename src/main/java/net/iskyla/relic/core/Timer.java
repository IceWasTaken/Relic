package net.iskyla.relic.core;

public class Timer {

    private long lastTime;
    private float deltaTime;

    private int scale = 0;


    public void init() {
        lastTime = System.nanoTime();
    }

    public void newFrame() {
        long currentTime = System.nanoTime();
        deltaTime = (currentTime - lastTime) * 1E-9f;
        deltaTime = deltaTime * scale;
        lastTime = currentTime;
    }

    public float getDeltaTime() {
        return deltaTime;
    }

    public void setScale(int scale) {
        this.scale = scale;
    }
}
