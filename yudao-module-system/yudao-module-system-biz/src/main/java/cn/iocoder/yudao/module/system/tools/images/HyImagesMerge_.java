package cn.iocoder.yudao.module.system.tools.images;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * @author hy-yfd
 * @date 2024/10/17 4:21
 * 代码说明：
 *  1。该类主要用于图像文件拼接。主要有三个功能。
 *  stitchImages：拼接图片功能，不控制宽高，直接按原图拼接。
 *  stitchImages：拼接图片功能，支持强制缩放或不强制缩放。多一个int参数，用于控制宽或高限制。（纵向拼接控制宽度，横向拼接为高度）
 *  stitchImagesPro：拼接图片功能，控制宽高，不强制缩放图片。
 */



public class HyImagesMerge_ {

    // 示例调用代码
    public static void main(String[] args) {
        try {
            // 准备测试图片的路径列表
            List<String> imagePaths = List.of(
                    "D:/temp/5fbd91e560233412cd6a0209989c2c9c.jpg",
                    "D:/temp/969517d4b06445c6195fd535df6981ab.jpg",
                    "D:/temp/da0a7badf86a18fdca04b82004d8ab58.jpg",
                    "D:/temp/f8412c6fbab0b8222a809c0f62d234ae.jpg",
                    "D:/temp/e0bb45bce181e0e2f5a29be35e585716.jpg"
            );

            // 输出图片的保存路径，自动按格式保存
            String outputPath = "D:/temp/5555.jpg";

            // 调用拼接功能
            String stitchedImagePath = stitchImages(imagePaths, outputPath,false,600);

            if (!stitchedImagePath.isEmpty()) {
                System.out.println("拼接后的图片保存路径: " + stitchedImagePath);
            } else {
                System.out.println("拼接失败！");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 拼接图片功能，不控制宽高，直接按原图拼接。
     *
     * @param imagePaths      图片路径列表
     * @param outputImagePath 输出拼接后的图片路径，若无扩展名则默认为jpeg
     * @param isVertical      true 表示竖向拼接，false 表示横向拼接
     * @return 拼接后的图片保存路径，若拼接失败则返回空字符串
     */
    public static String stitchImages(List<String> imagePaths, String outputImagePath, boolean isVertical) {
        return stitchImages(imagePaths, outputImagePath, isVertical, -1, false);
    }

    /**
     * 3. 拼接图片功能，控制宽高并强制缩放图片。
     *
     * @param imagePaths      图片路径列表
     * @param outputImagePath 输出拼接后的图片路径，若无扩展名则默认为jpeg
     * @param isVertical      true 表示竖向拼接，false 表示横向拼接
     * @param targetSize      目标尺寸（竖向拼接时为宽度，横向拼接时为高度）
     * @return 拼接后的图片保存路径，若拼接失败则返回空字符串
     */
    public static String stitchImages(List<String> imagePaths, String outputImagePath, boolean isVertical, int targetSize) {
        return stitchImages(imagePaths, outputImagePath, isVertical, targetSize, true);
    }
    /**
     * 核心拼接函数，支持强制缩放或不强制缩放
     *
     * @param imagePaths      图片路径列表
     * @param outputImagePath 输出拼接后的图片路径，若无扩展名则默认为jpeg
     * @param isVertical      true 表示竖向拼接，false 表示横向拼接
     * @param targetSize      目标尺寸（竖向拼接时为宽度，横向拼接时为高度）
     * @param forceResize     是否强制缩放图片
     * @return 拼接后的图片保存路径，若拼接失败则返回空字符串
     */
    private static String stitchImages(List<String> imagePaths, String outputImagePath, boolean isVertical, int targetSize, boolean forceResize) {
        try {
            // 参数校验：图片路径列表是否为空
            if (imagePaths == null || imagePaths.isEmpty()) {
                System.err.println("图片路径列表为空！");
                return "";
            }

            // 判断输出路径格式，若无扩展名则默认使用jpeg格式
            String outputFormat = determineImageFormat(outputImagePath);
            outputImagePath = ensureOutputImagePath(outputImagePath, outputFormat);

            // 初始化拼接图片的总宽度和高度
            BufferedImage[] resizedImages = resizeImages(imagePaths, isVertical, targetSize, forceResize);
            if (resizedImages == null) return ""; // 若处理失败返回空字符串

            int totalWidth = calculateTotalWidth(resizedImages, isVertical);
            int totalHeight = calculateTotalHeight(resizedImages, isVertical);

            // 创建拼接后的图像
            BufferedImage stitchedImage = new BufferedImage(totalWidth, totalHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = stitchedImage.createGraphics();

            stitchImages(resizedImages, g2d, isVertical);

            g2d.dispose();

            // 输出拼接后的图像到文件
            File outputFile = new File(outputImagePath);
            boolean isSuccess = ImageIO.write(stitchedImage, outputFormat, outputFile);

            return isSuccess ? outputImagePath : ""; // 返回成功或失败结果

        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }

    /**
     * 拼接图片功能，控制宽高，不强制缩放图片。
     *
     * @param imagePaths      图片路径列表
     * @param outputImagePath 输出拼接后的图片路径，若无扩展名则默认为jpeg
     * @param isVertical      true 表示竖向拼接，false 表示横向拼接
     * @param targetSize      目标尺寸（竖向拼接时为宽度，横向拼接时为高度）
     * @return 拼接后的图片保存路径，若拼接失败则返回空字符串
     */
    public static String stitchImagesPro(List<String> imagePaths, String outputImagePath, boolean isVertical, int targetSize) {
        return stitchImages(imagePaths, outputImagePath, isVertical, targetSize, false);
    }

    /**
     * 将所有图片进行拼接
     */
    private static void stitchImages(BufferedImage[] resizedImages, Graphics2D g2d, boolean isVertical) {
        int currentWidthOffset = 0;
        int currentHeightOffset = 0;

        for (BufferedImage resizedImage : resizedImages) {
            if (isVertical) {
                g2d.drawImage(resizedImage, 0, currentHeightOffset, null);
                currentHeightOffset += resizedImage.getHeight();
            } else {
                g2d.drawImage(resizedImage, currentWidthOffset, 0, null);
                currentWidthOffset += resizedImage.getWidth();
            }
        }
    }

    /**
     * 根据拼接方向，缩放所有图片。如果 targetSize 为 -1 则不进行尺寸调整。
     * 根据 forceResize 参数决定是否强制缩放图片。
     */
    private static BufferedImage[] resizeImages(List<String> imagePaths, boolean isVertical, int targetSize, boolean forceResize) throws IOException {
        BufferedImage[] resizedImages = new BufferedImage[imagePaths.size()];
        for (int i = 0; i < imagePaths.size(); i++) {
            BufferedImage originalImage = ImageIO.read(new File(imagePaths.get(i)));
            if (originalImage == null) {
                System.err.println("无法读取图片，路径：" + imagePaths.get(i));
                return null;
            }
            if (targetSize > 0) {
                resizedImages[i] = isVertical
                        ? resizeImageByWidth(originalImage, targetSize, forceResize)
                        : resizeImageByHeight(originalImage, targetSize, forceResize);
            } else {
                resizedImages[i] = originalImage;  // 不限制尺寸时，直接使用原图
            }
        }
        return resizedImages;
    }

    /**
     * 根据指定宽度调整图片大小
     * 若 forceResize 为 true，则强制缩放图片；否则只在宽度超过 targetWidth 时缩放
     */
    private static BufferedImage resizeImageByWidth(BufferedImage originalImage, int targetWidth, boolean forceResize) {
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();

        if (!forceResize && originalWidth <= targetWidth) {
            return originalImage; // 如果不强制缩放且宽度已经小于目标宽度，返回原图
        }

        int newHeight = (targetWidth * originalHeight) / originalWidth;
        return resizeImage(originalImage, targetWidth, newHeight);
    }

    /**
     * 根据指定高度调整图片大小
     * 若 forceResize 为 true，则强制缩放图片；否则只在高度超过 targetHeight 时缩放
     */
    private static BufferedImage resizeImageByHeight(BufferedImage originalImage, int targetHeight, boolean forceResize) {
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();

        if (!forceResize && originalHeight <= targetHeight) {
            return originalImage; // 如果不强制缩放且高度已经小于目标高度，返回原图
        }

        int newWidth = (targetHeight * originalWidth) / originalHeight;
        return resizeImage(originalImage, newWidth, targetHeight);
    }

    /**
     * 实现图片缩放
     */
    private static BufferedImage resizeImage(BufferedImage originalImage, int newWidth, int newHeight) {
        BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resizedImage.createGraphics();
        g2d.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
        g2d.dispose();
        return resizedImage;
    }

    /**
     * 计算拼接后的总宽度
     */
    private static int calculateTotalWidth(BufferedImage[] resizedImages, boolean isVertical) {
        int totalWidth = 0;
        for (BufferedImage resizedImage : resizedImages) {
            if (isVertical) {
                totalWidth = Math.max(totalWidth, resizedImage.getWidth());
            } else {
                totalWidth += resizedImage.getWidth();
            }
        }
        return totalWidth;
    }

    /**
     * 计算拼接后的总高度
     */
    private static int calculateTotalHeight(BufferedImage[] resizedImages, boolean isVertical) {
        int totalHeight = 0;
        for (BufferedImage resizedImage : resizedImages) {
            if (isVertical) {
                totalHeight += resizedImage.getHeight();
            } else {
                totalHeight = Math.max(totalHeight, resizedImage.getHeight());
            }
        }
        return totalHeight;
    }

    /**
     * 确定输出图片格式
     */
    private static String determineImageFormat(String outputImagePath) {
        if (outputImagePath.contains(".")) {
            return outputImagePath.substring(outputImagePath.lastIndexOf(".") + 1);
        }
        return "jpeg";
    }

    /**
     * 确保输出路径包含文件格式
     */
    private static String ensureOutputImagePath(String outputImagePath, String outputFormat) {
        if (!outputImagePath.contains(".")) {
            outputImagePath += "." + outputFormat;
        }
        return outputImagePath;
    }

}
