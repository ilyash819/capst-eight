package com.litiengine.hilbert;

import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.entities.Action;
import de.gurkenlabs.litiengine.entities.Spawnpoint;
import de.gurkenlabs.litiengine.entities.Trigger;
import de.gurkenlabs.litiengine.graphics.Camera;
import de.gurkenlabs.litiengine.graphics.LocationLockCamera;
import de.gurkenlabs.litiengine.input.Input;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;


public final class HotelLogic {

    private static Timer kickOutTimer = new Timer(10 * 1000, new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            kickOutPlayer();
        }
    });
    private HotelLogic() {
    }


    public static void kickOutPlayer() {
        //stop/interupt player from doing anything

        //spawn player outside room
        TopHatGuy.instance().setLocation(96+128*(TopHatGuy.getRoomKey()-1), 512);
        //change room key to next room
        changeHilbertRoom();

        //calculate next delay
        setNewTimer();
    }

    public static void changeHilbertRoom() {
        int oldRoomKey = TopHatGuy.getRoomKey();

        TopHatGuy.setRoomKey(oldRoomKey+1);
    }

    public static void setNewTimer() {
        int oldDelay = kickOutTimer.getDelay();
        kickOutTimer.setDelay(oldDelay + 10 * 1000);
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
                doorTrigger.setLocation(96+128*(i-1), 512);
                doorTrigger.setWidth(32);
                doorTrigger.setHeight(32);
                doorTrigger.addActivatedListener(event -> {                                                             //what to do when trigger is activated
                    Trigger enterRoomTrigger = new Trigger(Trigger.TriggerActivation.COLLISION, "enter_room");
                    enterRoomTrigger.setLocation(doorTrigger.getX(), 480);
                    enterRoomTrigger.setWidth(32);
                    enterRoomTrigger.setHeight(32);
                    System.out.println(doorTrigger.getName() + " activated");                                                       //temporary to test
                });
                Game.world().environment().add(doorTrigger);
            }

            kickOutTimer.start();
        });


        //listen for player input to open door
        Input.keyboard().onKeyReleased(KeyEvent.VK_SPACE, event -> {
            for (Trigger doorTrigger : Game.world().environment().getTriggers()) {
                String doorName = doorTrigger.getName();
                if (doorName.indexOf("door") == 0) {
                    int roomNumber = 1;
                    try {
                        roomNumber = Integer.parseInt(doorName.substring(doorName.length() - 1));
                    } catch (NumberFormatException e) {System.out.print("ERROR: FAILED; " + e.getMessage());}

                    if (doorTrigger.getBoundingBox().intersects(TopHatGuy.instance().getBoundingBox()) && TopHatGuy.getRoomKey() == roomNumber) {
                        doorTrigger.interact(TopHatGuy.instance());
                    }
                }
            }
        });
    }
}
