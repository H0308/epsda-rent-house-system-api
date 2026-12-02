package org.epsda.auth.service.captcha;

import cloud.tianai.captcha.resource.AbstractResourceProvider;
import cloud.tianai.captcha.resource.common.model.dto.Resource;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Created with IntelliJ IDEA.
 * Description: 程序化生成高纹理抽象风景底图的滑块背景资源提供者（无外部图片依赖时兜底使用）
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:35
 * Package Name: org.epsda.auth.service.captcha
 * Project Name: epsda-java-base
 */
public class ProceduralSliderBackgroundProvider extends AbstractResourceProvider {

    /**
     * 资源提供者类型标识
     */
    public static final String PROVIDER_TYPE = "procedural";

    /**
     * 内置预设主题色板数量
     */
    public static final int THEME_COUNT = 8;

    private static final int IMAGE_WIDTH = 600;
    private static final int IMAGE_HEIGHT = 360;
    private static final String IMAGE_FORMAT = "jpeg";

    private static final Color[][] PALETTES = new Color[][]{
            {new Color(24, 52, 94), new Color(69, 132, 184), new Color(243, 183, 120), new Color(36, 75, 118)},
            {new Color(38, 68, 56), new Color(92, 150, 118), new Color(235, 206, 148), new Color(49, 92, 74)},
            {new Color(74, 42, 86), new Color(156, 84, 132), new Color(244, 178, 134), new Color(98, 58, 112)},
            {new Color(22, 78, 99), new Color(56, 152, 172), new Color(228, 224, 198), new Color(34, 102, 122)},
            {new Color(92, 52, 36), new Color(188, 110, 68), new Color(246, 214, 162), new Color(120, 72, 48)},
            {new Color(44, 54, 88), new Color(102, 122, 178), new Color(216, 226, 244), new Color(64, 78, 124)},
            {new Color(62, 72, 44), new Color(138, 152, 88), new Color(238, 226, 172), new Color(86, 98, 58)},
            {new Color(88, 38, 54), new Color(172, 82, 98), new Color(244, 196, 168), new Color(116, 52, 70)}
    };

    @Override
    public InputStream doGetResourceInputStream(Resource data) {
        int themeIndex = resolveThemeIndex(data == null ? null : data.getData());
        Color[] palette = PALETTES[themeIndex];
        ThreadLocalRandom random = ThreadLocalRandom.current();

        BufferedImage image = new BufferedImage(IMAGE_WIDTH, IMAGE_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // 1. 渐变背景底色
            GradientPaint skyGradient = new GradientPaint(0, 0, palette[0], IMAGE_WIDTH, IMAGE_HEIGHT, palette[1]);
            g2d.setPaint(skyGradient);
            g2d.fillRect(0, 0, IMAGE_WIDTH, IMAGE_HEIGHT);

            // 2. 柔光光斑增加画面层次与干扰边缘
            for (int i = 0; i < 14; i++) {
                int radius = random.nextInt(36, 130);
                int cx = random.nextInt(-20, IMAGE_WIDTH + 20);
                int cy = random.nextInt(-20, IMAGE_HEIGHT + 20);
                Color base = i % 2 == 0 ? palette[2] : palette[1];
                g2d.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), random.nextInt(28, 72)));
                g2d.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
            }

            // 3. 多层随机波浪山峦剪影
            for (int layer = 0; layer < 4; layer++) {
                int baseY = 130 + layer * 54;
                Polygon ridge = new Polygon();
                ridge.addPoint(0, IMAGE_HEIGHT);
                double phase = random.nextDouble(0.0, Math.PI * 2);
                double freq = 0.012 + layer * 0.004;
                for (int x = 0; x <= IMAGE_WIDTH; x += 15) {
                    double wave = Math.sin(x * freq + phase) * (22 + layer * 4)
                            + Math.cos(x * freq * 1.9 - phase) * 11;
                    int y = Math.max(40, Math.min(IMAGE_HEIGHT - 20, (int) Math.round(baseY + wave)));
                    ridge.addPoint(x, y);
                }
                ridge.addPoint(IMAGE_WIDTH, IMAGE_HEIGHT);
                Color layerColor = layer % 2 == 0 ? palette[3] : palette[0];
                g2d.setColor(new Color(layerColor.getRed(), layerColor.getGreen(), layerColor.getBlue(), 135 + layer * 22));
                g2d.fillPolygon(ridge);
            }

            // 4. 半透明几何多边形与细线纹理，增强抗简单边缘检测能力
            for (int i = 0; i < 18; i++) {
                int sides = random.nextInt(3, 6);
                int cx = random.nextInt(30, IMAGE_WIDTH - 30);
                int cy = random.nextInt(30, IMAGE_HEIGHT - 30);
                int size = random.nextInt(18, 64);
                Polygon poly = new Polygon();
                double startAngle = random.nextDouble(0.0, Math.PI * 2);
                for (int s = 0; s < sides; s++) {
                    double angle = startAngle + (Math.PI * 2 * s) / sides;
                    poly.addPoint(
                            cx + (int) Math.round(Math.cos(angle) * size),
                            cy + (int) Math.round(Math.sin(angle) * size)
                    );
                }
                Color accent = i % 3 == 0 ? palette[2] : palette[1];
                g2d.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), random.nextInt(25, 65)));
                g2d.fillPolygon(poly);
            }
        } finally {
            g2d.dispose();
        }

        // 5. 注入轻微像素纹理噪点
        for (int y = 0; y < IMAGE_HEIGHT; y += 2) {
            for (int x = 0; x < IMAGE_WIDTH; x += 2) {
                int rgb = image.getRGB(x, y);
                int delta = random.nextInt(-10, 11);
                int r = clampColor(((rgb >> 16) & 0xFF) + delta);
                int g = clampColor(((rgb >> 8) & 0xFF) + delta);
                int b = clampColor((rgb & 0xFF) + delta);
                image.setRGB(x, y, (r << 16) | (g << 8) | b);
            }
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(image, IMAGE_FORMAT, baos);
            return new ByteArrayInputStream(baos.toByteArray());
        } catch (IOException ex) {
            throw new IllegalStateException("生成程序化滑块背景图失败", ex);
        }
    }

    @Override
    public boolean supported(Resource resource) {
        return resource != null && PROVIDER_TYPE.equals(resource.getType());
    }

    @Override
    public String getName() {
        return PROVIDER_TYPE;
    }

    private int resolveThemeIndex(String resourceKey) {
        if (resourceKey == null || resourceKey.isBlank()) {
            return ThreadLocalRandom.current().nextInt(THEME_COUNT);
        }
        return Math.floorMod(resourceKey.hashCode(), THEME_COUNT);
    }

    private int clampColor(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
