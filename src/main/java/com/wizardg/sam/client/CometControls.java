package com.wizardg.sam.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;

// Client only, called by Comet on the rider's own client
public class CometControls {
    public static Input input(Player rider) {
        if (!(rider instanceof LocalPlayer player)) return Input.EMPTY;

        // Riding clears the sneak flag from the player's input, so descend reads the key itself
        Input keys = player.input.keyPresses;
        boolean descend = Minecraft.getInstance().options.keyShift.isDown();
        return new Input(keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), descend, keys.sprint());
    }
}
