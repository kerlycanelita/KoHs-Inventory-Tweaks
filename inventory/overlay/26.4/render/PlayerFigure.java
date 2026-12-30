package dev.zymekoh.kohsinventorytweaks.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The inventory's figure, looking at a pointer that is handed over. 26.4 draws it for the real
 * pointer alone ({@code EntityPortraitWidget}), and its figure turns about the eyes: this is the
 * same figure for a pointer of the caller's.
 */
public final class PlayerFigure {
	private static final float TURN = 0.025F;
	private static final float RADIANS = (float) (Math.PI / 180.0);

	private PlayerFigure() {
	}

	public static void draw(
		final GuiGraphicsExtractor graphics,
		final int x0,
		final int y0,
		final int x1,
		final int y1,
		final int size,
		final float offsetY,
		final float mouseX,
		final float mouseY,
		final LivingEntity entity
	) {
		Minecraft minecraft = Minecraft.getInstance();
		float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		EntityRenderState state = minecraft.getEntityRenderDispatcher().getRenderer(entity).createRenderState(entity, partialTick);
		state.shadowPieces.clear();
		state.outlineColor = 0;
		if (state instanceof LivingEntityRenderState living) {
			living.boundingBoxWidth /= living.scale;
			living.boundingBoxHeight /= living.scale;
			living.eyeHeight /= living.scale;
			living.scale = 1.0F;
		}
		float lift = state.boundingBoxHeight / 2.0F + offsetY;
		float centerX = (x0 + x1) / 2.0F;
		float centerY = (y0 + y1) / 2.0F + (lift - state.eyeHeight) * size;
		float turnX = (float) Math.atan((centerX - mouseX) * TURN);
		float turnY = (float) Math.atan((centerY - mouseY) * TURN);
		Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI);
		Quaternionf tilt = new Quaternionf().rotateX(turnY * 20.0F * RADIANS);
		rotation.mul(tilt);
		if (state instanceof LivingEntityRenderState living) {
			living.bodyRot = 180.0F + turnX * 20.0F;
			living.yRot = turnX * 20.0F;
			living.xRot = living.pose == Pose.FALL_FLYING ? 0.0F : -turnY * 20.0F;
		}
		graphics.entity(state, size, new Vector3f(0.0F, lift, 0.0F), rotation, tilt, x0, y0, x1, y1);
	}
}
