package org.moddy.bodyguard.client.renderer;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import org.moddy.bodyguard.api.BodyguardRegistry;

public class BodyguardRenderState extends HumanoidRenderState {
    public Identifier texture = BodyguardRegistry.IRON.getTexture();
    public boolean isSitting = false;
}
