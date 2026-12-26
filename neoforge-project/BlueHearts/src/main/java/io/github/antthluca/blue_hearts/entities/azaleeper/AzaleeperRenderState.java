package io.github.antthluca.blue_hearts.entities.azaleeper;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class AzaleeperRenderState extends LivingEntityRenderState {
    public float hang = 1.0F;  // 0 = Normal orientation; 1 = Upside down
    // Explosion warning
    public float warn;
    public boolean falling;
}
