package com.example.critimer;

/** Decides what to do this tick. Plain Java, no Minecraft classes. */
public final class Timing {
    /** Attack charge needed before swinging (1.0 = full). Crits need more than 0.9. */
    public static final float CHARGE = 1.0f;

    public enum Action { WAIT, HIT, STOP_SPRINT }

    public record State(
            float charge,
            boolean onGround,
            boolean jumpHeld,
            double velocityY,
            double fallDistance,
            boolean critBlocked, // water, ladder, riding, blindness, flying
            boolean sprinting) {}

    public static Action decide(State s) {
        boolean ready = s.charge() >= CHARGE;

        if (s.critBlocked()) {
            return ready ? Action.HIT : Action.WAIT;
        }
        if (s.onGround()) {
            // Holding jump means a jump is coming: keep the charge for the crit.
            return ready && !s.jumpHeld() ? Action.HIT : Action.WAIT;
        }
        // Airborne. Release sprint just before the top of the jump, since sprint hits can't crit.
        if (s.sprinting()) {
            return s.velocityY() < 0.1 ? Action.STOP_SPRINT : Action.WAIT;
        }
        boolean falling = s.velocityY() < 0 && s.fallDistance() > 0;
        return ready && falling ? Action.HIT : Action.WAIT;
    }

    private Timing() {}
}
