package com.litiengine.hilbert;

import de.gurkenlabs.litiengine.Align;
import de.gurkenlabs.litiengine.Valign;
import de.gurkenlabs.litiengine.entities.*;
import de.gurkenlabs.litiengine.physics.*;

@EntityInfo(width = 32, height = 32)
@CollisionInfo(collisionBoxWidth = 18, collisionBoxHeight = 24, align = Align.CENTER, valign = Valign.MIDDLE_DOWN, collision = true, collisionType = Collision.STATIC)
@MovementInfo(velocity = 120, turnOnMove = true)
public class TopHatGuy extends Creature {

    private static TopHatGuy instance;
    private static int roomKey = 2;
    private static int sleep;
    private static int nutrition;

    public TopHatGuy() {
        super("tophatguy");
    }
    public static TopHatGuy instance() {
        if (instance == null) {
            instance = new TopHatGuy();
        }

        return instance;
    }

    public static int getRoomKey() {
        return roomKey;
    }

    public static void setRoomKey(int newRoomKey) {
        roomKey = newRoomKey;
    }

    @Override
    protected IMovementController createMovementController() {
        return new HilbertMovementController(this);
    }
}
