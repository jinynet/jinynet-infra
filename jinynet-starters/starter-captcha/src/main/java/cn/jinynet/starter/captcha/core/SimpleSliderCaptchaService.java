package cn.jinynet.starter.captcha.core;

import cn.jinynet.starter.captcha.cache.CaptchaCache;
import cn.jinynet.starter.captcha.cache.CaptchaMetadata;
import cn.jinynet.starter.captcha.types.captcha.SliderCaptcha;
import cn.jinynet.starter.captcha.types.exception.CaptchaBizCode;
import cn.jinynet.starter.captcha.types.exception.CaptchaException;
import cn.jinynet.starter.captcha.types.properties.SliderCaptchaProperties;
import lombok.SneakyThrows;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Random;
import java.util.UUID;

/**
 * 简单滑块验证码服务
 *
 * @author jinty
 * @since 1.0
 */
public class SimpleSliderCaptchaService extends AbstractSliderCaptchaService {
    private final SliderCaptchaProperties properties;

    public SimpleSliderCaptchaService(SliderCaptchaProperties properties, CaptchaCache captchaCache) {
        super(properties.getPrefix(), captchaCache);
        this.properties = properties;
    }

    @SneakyThrows
    @Override
    public SliderCaptcha create() {
        String token = UUID.randomUUID().toString().replace("-", "");
        int sliderSize = 60;
        int range = 10;
        int bgWidth = 512;
        int bgHeight = 288;
        
        // 确保缺口位置在滑块初始位置之后，但不要太靠左
        int minX = sliderSize + range;  // 确保至少拖过一些距离
        int maxX = bgWidth - sliderSize - range;  // 不要太靠近右边缘
        int x = new Random().nextInt(maxX - minX) + minX;
        
        // 确保垂直位置不会太靠近边缘
        int minY = sliderSize + range;
        int maxY = bgHeight - sliderSize - range;
        int y = new Random().nextInt(maxY - minY) + minY;

        BufferedImage backgroundImage = generateBackgroundImage();
        BufferedImage sliderImage = cutSliderImage(backgroundImage, x, y, sliderSize);
        cutBackgroundImage(backgroundImage, x, y, sliderSize);

        ByteArrayOutputStream bgBaos = new ByteArrayOutputStream();
        ImageIO.write(backgroundImage, "png", bgBaos);
        String background = Base64.getEncoder().encodeToString(bgBaos.toByteArray());

        ByteArrayOutputStream sliderBaos = new ByteArrayOutputStream();
        ImageIO.write(sliderImage, "png", sliderBaos);
        String slider = Base64.getEncoder().encodeToString(sliderBaos.toByteArray());
        SliderCaptcha sliderCaptcha = SliderCaptcha.of(token, background, slider, x, y, sliderSize, sliderSize, properties.getTimeout());
        captchaCache().set(properties.getPrefix(), token, sliderCaptcha.getCacheData());
        return sliderCaptcha;
    }

    /**
     * 验证码验证
     *
     * @param id   验证码ID
     * @param code 验证码
     */
    @Override
    public void validate(String id, String code) {
        if (!properties.isValidate()) {
            delete(id);
            return;
        }
        CaptchaException.throwIf(id == null, CaptchaBizCode.INVALID);
        try {
            CaptchaException.throwIf(code == null, CaptchaBizCode.INVALID);
            CaptchaMetadata captchaMetadata = captchaCache().get(properties.getPrefix(), id);
            CaptchaException.throwIf(captchaMetadata == null, CaptchaBizCode.INVALID);
            CaptchaException.throwIf(captchaMetadata.isExpired(), CaptchaBizCode.EXPIRED);
            Integer sliderPosition = Integer.valueOf(code);
            Integer x = Integer.valueOf(captchaMetadata.getCode());
            int offset = Math.abs(sliderPosition - x);
            boolean verified = offset <= 15;
            CaptchaException.throwIf(!verified, CaptchaBizCode.ERROR);
        } finally {
            delete(id);
        }

    }

    private BufferedImage generateBackgroundImage() {
        // 使用16:9比例：512x288
        int width = 512;
        int height = 288;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Random random = new Random();
        
        // 生成渐变背景
        int r1 = random.nextInt(128) + 64;
        int g1 = random.nextInt(128) + 64;
        int b1 = random.nextInt(128) + 64;
        int r2 = random.nextInt(128) + 64;
        int g2 = random.nextInt(128) + 64;
        int b2 = random.nextInt(128) + 64;
        
        GradientPaint gradient = new GradientPaint(0, 0, new Color(r1, g1, b1), width, height, new Color(r2, g2, b2));
        g.setPaint(gradient);
        g.fillRect(0, 0, width, height);

        // 添加随机圆形图案
        for (int i = 0; i < 40; i++) {
            int alpha = random.nextInt(100) + 50;
            g.setColor(new Color(
                    random.nextInt(256),
                    random.nextInt(256),
                    random.nextInt(256),
                    alpha
            ));
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            int size = random.nextInt(30) + 10;
            g.fillOval(x, y, size, size);
        }

        // 添加随机矩形条纹
        for (int i = 0; i < 10; i++) {
            int alpha = random.nextInt(40) + 20;
            g.setColor(new Color(
                    random.nextInt(256),
                    random.nextInt(256),
                    random.nextInt(256),
                    alpha
            ));
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            int w = random.nextInt(100) + 20;
            int h = random.nextInt(8) + 2;
            g.fillRect(x, y, w, h);
        }

        // 添加随机线条
        for (int i = 0; i < 12; i++) {
            int alpha = random.nextInt(60) + 30;
            g.setColor(new Color(
                    random.nextInt(256),
                    random.nextInt(256),
                    random.nextInt(256),
                    alpha
            ));
            g.setStroke(new BasicStroke(random.nextFloat() * 2 + 0.5f));
            int x1 = random.nextInt(width);
            int y1 = random.nextInt(height);
            int x2 = random.nextInt(width);
            int y2 = random.nextInt(height);
            g.drawLine(x1, y1, x2, y2);
        }

        // 添加随机多边形
        for (int i = 0; i < 6; i++) {
            int alpha = random.nextInt(50) + 30;
            g.setColor(new Color(
                    random.nextInt(256),
                    random.nextInt(256),
                    random.nextInt(256),
                    alpha
            ));
            int sides = random.nextInt(3) + 3;
            int centerX = random.nextInt(width);
            int centerY = random.nextInt(height);
            int radius = random.nextInt(25) + 10;
            
            java.awt.geom.GeneralPath polygon = new java.awt.geom.GeneralPath();
            for (int j = 0; j < sides; j++) {
                double angle = 2 * Math.PI * j / sides;
                int x = (int) (centerX + radius * Math.cos(angle));
                int y = (int) (centerY + radius * Math.sin(angle));
                if (j == 0) {
                    polygon.moveTo(x, y);
                } else {
                    polygon.lineTo(x, y);
                }
            }
            polygon.closePath();
            g.fill(polygon);
        }

        // 添加噪点
        for (int i = 0; i < 800; i++) {
            int alpha = random.nextInt(30);
            if (alpha > 0) {
                g.setColor(new Color(
                        random.nextInt(256),
                        random.nextInt(256),
                        random.nextInt(256),
                        alpha
                ));
                g.fillRect(random.nextInt(width), random.nextInt(height), 1, 1);
            }
        }

        g.dispose();
        return image;
    }

    /**
     * 从背景图上截取滑块图片
     */
    private BufferedImage cutSliderImage(BufferedImage backgroundImage, int x, int y, int sliderSize) {
        BufferedImage slider = new BufferedImage(sliderSize, sliderSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = slider.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int arcSize = 6;
        g.fillRoundRect(0, 0, sliderSize, sliderSize, arcSize, arcSize);
        g.setComposite(AlphaComposite.SrcIn);
        
        g.drawImage(backgroundImage, -x, -y, null);
        g.dispose();
        
        return slider;
    }

    /**
     * 在背景图上挖去滑块形状的缺口
     */
    private void cutBackgroundImage(BufferedImage backgroundImage, int x, int y, int sliderSize) {
        Graphics2D g = backgroundImage.createGraphics();
        g.setColor(new Color(255, 255, 255, 200));
        
        int arcSize = 6;
        g.fillRoundRect(x, y, sliderSize, sliderSize, arcSize, arcSize);

        g.setColor(new Color(200, 200, 200));
        g.setStroke(new BasicStroke(1));
        g.drawRoundRect(x, y, sliderSize, sliderSize, arcSize, arcSize);

        g.dispose();
    }
}
