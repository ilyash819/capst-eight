package com.litiengine.hilbert;
import de.gurkenlabs.litiengine.Game;
import de.gurkenlabs.litiengine.resources.Resources;
import de.gurkenlabs.litiengine.gui.screens.GameScreen;
import de.gurkenlabs.litiengine.graphics.ICamera;
import de.gurkenlabs.litiengine.*;
import de.gurkenlabs.litiengine.entities.*;

public class Main {

    static void main(String[] args) {
        Game.info().setName("Hilbert's In Finite Hotel");
        Game.info().setVersion("v0.0.01");

        Game.init(args);

        Resources.load("hilbert.litidata");

        HotelLogic.init();

        Game.screens().add(new GameScreen());
        ICamera camera = Game.world().camera();
        camera.setFocus(315,710);

        Game.graphics().setBaseRenderScale(3f);

        Game.start();
        Game.world().loadEnvironment("draft_infinite_map");
    }
}