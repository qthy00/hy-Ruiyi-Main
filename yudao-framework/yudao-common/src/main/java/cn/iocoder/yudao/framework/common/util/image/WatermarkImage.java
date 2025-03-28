package cn.iocoder.yudao.framework.common.util.image;

import cn.hutool.core.io.file.FileNameUtil;
import cn.iocoder.yudao.framework.common.exception.ImageException;
import cn.iocoder.yudao.framework.common.util.image.enums.WatermarkPosition;
import lombok.Data;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

import cn.hutool.core.lang.Assert;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/16 21:01
 **/
@Data
public class WatermarkImage extends Watermark {

    /**
     * 水印图
     */
    private BufferedImage watermarkImage;

    /**
     * 水印图占比大小上限，默认：30%
     */
    private float ratio = 0.3f;

    private WatermarkImage() {}

    public static WatermarkImage of(String absolutePath) throws IOException {
        return of(absolutePath, 0.3f, WatermarkPosition.BOTTOM_RIGHT, 1f);
    }

    public static WatermarkImage of(String absolutePath, float ratio, WatermarkPosition position, float opacity) throws IOException {
        File f = new File(absolutePath);
        Assert.isTrue(f.exists(), () -> new FileNotFoundException("Watermark image not found."));

        String ext = FileNameUtil.extName(f.getName());
        if (ImageUtils.FORMAT_GIF.equalsIgnoreCase(ext)) {
            throw new ImageException("Unsupported gif watermark image");
        }
        if (ratio <= 0 || ratio > 1) {
            throw new ImageException("Invalid watermark image ratio: " + ratio);
        }
        BufferedImage bufferedImage = ImageIO.read(f);
        return of(bufferedImage, ratio, position, opacity);
    }

    public static WatermarkImage of(BufferedImage bi, float ratio, WatermarkPosition position, float opacity) {
        Assert.notNull(bi, () -> new ImageException("Watermark image is null!"));
        if (ratio <= 0 || ratio > 1) {
            throw new ImageException("Invalid watermark image ratio: " + ratio);
        }
        if (position == WatermarkPosition.RANDOM) {
            position = WatermarkPosition.random();
        }

        WatermarkImage watermarkImage = new WatermarkImage();
        watermarkImage.setWatermarkImage(bi);
        watermarkImage.setRatio(ratio);
        watermarkImage.setPosition(position);
        watermarkImage.setOpacity(opacity);
        return watermarkImage;
    }
}
