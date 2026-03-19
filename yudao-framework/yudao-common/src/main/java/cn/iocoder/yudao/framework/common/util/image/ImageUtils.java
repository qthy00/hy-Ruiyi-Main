package cn.iocoder.yudao.framework.common.util.image;

import cn.iocoder.yudao.framework.common.exception.ImageException;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifIFD0Directory;
import com.drew.metadata.png.PngDirectory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.util.ResourceUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.*;

/**
 * @author Lilia
 * @Description 图片处理工具类
 * @date 2025/2/16 20:42
 **/
@Slf4j
public class ImageUtils {
    public static final String FORMAT_GIF = "gif";

    private static final List<ImageProcessor> imageProcessors = new ArrayList<>();

    static {
        //GraphicsEnvironment localGraphicsEnvironment = GraphicsEnvironment.getLocalGraphicsEnvironment();
        //loadUserFonts().values().forEach(localGraphicsEnvironment::registerFont);
        registerImageProcessor(new JPGImageProcessor());
        registerImageProcessor(new PNGImageProcessor());
    }

    /**
     * 获取系统可用字体系列名称
     */
    public static String[] getSupportFonts() {
        return GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
    }

    /**
     * 获取用户字体
     *
     * @return 用户字体(key=字体名称, value=文件名称)
     */
    public static Map<String, Font> loadUserFonts() {
        try {
            ResourceLoader resourceLoader = SpringUtils.getBean(ResourceLoader.class);
            Resource resource = resourceLoader.getResource(ResourceUtils.CLASSPATH_URL_PREFIX + "fonts/");
            if (!resource.exists() || !resource.getFile().isDirectory()) {
                return Map.of();
            }
            File[] fontFiles = resource.getFile().listFiles(f -> f.getName().matches("(?i).+\\.(ttf|ttc)"));
            if (Objects.isNull(fontFiles) || fontFiles.length == 0) {
                return Map.of();
            }
            Map<String, Font> fontsMap = new HashMap<>();
            for (File fontFile : fontFiles) {
                try {
                    Font f = Font.createFont(Font.TRUETYPE_FONT, fontFile);
                    fontsMap.put(f.getFamily().toLowerCase(), f);
                } catch (Exception e) {
                    log.warn("Load user fonts failed: {}", fontFile.getName(), e);
                }
            }
            return fontsMap;
        } catch (IOException e) {
            log.warn("Load user fonts directory failed.", e);
            return Map.of();
        }
    }

    public static Dimension getDimension(File file) throws IOException {
        BufferedImage bufferedImage = ImageIO.read(file);
        return new Dimension(bufferedImage.getWidth(), bufferedImage.getHeight());
    }

    public static Dimension getDimension(InputStream is) throws IOException {
        BufferedImage bufferedImage = ImageIO.read(is);
        return new Dimension(bufferedImage.getWidth(), bufferedImage.getHeight());
    }

    /**
     * 根据原图文件名获取缩略图文件名
     *
     * @param fileName
     * @param width
     * @param height
     * @return
     */
    public static String getThumbnailFileName(String fileName, int width, int height) {
        String prefix = StringUtils.substringBeforeLast(fileName, ".");
        String suffix = StringUtils.substringAfterLast(fileName, ".");
        String name = generateDerivativeFileNameV1(prefix, "thumb");
        return name + "_" + width + "x" + height + "." + suffix;
    }

    /**
     * 根据原图地址获取缩略图地址
     *
     * @param path
     * @param width
     * @param height
     * @return
     */
    public static String getThumbnailPath(String path, int width, int height) {
        String fileName = FilenameUtils.getName(path);
        String thumbnailName = getThumbnailFileName(fileName, width, height);
        return path.replace(fileName, thumbnailName);
    }


    /**
     * 获取水印图文件名
     *
     * @param fileName
     * @return
     */
    public static String getWatermarkFileName(String fileName) {
        String prefix = StringUtils.substringBeforeLast(fileName, ".");
        String suffix = StringUtils.substringAfterLast(fileName, ".");
        String name = generateDerivativeFileNameV1(prefix, "watermark");
        return name + "_" + "wm" + "." + suffix;
    }

    public static BufferedImage text2Image(String text, Font font, Color color) throws IOException {
        return text2Image(text, font, color, new Color(0, 0, 0, 0)); // 透明背景
    }

    public static BufferedImage text2Image(String text, Font font, Color color, Color backgroundColor) throws IOException {
        BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();
        int width = fm.stringWidth(text);
        int height = fm.getHeight();

        g2d.dispose();

        img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        g2d = img.createGraphics();

        g2d.setPaint(backgroundColor);
        g2d.fillRect(0, 0, width, height);

        g2d.setColor(color);
        g2d.setFont(font);
        g2d.drawString(text, 0, fm.getAscent());
        g2d.dispose();
        ImageIO.write(img, "png", new File("e:/image_test/test.png"));
        return img;
    }

    public static void registerImageProcessor(ImageProcessor imageProcessor) {
        imageProcessors.add(imageProcessor);
    }

    public static ImageProcessor getImageProcessor(String imageFormat) {
        Optional<ImageProcessor> first = imageProcessors.stream()
                .filter(processor -> processor.check(imageFormat))
                .findFirst();
        if (first.isPresent()) {
            return first.get();
        }
        throw new ImageException("Unsupported image format: " + imageFormat);
    }

    public static boolean isBase64Image(String base64) {
        if (!StringUtils.startsWithIgnoreCase(base64, "data:image/")) {
            return false;
        }
        String encode = StringUtils.substringAfter(StringUtils.substringBefore(base64, ","), ";");
        return "base64".equalsIgnoreCase(encode);
    }

    public static boolean isBase64Image(Object v) {
        if (Objects.isNull(v)) {
            return false;
        }
        return isBase64Image(v.toString());
    }


    /**
     * 生成衍生图文件名（v1版本算法）
     * @param originalMd5 原图MD5（32位）
     * @param processType 处理类型（如"thumb_200x300"）
     * @return 衍生图文件名（含版本标识）
     */
    public static String generateDerivativeFileNameV1(String originalMd5, String processType) {
        // 1. 基础输入：原图MD5 + 处理类型 + 系统盐值（第一层混淆）
        String baseInput = originalMd5 + "|" + processType + "|" + "qthy_saas_100";

        // 2. 第一次哈希：SHA-256（64位，降低碰撞概率）
        String sha256Hash = DigestUtils.sha256Hex(baseInput);

        // 3. 字符变换：截取前40位 → 反转 → 再取前32位（第二层混淆）
        String transformed = new StringBuilder(sha256Hash.substring(0, 40))
                .reverse()
                .substring(0, 32);

        // 4. 最终文件名：版本标识 + 变换后字符串 + 原扩展名（保留扩展名便于识别）
        return "v1_" + transformed;
    }


    /**
     * 获取图片物理分辨率（dpi）
     * @param fileBytes 图片Buffer
     * @return Map<String, Float> 包含 "horizontalDpi"（水平dpi）和 "verticalDpi"（垂直dpi），默认72dpi
     */
    public static Map<String, Float> getImagePhysicalResolution(byte[] fileBytes) {
        Map<String, Float> result = new HashMap<>();

        try (InputStream is = new ByteArrayInputStream(fileBytes)) {
            Metadata metadata = ImageMetadataReader.readMetadata(is);

            for (Directory directory : metadata.getDirectories()) {
                // 1️⃣ EXIF（常见于 JPEG、TIFF）
                if (directory.containsTag(ExifIFD0Directory.TAG_X_RESOLUTION) &&
                        directory.containsTag(ExifIFD0Directory.TAG_Y_RESOLUTION)) {

                    float xDpi = directory.getFloat(ExifIFD0Directory.TAG_X_RESOLUTION);
                    float yDpi = directory.getFloat(ExifIFD0Directory.TAG_Y_RESOLUTION);

                    // 判断分辨率单位（2 = inches，3 = centimeters）
                    int unit = directory.getInt(ExifIFD0Directory.TAG_RESOLUTION_UNIT);
                    if (unit == 3) { // cm 转 inch
                        xDpi *= 2.54f;
                        yDpi *= 2.54f;
                    }

                    result.put("horizontalDpi", xDpi);
                    result.put("verticalDpi", yDpi);
                    return result;
                }

                // 2️⃣ PNG
                if (directory instanceof PngDirectory) {
                    if (directory.containsTag(PngDirectory.TAG_PIXELS_PER_UNIT_X) &&
                            directory.containsTag(PngDirectory.TAG_PIXELS_PER_UNIT_Y)) {

                        double xPixelsPerMeter = directory.getDouble(PngDirectory.TAG_PIXELS_PER_UNIT_X);
                        double yPixelsPerMeter = directory.getDouble(PngDirectory.TAG_PIXELS_PER_UNIT_Y);

                        // 转换为 DPI（1 meter = 39.37 inches）
                        float xDpi = (float) (xPixelsPerMeter / 39.37);
                        float yDpi = (float) (yPixelsPerMeter / 39.37);

                        result.put("horizontalDpi", xDpi);
                        result.put("verticalDpi", yDpi);
                        return result;
                    }
                }
            }
        } catch (Exception e) {
          log.error("图片物理分辨率解析失败", e);
        }
        return result;
    }

}
