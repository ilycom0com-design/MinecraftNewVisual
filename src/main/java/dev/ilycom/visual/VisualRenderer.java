package dev.ilycom.visual;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class VisualRenderer {
    private VisualRenderer() {}

    public static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;
        ModConfig cfg = ModConfig.INSTANCE;
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;
        Vec3d camera = context.camera().getPos();
        matrices.push();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader( net.minecraft.client.gl.ShaderProgramKeys.POSITION_COLOR );
        if (cfg.crystalEsp) {
            for (var entity : client.world.getEntities()) {
                if (!(entity instanceof LivingEntity target)) continue;
                if (target == client.player || target.isRemoved() || !target.isAlive()) continue;
                if (client.player.squaredDistanceTo(target) > 64 * 64) continue;
                if (target instanceof PlayerEntity && !cfg.crystalPlayers) continue;
                if (!(target instanceof PlayerEntity) && !cfg.crystalMobs) continue;
                drawSwarm(matrices, target, cfg);
            }
        }
        if (cfg.wallHack) {
            for (var entity : client.world.getEntities()) {
                if (!(entity instanceof LivingEntity target)) continue;
                if (target == client.player || target.isRemoved() || !target.isAlive()) continue;
                if (client.player.squaredDistanceTo(target) > 96 * 96) continue;
                boolean isPlayer = target instanceof PlayerEntity;
                if (isPlayer && !cfg.wallHackPlayers) continue;
                if (!isPlayer && !cfg.wallHackMobs) continue;
                drawWallBox(matrices, target, isPlayer ? 80 : 255, isPlayer ? 190 : 150, isPlayer ? 255 : 70);
            }
        }
        if (cfg.chinaHat) {
            drawHat(matrices, client.player, cfg);
        }
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        matrices.pop();
    }

    private static void drawWallBox(MatrixStack matrices, LivingEntity entity, int red, int green, int blue) {
        net.minecraft.util.math.Box box = entity.getBoundingBox().expand(0.025);
        double x1 = box.minX, y1 = box.minY, z1 = box.minZ;
        double x2 = box.maxX, y2 = box.maxY, z2 = box.maxZ;
        double[][] corners = {
            {x1,y1,z1},{x2,y1,z1},{x2,y1,z2},{x1,y1,z2},
            {x1,y2,z1},{x2,y2,z1},{x2,y2,z2},{x1,y2,z2}
        };
        int[][] edges = {
            {0,1},{1,2},{2,3},{3,0},
            {4,5},{5,6},{6,7},{7,4},
            {0,4},{1,5},{2,6},{3,7}
        };
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        for (int[] edge : edges) {
            for (int index : edge) {
                double[] p = corners[index];
                builder.vertex(matrix, (float)p[0], (float)p[1], (float)p[2]).color(red, green, blue, 245);
            }
        }
        BufferRenderer.drawWithGlobalProgram(builder.end());
    }

    private static void drawSwarm(MatrixStack matrices, LivingEntity player, ModConfig c) {
        double time = (System.currentTimeMillis() % 100000L) / 1000.0;
        Vec3d p = player.getPos();
        int count = MathHelper.clamp(c.crystals, 1, 30);
        for (int i = 0; i < count; i++) {
            double angle = time * c.crystalSpeed + (Math.PI * 2.0 * i / count);
            double y = player.getY() + 0.35 + (player.getHeight() * 0.72) * ((i % 7) / 6.0);
            double radius = MathHelper.clamp(c.crystalDistance, 0.2f, 1.5f);
            double wobble = Math.sin(time * 2.0 + i) * 0.06;
            double x = p.x + Math.cos(angle) * radius;
            double z = p.z + Math.sin(angle) * radius;
            drawCrystal(matrices, x, y + wobble, z, c.crystalSize, c.crystalR, c.crystalG, c.crystalB);
        }
    }

    private static void drawCrystal(MatrixStack matrices, double x, double y, double z, float size, int r, int g, int b) {
        float s = MathHelper.clamp(size, 0.025f, 0.5f);
        MatrixStack.Entry entry = matrices.peek();
        Matrix4f m = entry.getPositionMatrix();
        float cx = (float)x, cy = (float)y, cz = (float)z;
        float[][] v = {
            {0,s*1.8f,0},{s,0,0},{0,0,s},{-s,0,0},{0,0,-s},{0,-s*1.8f,0}
        };
        int[][] faces = {{0,1,2},{0,2,3},{0,3,4},{0,4,1},{5,2,1},{5,3,2},{5,4,3},{5,1,4}};
        BufferBuilder fill = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
        for (int[] face : faces) {
            for (int idx : face) {
                float[] a = v[idx];
                fill.vertex(m, cx+a[0], cy+a[1], cz+a[2]).color(r,g,b,105);
            }
        }
        BufferRenderer.drawWithGlobalProgram(fill.end());
        BufferBuilder lines = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        int[][] edges = {{0,1},{0,2},{0,3},{0,4},{5,1},{5,2},{5,3},{5,4},{1,2},{2,3},{3,4},{4,1}};
        for (int[] edge : edges) {
            for (int idx : edge) {
                float[] a = v[idx];
                lines.vertex(m, cx+a[0], cy+a[1], cz+a[2]).color(r,g,b,235);
            }
        }
        BufferRenderer.drawWithGlobalProgram(lines.end());
    }

    private static void drawHat(MatrixStack matrices, PlayerEntity player, ModConfig c) {
        Vec3d p = player.getPos();
        double y = player.getY() + player.getHeight() + 0.05;
        float radius = MathHelper.clamp(c.hatRadius, 0.15f, 1.5f);
        float height = MathHelper.clamp(c.hatHeight, 0.05f, 1.0f);
        Matrix4f m = matrices.peek().getPositionMatrix();
        BufferBuilder builder = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
        int segments = 48;
        for (int i = 0; i < segments; i++) {
            double a = Math.PI * 2 * i / segments;
            double b = Math.PI * 2 * (i+1) / segments;
            builder.vertex(m,(float)p.x,(float)(y+height),(float)p.z).color(c.hatR,c.hatG,c.hatB,150);
            builder.vertex(m,(float)(p.x+Math.cos(a)*radius),(float)y,(float)(p.z+Math.sin(a)*radius)).color(c.hatR,c.hatG,c.hatB,55);
            builder.vertex(m,(float)(p.x+Math.cos(b)*radius),(float)y,(float)(p.z+Math.sin(b)*radius)).color(c.hatR,c.hatG,c.hatB,55);
        }
        BufferRenderer.drawWithGlobalProgram(builder.end());
    }
}
