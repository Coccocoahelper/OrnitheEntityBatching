package me.mixces.entitybatching.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.render.model.Quad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Quad.class)
public class QuadMixin {

    @Unique
    private boolean entityBatching$drawOnSelf;

    @WrapOperation(
		method = "compile",
		at = @At(
			value = "INVOKE",
			target = "Lcom/mojang/blaze3d/vertex/BufferBuilder;begin(ILcom/mojang/blaze3d/vertex/VertexFormat;)V"
		)
	)
    private void entityBatching$beginDraw(BufferBuilder instance, int drawMode, VertexFormat format, Operation<Void> original) {
        entityBatching$drawOnSelf = !((BufferBuilderAccessor) instance).getBuilding();
        if (entityBatching$drawOnSelf) {
			original.call(instance, drawMode, DefaultVertexFormat.POSITION_TEX_NORMAL);
		}
    }

    @WrapOperation(
		method = "compile",
		at = @At(
			value = "INVOKE",
			target = "Lcom/mojang/blaze3d/vertex/Tessellator;end()V"
		)
	)
    private void entityBatching$endDraw(Tessellator instance, Operation<Void> original) {
        if (entityBatching$drawOnSelf) {
			original.call(instance);
		}
    }
}
