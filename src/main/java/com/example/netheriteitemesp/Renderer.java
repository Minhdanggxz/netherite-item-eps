package com.example.netheriteitemesp;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public final class Renderer {
    private static final float R = 1.0f, G = 0.65f, B = 0.2f;
    private static final float FILL_OPACITY = 0.5f;

    private Renderer() {}

    private static boolean isNetheriteItem(Item i) {
        return i == Items.NETHERITE_SCRAP || i == Items.NETHERITE_INGOT
                || i == Items.ANCIENT_DEBRIS || i == Items.NETHERITE_BLOCK;
    }

    public static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        Vec3d cam = ctx.camera().getPos();
        MatrixStack ms = ctx.matrixStack();
        if (ms == null) return;
        Matrix4f m = ms.peek().getPositionMatrix();

        List<Box> boxes = new ArrayList<>();
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof ItemEntity ie && isNetheriteItem(ie.getStack().getItem())) {
                boxes.add(ie.getBoundingBox().expand(0.1));
            }
        }
        if (boxes.isEmpty()) return;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest(); // xuyen tuong
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        // To mau
        BufferBuilder fill = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        for (Box b : boxes) fillBox(fill, m, b, cam, FILL_OPACITY);
        BufferRenderer.drawWithGlobalProgram(fill.end());

        // Vien + tracer
        RenderSystem.lineWidth(2f);
        BufferBuilder lines = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        for (Box b : boxes) outline(lines, m, b, cam);
        // Tracer tu giua man hinh toi tung item
        Vec3d look = mc.player.getRotationVec(ctx.tickCounter().getTickDelta(false));
        for (Box b : boxes) {
            Vec3d c = b.getCenter().subtract(cam);
            lines.vertex(m, (float) look.x, (float) look.y, (float) look.z).color(R, G, B, 0.9f);
            lines.vertex(m, (float) c.x, (float) c.y, (float) c.z).color(R, G, B, 0.9f);
        }
        BufferRenderer.drawWithGlobalProgram(lines.end());

        RenderSystem.lineWidth(1f);
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void fillBox(BufferBuilder b, Matrix4f m, Box box, Vec3d cam, float a) {
        float x1 = (float) (box.minX - cam.x), y1 = (float) (box.minY - cam.y), z1 = (float) (box.minZ - cam.z);
        float x2 = (float) (box.maxX - cam.x), y2 = (float) (box.maxY - cam.y), z2 = (float) (box.maxZ - cam.z);
        q(b, m, x1,y1,z1, x2,y1,z1, x2,y1,z2, x1,y1,z2, a); // bottom
        q(b, m, x1,y2,z1, x1,y2,z2, x2,y2,z2, x2,y2,z1, a); // top
        q(b, m, x1,y1,z1, x1,y2,z1, x2,y2,z1, x2,y1,z1, a); // north
        q(b, m, x1,y1,z2, x2,y1,z2, x2,y2,z2, x1,y2,z2, a); // south
        q(b, m, x1,y1,z1, x1,y1,z2, x1,y2,z2, x1,y2,z1, a); // west
        q(b, m, x2,y1,z1, x2,y2,z1, x2,y2,z2, x2,y1,z2, a); // east
    }

    private static void q(BufferBuilder b, Matrix4f m,
                          float ax, float ay, float az, float bx, float by, float bz,
                          float cx, float cy, float cz, float dx, float dy, float dz, float a) {
        b.vertex(m, ax, ay, az).color(R, G, B, a);
        b.vertex(m, bx, by, bz).color(R, G, B, a);
        b.vertex(m, cx, cy, cz).color(R, G, B, a);
        b.vertex(m, dx, dy, dz).color(R, G, B, a);
    }

    private static void outline(BufferBuilder b, Matrix4f m, Box box, Vec3d cam) {
        float x1 = (float) (box.minX - cam.x), y1 = (float) (box.minY - cam.y), z1 = (float) (box.minZ - cam.z);
        float x2 = (float) (box.maxX - cam.x), y2 = (float) (box.maxY - cam.y), z2 = (float) (box.maxZ - cam.z);
        float[][] c = {
                {x1,y1,z1},{x2,y1,z1},{x2,y1,z2},{x1,y1,z2},
                {x1,y2,z1},{x2,y2,z1},{x2,y2,z2},{x1,y2,z2}};
        int[][] e = {{0,1},{1,2},{2,3},{3,0},{4,5},{5,6},{6,7},{7,4},{0,4},{1,5},{2,6},{3,7}};
        for (int[] ed : e) {
            b.vertex(m, c[ed[0]][0], c[ed[0]][1], c[ed[0]][2]).color(R, G, B, 1f);
            b.vertex(m, c[ed[1]][0], c[ed[1]][1], c[ed[1]][2]).color(R, G, B, 1f);
        }
    }
}
