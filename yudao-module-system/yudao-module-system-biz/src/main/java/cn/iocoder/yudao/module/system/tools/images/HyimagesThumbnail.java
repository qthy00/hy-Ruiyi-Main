package cn.iocoder.yudao.module.system.tools.images;


import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.awt.*;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.util.Iterator;


/**
 * @author hy-yfd
 * @date 2024/10/15 17:54
 * 代码说明：图像省略图生成
 * 支持 PSD 格式， PSD生成缩略图默认会使用png格式，确保透明度可以生效。
 * 如果不需要透明度则可以指定保存成webp或jpeg格式
 */


public class HyimagesThumbnail {

    // 示例使用
    public static void main(String[] args) {
        String inputPath = "D:\\temp\\2.psd"; // 输入图片路径
        String outputPath = "D:\\temp\\77.webp"; // 输出缩略图路径（可不带后缀）
        int thumbnailWidth = 800; // 缩略图宽度
        int thumbnailHeight = 1000; // 缩略图高度
        float quality = 0.8f; // 缩略图质量
        CropPosition cropPosition = CropPosition.CENTER; // 裁剪位置

        String result = generateThumbnail(inputPath, outputPath, thumbnailWidth, thumbnailHeight, quality, cropPosition, false);
        if (!result.isEmpty()) {
            System.out.println("缩略图生成成功: " + result);
        } else {
            System.err.println("缩略图生成失败！");
        }
    }


    /**
     * 枚举类型
     * 生成缩略图的位置
     */
    public enum CropPosition {
        CENTER,
        TOP_LEFT,
        TOP_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_RIGHT
    }

    /**
     * 生成图像的缩略图
     *
     * @param inputImagePath  输入图像路径
     * @param outputImagePath 输出缩略图路径
     * @param width           期望输出缩略图的宽度
     * @param height          期望输出缩略图的高度
     * @param quality         输出缩略图的质量（0.0 到 1.0）
     * @param cropPosition    裁剪位置（如 CENTER, TOP_LEFT 等）
     * @param stretch         是否拉伸图像（true = 拉伸, false = 不拉伸）
     * @return 如果成功返回输出图片路径，失败返回空字符串
     */
    public static String generateThumbnail(String inputImagePath, String outputImagePath, int width, int height, float quality, CropPosition cropPosition, Boolean stretch) {
        try {
            // 读取原图，支持透明度
            BufferedImage originalImage = ImageIO.read(new File(inputImagePath));
            BufferedImage thumbnail;

            boolean supportsTransparency = originalImage.getColorModel().hasAlpha();
            int imageType = supportsTransparency ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;

            if (Boolean.TRUE.equals(stretch)) {
                // 直接按限制宽高拉伸输出，保留透明度
                thumbnail = new BufferedImage(width, height, imageType);
                Graphics2D g = thumbnail.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH), 0, 0, null);
                g.dispose();
            } else {
                // 计算缩放比例
                double scaleWidth = (double) width / originalImage.getWidth();
                double scaleHeight = (double) height / originalImage.getHeight();
                double scaleFactor = Math.max(scaleWidth, scaleHeight); // 选择较大的缩放因子

                // 等比例缩放，保留透明度
                BufferedImage scaledImage = new BufferedImage(
                        (int) (originalImage.getWidth() * scaleFactor),
                        (int) (originalImage.getHeight() * scaleFactor),
                        imageType
                );
                Graphics2D g = scaledImage.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(originalImage, 0, 0, scaledImage.getWidth(), scaledImage.getHeight(), null);
                g.dispose();

                // 计算裁剪区域的起始位置
                int x = 0, y = 0;
                switch (cropPosition) {
                    case TOP_LEFT:
                        x = 0;
                        y = 0;
                        break;
                    case TOP_RIGHT:
                        x = scaledImage.getWidth() - width;
                        y = 0;
                        break;
                    case BOTTOM_LEFT:
                        x = 0;
                        y = scaledImage.getHeight() - height;
                        break;
                    case BOTTOM_RIGHT:
                        x = scaledImage.getWidth() - width;
                        y = scaledImage.getHeight() - height;
                        break;
                    case CENTER:
                    default:
                        x = (scaledImage.getWidth() - width) / 2;
                        y = (scaledImage.getHeight() - height) / 2;
                        break;
                }

                // 创建最终的缩略图，保留透明度
                thumbnail = new BufferedImage(width, height, imageType);
                Graphics2D gFinal = thumbnail.createGraphics();
                gFinal.drawImage(scaledImage.getSubimage(x, y, width, height), 0, 0, width, height, null);
                gFinal.dispose();
            }

            // 获取输出图像格式
            String formatName = getImageFormat(inputImagePath);
            if (!outputImagePath.contains(".")) {
                outputImagePath += "." + formatName;
            }

            // 保存缩略图
            writeImage(thumbnail, formatName, outputImagePath, quality);
            return outputImagePath;

        } catch (IOException e) {
            System.err.println("处理图片时发生错误: " + e.getMessage());
            return "";
        }
    }

    private static void writeImage(BufferedImage image, String formatName, String outputImagePath, float quality) throws IOException {
        // 保存图像
        if (formatName.equalsIgnoreCase("webp") || formatName.equalsIgnoreCase("png")) {
            // 使用 ImageIO 保存 WebP 或 PNG 格式，保留透明度
            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName(formatName);
            if (writers.hasNext()) {
                ImageWriter writer = writers.next();
                try (ImageOutputStream ios = ImageIO.createImageOutputStream(new File(outputImagePath))) {
                    writer.setOutput(ios);
                    writer.write(image);
                }
                writer.dispose();
            }
        } else {
            ImageIO.write(image, formatName, new File(outputImagePath));
        }
    }

    /**
     * 根据文件路径获取图像格式
     *
     * @param imagePath 图像路径
     * @return 图像格式（如 "jpg", "png", "webp"）
     */
    private static String getImageFormat(String imagePath) {
        String format = "jpg"; // 默认格式
        if (imagePath.endsWith(".png")) {
            format = "png";
        } else if (imagePath.endsWith(".gif")) {
            format = "gif";
        } else if (imagePath.endsWith(".bmp")) {
            format = "bmp";
        } else if (imagePath.endsWith(".webp")) {
            format = "webp";
        } else if (imagePath.endsWith(".psd")) {
            format = "png"; // 默认将 PSD 保存为 PNG 格式缩略图
        }
        return format;
    }












//
//    /**
//     * 枚举类型
//     * 生成缩略图的位置
//     */
//    public enum CropPosition {
//        CENTER,
//        TOP_LEFT,
//        TOP_RIGHT,
//        BOTTOM_LEFT,
//        BOTTOM_RIGHT
//    }
//
//    /**
//     * 生成图像的缩略图
//     *
//     * @param inputImagePath  输入图像路径
//     * @param outputImagePath 输出缩略图路径
//     * @param width           期望输出缩略图的宽度
//     * @param height          期望输出缩略图的高度
//     * @param quality         输出缩略图的质量（0.0 到 1.0）
//     * @param cropPosition    裁剪位置（如 CENTER, TOP_LEFT 等）
//     * @param stretch         是否拉伸图像（true = 拉伸, false = 不拉伸）
//     * @return 如果成功返回输出图片路径，失败返回空字符串
//     */
//    public static String generateThumbnail(String inputImagePath, String outputImagePath, int width, int height, float quality, CropPosition cropPosition, Boolean stretch) {
//        try {
//            // 读取原图，确保支持透明通道
//            BufferedImage originalImage = ImageIO.read(new File(inputImagePath));
//            // 检查是否存在 Alpha 通道 (透明度)
//            boolean hasAlpha = originalImage.getColorModel().hasAlpha();
//            BufferedImage thumbnail;
//            if (Boolean.TRUE.equals(stretch)) {
//                // 直接按限制宽高拉伸输出
//                // 如果原图有透明通道，则使用 TYPE_INT_ARGB，否则使用 TYPE_INT_RGB
//                thumbnail = new BufferedImage(width, height, hasAlpha ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
//                Graphics2D g = thumbnail.createGraphics();
//                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
//                g.drawImage(originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH), 0, 0, null);
//                g.dispose();
//            } else {
//                // 计算缩放比例
//                double scaleWidth = (double) width / originalImage.getWidth();
//                double scaleHeight = (double) height / originalImage.getHeight();
//                double scaleFactor = Math.max(scaleWidth, scaleHeight); // 选择较大的缩放因子
//
////                // 等比例缩放
////                BufferedImage scaledImage = new BufferedImage(
////                        (int) (originalImage.getWidth() * scaleFactor),
////                        (int) (originalImage.getHeight() * scaleFactor),
////                        BufferedImage.TYPE_INT_RGB
////                );
//
//                // 等比例缩放
//                BufferedImage scaledImage = new BufferedImage(
//                        (int) (originalImage.getWidth() * scaleFactor),
//                        (int) (originalImage.getHeight() * scaleFactor),
//                        hasAlpha ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB
//                );
//
//
//                Graphics2D g = scaledImage.createGraphics();
//                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
//                g.drawImage(originalImage, 0, 0, scaledImage.getWidth(), scaledImage.getHeight(), null);
//                g.dispose();
//
//                // 计算裁剪区域的起始位置
//                int x = 0, y = 0;
//                switch (cropPosition) {
//                    case TOP_LEFT:
//                        x = 0;
//                        y = 0;
//                        break;
//                    case TOP_RIGHT:
//                        x = scaledImage.getWidth() - width;
//                        y = 0;
//                        break;
//                    case BOTTOM_LEFT:
//                        x = 0;
//                        y = scaledImage.getHeight() - height;
//                        break;
//                    case BOTTOM_RIGHT:
//                        x = scaledImage.getWidth() - width;
//                        y = scaledImage.getHeight() - height;
//                        break;
//                    case CENTER:
//                    default:
//                        x = (scaledImage.getWidth() - width) / 2;
//                        y = (scaledImage.getHeight() - height) / 2;
//                        break;
//                }
//
//                // 创建最终的缩略图
//                thumbnail = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
//                Graphics2D gFinal = thumbnail.createGraphics();
//                gFinal.drawImage(scaledImage.getSubimage(x, y, width, height), 0, 0, width, height, null);
//                gFinal.dispose();
//
//
//                // 创建最终的缩略图
//                thumbnail = new BufferedImage(width, height, hasAlpha ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
//                Graphics2D gFinal = thumbnail.createGraphics();
//                gFinal.drawImage(scaledImage.getSub
//
//            }
//
//            // 获取输出图像格式
//            String formatName = getImageFormat(inputImagePath);
//            if (!outputImagePath.contains(".")) {
//                outputImagePath += "." + formatName;
//            }
//
//            // 保存缩略图
//            writeImage(thumbnail, formatName, outputImagePath, quality);
//            return outputImagePath;
//
//        } catch (IOException e) {
//            System.err.println("处理图片时发生错误: " + e.getMessage());
//            return "";
//        }
//    }
//
//    private static void writeImage(BufferedImage image, String formatName, String outputImagePath, float quality) throws IOException {
//        // 保存图像
//        if (formatName.equalsIgnoreCase("webp")) {
//            // 使用 ImageIO 保存 WebP 格式
//            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("webp");
//            if (writers.hasNext()) {
//                ImageWriter writer = writers.next();
//                try (ImageOutputStream ios = ImageIO.createImageOutputStream(new File(outputImagePath))) {
//                    writer.setOutput(ios);
//                    writer.write(image);
//                }
//                writer.dispose();
//            }
//        } else {
//            ImageIO.write(image, formatName, new File(outputImagePath));
//        }
//    }
//
//    /**
//     * 根据文件路径获取图像格式
//     *
//     * @param imagePath 图像路径
//     * @return 图像格式（如 "jpg", "png", "webp"）
//     */
//    private static String getImageFormat(String imagePath) {
//        String format = "jpg"; // 默认格式
//        if (imagePath.endsWith(".png")) {
//            format = "png";
//        } else if (imagePath.endsWith(".gif")) {
//            format = "gif";
//        } else if (imagePath.endsWith(".bmp")) {
//            format = "bmp";
//        } else if (imagePath.endsWith(".webp")) {
//            format = "webp";
//        }else if (imagePath.endsWith(".psd")) {
//            format = "png"; // 默认将 PSD 保存为 PNG 格式缩略图
//        }
//        return format;
//    }


}
