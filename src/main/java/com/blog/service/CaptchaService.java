package com.blog.service;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.OutputStream;
import java.util.Random;

/**
 * 验证码服务。
 * 生成 4 位随机字符验证码并渲染为带干扰线/噪点的 JPEG 图片。
 * 字符集排除 0/O/1/I 等易混淆字符。
 */
@Service
public class CaptchaService {

    private static final int WIDTH = 200;
    private static final int HEIGHT = 56;
    private static final int CAPTCHA_LENGTH = 4;
    private static final int LINE_COUNT = 20;
    private static final int DOT_COUNT = 50;
    /** 排除易混淆的 0、O、1、I */
    private static final String CHAR_POOL = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    public String generateCaptcha() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CAPTCHA_LENGTH; i++) {
            sb.append(CHAR_POOL.charAt(random.nextInt(CHAR_POOL.length())));
        }
        return sb.toString();
    }

    public void writeCaptchaImage(String captcha, OutputStream os) {
        BufferedImage image = createImage(captcha);
        try {
            ImageIO.write(image, "jpeg", os);
            os.flush();
        } catch (Exception e) {
            throw new RuntimeException("Failed to write captcha image", e);
        }
    }

    /** 绘制带干扰线和噪点的验证码图片，每个字符随机旋转 ±15° */
    private BufferedImage createImage(String captcha) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        // 浅灰背景 + 边框
        g.setColor(new Color(245, 245, 245));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(new Color(180, 180, 180));
        g.drawRect(0, 0, WIDTH - 1, HEIGHT - 1);

        Random random = new Random();

        // 干扰线段
        for (int i = 0; i < LINE_COUNT; i++) {
            g.setColor(randomColor(100, 200));
            g.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT),
                    random.nextInt(WIDTH), random.nextInt(HEIGHT));
        }

        // 干扰噪点
        for (int i = 0; i < DOT_COUNT; i++) {
            g.setColor(randomColor(50, 200));
            g.fillOval(random.nextInt(WIDTH), random.nextInt(HEIGHT), 2, 2);
        }

        Font font = randomFont();
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();

        // 计算总宽度以实现水平居中
        int totalWidth = 0;
        int[] charWidths = new int[captcha.length()];
        for (int i = 0; i < captcha.length(); i++) {
            charWidths[i] = fm.charWidth(captcha.charAt(i));
            totalWidth += charWidths[i];
        }

        int currentX = (WIDTH - totalWidth) / 2;
        int ascent = fm.getAscent();
        int y = (HEIGHT + ascent) / 2;

        // 逐个绘制字符，每个字符独立随机旋转
        for (int i = 0; i < captcha.length(); i++) {
            g.setColor(randomColor(0, 100));
            double angle = (random.nextDouble() - 0.5) * 30;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(currentX, y);
            g2.rotate(Math.toRadians(angle));
            g2.drawString(String.valueOf(captcha.charAt(i)), 0, 0);
            g2.dispose();

            currentX += charWidths[i] + 4;
        }

        g.dispose();
        return image;
    }

    private Color randomColor(int min, int max) {
        Random random = new Random();
        return new Color(
                min + random.nextInt(max - min),
                min + random.nextInt(max - min),
                min + random.nextInt(max - min));
    }

    private Font randomFont() {
        String[] fontNames = {"SansSerif", "Serif", "Monospaced"};
        Random random = new Random();
        String fontName = fontNames[random.nextInt(fontNames.length)];
        int fontSize = 52 + random.nextInt(16);
        return new Font(fontName, Font.BOLD, fontSize);
    }

}
