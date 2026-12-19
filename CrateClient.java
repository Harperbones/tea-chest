package landfallmatcha.crate;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import landfallmatcha.LandfallMatcha;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Draws the tea chest. The lid pops, overshoots a little and settles, vanilla's just swings. */
public final class CrateClient implements BlockEntityRenderer<CrateBlockEntity> {
    private static final ModelLayerLocation LAYER = new ModelLayerLocation(LandfallMatcha.id("tea_chest"), "main");
    private static final ResourceLocation TEXTURE = LandfallMatcha.id("textures/entity/tea_chest.png");

    private final ModelPart base, lid;

    public static void init() {
        EntityModelLayerRegistry.registerModelLayer(LAYER, CrateClient::shape);
        BlockEntityRenderers.register(CrateFeature.ENTITY, context -> new CrateClient(context.bakeLayer(LAYER)));

        // the item is drawn by the same code, just always shut. made on first use since models don't exist yet here
        var held = new CrateClient[1];
        BuiltinItemRendererRegistry.INSTANCE.register(CrateFeature.ITEM, (stack, mode, pose, buffers, light, overlay) -> {
            if (held[0] == null) held[0] = new CrateClient(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER));
            held[0].draw(pose, buffers, light, overlay, 180, 0);
        });
    }

    private CrateClient(ModelPart root) {
        base = root.getChild("base");
        lid = root.getChild("lid");
    }

    private static LayerDefinition shape() {
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("base", CubeListBuilder.create()
                .texOffs(0, 18).addBox(1, 0, 1, 14, 8, 14), PartPose.ZERO);
        mesh.getRoot().addOrReplaceChild("lid", CubeListBuilder.create()
                .texOffs(0, 0).addBox(0, 0, 0, 14, 4, 14)
                .texOffs(0, 0).addBox(6, -2, 13.5f, 2, 4, 1), PartPose.offset(1, 8, 1)); // pivot sits on the back edge
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void render(CrateBlockEntity crate, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float yaw = crate.getBlockState().getValue(CrateBlock.FACING).toYRot();
        draw(pose, buffers, light, overlay, yaw, crate.openness(partial));
    }

    private void draw(PoseStack pose, MultiBufferSource buffers, int light, int overlay, float yaw, float open) {
        var buffer = buffers.getBuffer(RenderType.entityCutout(TEXTURE));
        pose.pushPose();
        pose.translate(0.5f, 0, 0.5f);
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        pose.translate(-0.5f, 0, -0.5f);
        base.render(pose, buffer, light, overlay);
        lid.xRot = -springy(open) * 80 * Mth.DEG_TO_RAD;
        lid.render(pose, buffer, light, overlay);
        pose.popPose();
    }

    /** easeOutBack: runs a bit past 1 then comes back. */
    private static float springy(float t) {
        float u = t - 1;
        return 1 + 2.7f * u * u * u + 1.7f * u * u;
    }
}
