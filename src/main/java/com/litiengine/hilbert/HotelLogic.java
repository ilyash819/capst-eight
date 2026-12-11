package com.litiengine.hilbert;

import de.gurkenlabs.litiengine.Game;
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

    private static final Timer kickOutTimer = new Timer(10 * 1000, new ActionListener() {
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


            for (int i = 0;i < 10;i+=2) {
                Spawnpoint s = new Spawnpoint(32+64*i, 0);
                Door d = new Door("door");
                s.spawn(d);

                Trigger doorTrigger = new Trigger(Trigger.TriggerActivation.INTERACT, "door "+i, "open_door");
                doorTrigger.setLocation(d.getX(), 0);
                doorTrigger.setWidth(32);
                doorTrigger.setHeight(64);
                doorTrigger.addActivatedListener(event -> {                                                             //what to do when trigger is activated
                    Trigger enterRoomTrigger = new Trigger(Trigger.TriggerActivation.COLLISION, "enter_room");
                    enterRoomTrigger.setLocation(doorTrigger.getX(), 480);
                    enterRoomTrigger.setWidth(32);
                    enterRoomTrigger.setHeight(32);
                    d.toggleDoor();
                    System.out.println(doorTrigger.getName() + " activated " + d.getDoorStateString());

                });
                Game.world().environment().add(doorTrigger);

                s = new Spawnpoint(64+64*i, 384);
                Door d2 = new Door("door");
                s.spawn(d2);

                Trigger doorTrigger2 = new Trigger(Trigger.TriggerActivation.INTERACT, "door "+(i+1), "open_door");
                doorTrigger2.setLocation(d2.getX(), 384-32);
                doorTrigger2.setWidth(32);
                doorTrigger2.setHeight(64);
                doorTrigger2.addActivatedListener(event -> {                                                             //what to do when trigger is activated
                    Trigger enterRoomTrigger = new Trigger(Trigger.TriggerActivation.COLLISION, "enter_room");
                    enterRoomTrigger.setLocation(doorTrigger2.getX(), 480);
                    enterRoomTrigger.setWidth(32);
                    enterRoomTrigger.setHeight(32);
                    d2.toggleDoor();
                    System.out.println(doorTrigger2.getName() + " activated " + d2.getDoorStateString());

                });
                Game.world().environment().add(doorTrigger2);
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
