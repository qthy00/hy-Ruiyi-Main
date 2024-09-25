package cn.iocoder.yudao.module.system.tools.images;

import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.geometry.Positions;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * @author hy-yfd
 * @date 2024/9/24 5:27
 * 代码说明：
 *  1。给图片添加水印
 */

public class imagesWatermark_ {


    // 示例调用
    public static void main(String[] args) {

        // 参数：原图路径，水印图路径，输出路径，图片宽高，透明度，图片质量，水印位置
        String result = addWatermarkAndFitToSize(
                "D:\\temp\\2.png",   // 原图路径
                "D:\\temp\\ico.png",   // 水印图片路径
                "D:\\temp\\22.png",  // 输出图片路径
                800, 600,  // 输出图片的宽和高
                0.5f,      // 水印透明度 (0.0 - 1.0)
                0.8f,      // 输出图片质量 (0.0 - 1.0)
                Positions.BOTTOM_RIGHT  // 水印位置
        );

        // 根据结果判断处理是否成功
        if (!result.isEmpty()) {
            System.out.println("水印添加并裁剪成功，图片保存至: " + result);
        } else {
            System.out.println("水印添加或裁剪失败。");
        }

//        // 参数：原图路径，水印图路径，输出路径，图片宽高，透明度，图片质量，水印位置
//        String result = addWatermarkAndCropAfterScaling(
//                "D:\\temp\\1.png",   // 原图路径
//                "D:\\temp\\ico.png",   // 水印图片路径
//                "D:\\temp\\11.png",  // 输出图片路径
//                400, 600,  // 输出图片的宽和高
//                0.5f,  // 水印透明度 (0.0 - 1.0)
//                0.8f,  // 输出图片质量 (0.0 - 1.0)
//                Positions.BOTTOM_RIGHT,  // 水印位置
//                Positions.CENTER         // 裁剪起始位置（如从中心裁剪）
//
//                /**
//                 * 水印位置：
//                 *  Positions.BOTTOM_RIGHT（右下角）
//                 *  Positions.BOTTOM_CENTER（正下角）
//                 *  Positions.BOTTOM_LEFT（左下角）
//                 */
//
//                /**
//                 * 裁剪区域：
//                 *  Positions.CENTER（从中心裁剪）
//                 *  Positions.BOTTOM_CENTER（正下角）
//                 */
//        );
//
//        // 根据结果判断处理是否成功
//        if (!result.isEmpty()) {
//            System.out.println("水印添加并裁剪成功，图片保存至: " + result);
//        } else {
//            System.out.println("水印添加或裁剪失败。");
//        }
    }


    /**
     * 给图片添加水印，并在缩放后进行裁剪
     *
     * @param inputImagePath    原图路径
     * @param watermarkImagePath 水印图片路径
     * @param outputImagePath   输出图片路径
     * @param width             期望输出的图片宽度
     * @param height            期望输出的图片高度
     * @param transparency      水印透明度（0.0f 完全透明 - 1.0f 完全不透明）
     * @param quality           输出图片质量（0.0 低质量 - 1.0 高质量）
     * @param watermarkPosition 水印位置（使用 Thumbnailator 的 Positions 枚举类）
     * @param cropPosition      裁剪起始位置（如从中心裁剪，从左上角裁剪等）
     * @return 如果成功返回输出图片路径，失败返回空字符串
     */
    public static String addWatermarkAndCropAfterScaling(
            String inputImagePath,
            String watermarkImagePath,
            String outputImagePath,
            int width,
            int height,
            float transparency,
            float quality,
            Positions watermarkPosition,
            Positions cropPosition) {

        try {
            // 读取原图
            BufferedImage originalImage = ImageIO.read(new File(inputImagePath));

            // 获取原图宽高
            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();

            // 计算宽高比，先等比例缩放
            double scaleWidth = (double) width / originalWidth;
            double scaleHeight = (double) height / originalHeight;
            double scaleFactor = Math.max(scaleWidth, scaleHeight);  // 取较大的缩放因子

            int scaledWidth = (int) (originalWidth * scaleFactor);
            int scaledHeight = (int) (originalHeight * scaleFactor);

            // 读取水印图片
            BufferedImage watermarkImage = ImageIO.read(new File(watermarkImagePath));

            // 第一步：先将原图等比例缩放到大于或等于目标尺寸
            BufferedImage scaledImage = Thumbnails.of(originalImage)
                    .size(scaledWidth, scaledHeight)
                    .asBufferedImage(); // 将缩放后的图像作为 BufferedImage 获取

            // 第二步：对缩放后的图像进行裁剪，并添加水印
            Thumbnails.of(scaledImage)
                    // 进行裁剪，裁剪宽高为用户指定的宽高，裁剪起始位置为 cropPosition
                    .sourceRegion(cropPosition, width, height)
                    // 设置输出图片的大小
                    .size(width, height)
                    // 添加水印，设置水印位置和透明度
                    .watermark(watermarkPosition, watermarkImage, transparency)
                    // 设置输出图片质量
                    .outputQuality(quality)
                    // 保存输出图片
                    .toFile(new File(outputImagePath));

            // 如果处理成功，返回输出图片路径
            return outputImagePath;

        } catch (IOException e) {
            // 捕获异常，打印错误信息，并返回空字符串
            System.err.println("处理图片时发生错误: " + e.getMessage());
            return "";
        }
    }



    /**
     * 给图片添加水印，并在缩放后进行裁剪，确保图片整体完整显示，输出图像大小固定。
     *
     * @param inputImagePath    原图路径
     * @param watermarkImagePath 水印图片路径
     * @param outputImagePath   输出图片路径
     * @param width             期望输出的图片宽度
     * @param height            期望输出的图片高度
     * @param transparency      水印透明度（0.0f 完全透明 - 1.0f 完全不透明）
     * @param quality           输出图片质量（0.0 低质量 - 1.0 高质量）
     * @param watermarkPosition 水印位置（使用 Thumbnailator 的 Positions 枚举类）
     * @return 如果成功返回输出图片路径，失败返回空字符串
     */
    public static String addWatermarkAndFitToSize(
            String inputImagePath,
            String watermarkImagePath,
            String outputImagePath,
            int width,
            int height,
            float transparency,
            float quality,
            Positions watermarkPosition) {

        try {
            // 读取原图
            BufferedImage originalImage = ImageIO.read(new File(inputImagePath));

            // 读取水印图片
            BufferedImage watermarkImage = ImageIO.read(new File(watermarkImagePath));

            // 第一步：根据指定宽高，先对图片进行等比例缩放
            // 如果原图的宽高比与目标宽高不匹配，图片将适应目标大小，并居中填充空白区域
            Thumbnails.of(originalImage)
                    .size(width, height)  // 按目标尺寸进行缩放
                    .keepAspectRatio(true) // 保持宽高比，避免拉伸
                    .crop(Positions.CENTER) // 如果缩放后超出，按中心裁剪
                    .watermark(watermarkPosition, watermarkImage, transparency) // 添加水印
                    .outputQuality(quality) // 设置输出质量
                    .toFile(new File(outputImagePath)); // 保存到输出文件

            // 返回输出路径
            return outputImagePath;

        } catch (IOException e) {
            // 捕获异常，打印错误信息，并返回空字符串
            System.err.println("处理图片时发生错误: " + e.getMessage());
            return "";
        }
    }



}
