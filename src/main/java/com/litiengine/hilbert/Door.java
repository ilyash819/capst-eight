package com.litiengine.hilbert;

import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.entities.*;
import de.gurkenlabs.litiengine.graphics.*;
import de.gurkenlabs.litiengine.graphics.animation.*;
import de.gurkenlabs.litiengine.resources.Resources;


import java.awt.Color;
@AnimationInfo(spritePrefix = "prop")
@EntityInfo(width = 32, height = 32)
public class Door extends Prop {
    private boolean doorClosed = true;
    private Animation openDoor;
    public Door(String doorName) {
        super(doorName);
        System.out.println("Door constructed!");
        onRendered(rl -> {
            rl.getGraphics().setColor(Color.CYAN);
            Game.graphics().renderOutline(rl.getGraphics(), getHitBox());
        });
    }
    public String getDoorStateString() {
        if(doorClosed) {
            return "closed";
        }
        return "open";
    }
    public boolean getDoorState() {
        return doorClosed;
    }
    public void toggleDoor() {

        doorClosed = !doorClosed;
        if(doorClosed) {
            if(this.getSpritesheetName().indexOf("open") > 0) {
                this.setSpritesheetName(this.getSpritesheetName().substring(0,this.getSpritesheetName().length()-5));
            }
        } else {
            this.setSpritesheetName(this.getSpritesheetName() + "-open");
        }
    }


}
