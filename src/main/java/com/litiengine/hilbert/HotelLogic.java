package com.litiengine.hilbert;

import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.entities.Prop;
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
        //stop (interrupt) player from doing anything

        //spawn player outside room
        if (TopHatGuy.getRoomKey() % 2 == 0)
            TopHatGuy.instance().setLocation(96+128*(TopHatGuy.getRoomKey()-1), 512);

        for (Prop door : Game.world().environment().getProps("door")) {
            int roomNumber = 1;
            try {
                roomNumber = Integer.parseInt(door.getName());
            } catch (NumberFormatException e) {System.out.print("ERROR: FAILED; " + e.getMessage());}

            if (TopHatGuy.getRoomKey() == roomNumber) {
                if (TopHatGuy.getRoomKey() % 2 == 1)
                    TopHatGuy.instance().setLocation(door.getX(), door.getY()+32);
                else
                    TopHatGuy.instance().setLocation(door.getX(), door.getY()-32);
            }
        }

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

        Game.world().onLoaded(e -> {
            // spawn the player instance on the spawn point with the name "enter"
            Spawnpoint spawn = Game.world().environment().getSpawnpoint(1);
                spawn.spawn(TopHatGuy.instance());

            for (int i = 1;i < 11;i+=2) {
                Spawnpoint s = new Spawnpoint(64*i, 0);
                Door d = new Door("door");
                d.setName(""+i);
                d.addTag("door");
                s.spawn(d);
                Game.world().environment().remove(s);

                Trigger doorTrigger = createDoorTrigger(i, d, 0);
                Game.world().environment().add(doorTrigger);

                s = new Spawnpoint(32+64*i, 384);
                Door d2 = new Door("door");
                d2.addTag("door");
                d2.setName(""+(i+1));
                s.spawn(d2);
                Game.world().environment().remove(s);

                Trigger doorTrigger2 = createDoorTrigger((i + 1), d2, 384 - 32);
                Game.world().environment().add(doorTrigger2);
            }

            kickOutTimer.start();
        });


        //listen for player input to open door
        Input.keyboard().onKeyReleased(KeyEvent.VK_SPACE, event -> {
            for (Trigger doorTrigger : Game.world().environment().getTriggers("doorTrigger")) {
                String doorName = doorTrigger.getName();
                    int roomNumber = 1;
                    try {
                        roomNumber = Integer.parseInt(doorName);
                    } catch (NumberFormatException e) {System.out.print("ERROR: FAILED; " + e.getMessage());}

                    if (doorTrigger.getBoundingBox().intersects(TopHatGuy.instance().getBoundingBox()) && TopHatGuy.getRoomKey() == roomNumber) {
                        doorTrigger.interact(TopHatGuy.instance());
                    }
            }
        });
    }

    private static Trigger createDoorTrigger(int i, Door d2, int y) {
        Trigger doorTrigger = new Trigger(Trigger.TriggerActivation.INTERACT, ""+i, "open_door");
        doorTrigger.addTag("doorTrigger");
        doorTrigger.setLocation(d2.getX(), y);
        doorTrigger.setWidth(32);
        doorTrigger.setHeight(64);
        doorTrigger.addActivatedListener(event -> {                                                             //what to do when trigger is activated
            Trigger enterRoomTrigger = new Trigger(Trigger.TriggerActivation.COLLISION, "enter_room");
            enterRoomTrigger.setLocation(doorTrigger.getX(), 480);
            enterRoomTrigger.setWidth(32);
            enterRoomTrigger.setHeight(32);
            d2.toggleDoor();
            System.out.println("Door " + doorTrigger.getName() + " activated " + d2.getDoorStateString());

        });
        return doorTrigger;
    }
}
