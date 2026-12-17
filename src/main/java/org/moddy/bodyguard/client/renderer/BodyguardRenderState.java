package org.moddy.bodyguard.client.renderer;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.moddy.bodyguard.entity.BodyguardVariant;

public class BodyguardRenderState extends HumanoidRenderState {
    public BodyguardVariant variant = BodyguardVariant.IRON;
    public boolean isSitting = false;
}
