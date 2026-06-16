package com.pexifey.pexlineclient.util;

public class AnimationUtil {

    public static double ease(double current, double target, double speed) {
        return current + (target - current) * speed;
    }

    public static float easeInOut(float t) {
        return t < 0.5f ? 2 * t * t : -1 + (4 - 2 * t) * t;
    }

    public static float easeOut(float t) {
        return 1 - (1 - t) * (1 - t);
    }

    public static float easeIn(float t) {
        return t * t;
    }

    public static class Animator {
        private double value;
        private double target;
        private final double speed;

        public Animator(double initial, double speed) {
            this.value = initial;
            this.target = initial;
            this.speed = speed;
        }

        public void setTarget(double target) { this.target = target; }

        public double tick() {
            value = ease(value, target, speed);
            return value;
        }

        public double getValue() { return value; }
        public double getTarget() { return target; }
        public boolean isDone() { return Math.abs(value - target) < 0.001; }
    }
}
