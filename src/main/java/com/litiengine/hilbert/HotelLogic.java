package com.litiengine.hilbert;

import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.entities.Spawnpoint;
import de.gurkenlabs.litiengine.entities.Trigger;
import de.gurkenlabs.litiengine.graphics.Camera;
import de.gurkenlabs.litiengine.graphics.LocationLockCamera;
import de.gurkenlabs.litiengine.input.Input;

import java.awt.event.KeyEvent;

public final class HotelLogic {
    private HotelLogic() {
    }

    public static void init() {
        Camera camera = new LocationLockCamera(TopHatGuy.instance());
        camera.setClampToMap(true);
        Game.world().setCamera(camera);

        //Game.world().setGravity(120);

        Game.world().onLoaded(e -> {
            // spawn the player instance on the spawn point with the name "enter"
            Spawnpoint spawn = Game.world().environment().getSpawnpoint(1);
                spawn.spawn(TopHatGuy.instance());


            for (int i = 1;i <= 4;i++) {
                Trigger doorTrigger = new Trigger(Trigger.TriggerActivation.INTERACT, "door "+i, "open_door");
                doorTrigger.setLocation(96+128*i, 512);
                doorTrigger.setWidth(32);
                doorTrigger.setHeight(32);
                doorTrigger.addActivatedListener(event -> {                                                             //what to do when trigger is activated
                    Trigger enterRoomTrigger = new Trigger(Trigger.TriggerActivation.COLLISION, "enter_room");
                    enterRoomTrigger.setLocation(doorTrigger.getX(), 480);
                    enterRoomTrigger.setWidth(32);
                    enterRoomTrigger.setHeight(32);
                    System.out.println(doorTrigger.getName() + " activated");
                });
                Game.world().environment().add(doorTrigger);
            }
        });


        //listen for player input to open door
        Input.keyboard().onKeyReleased(KeyEvent.VK_SPACE, event -> {
            for (Trigger doorTrigger : Game.world().environment().getTriggers()) {
                if (doorTrigger.getBoundingBox().intersects(TopHatGuy.instance().getBoundingBox())) {
                    doorTrigger.interact(TopHatGuy.instance());
                }
            }
        });
    }
}
