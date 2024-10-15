package cn.iocoder.yudao.module.system.tools.images;

import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.geometry.Position;
import net.coobird.thumbnailator.geometry.Positions;


import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import java.awt.Point;
import java.io.FileOutputStream;
import java.util.Iterator;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;


/**
 * @author hy-yfd
 * @date 2024/9/24 5:27
 * 代码说明：
 * 1。给图片添加水印。
 * 2。除了常规的图像格式以外，已完善支持webp，tif，bmp，等
 * 3。参数outputImagePath输出图片路径，如果为指定图片格式，则自动按照原图片格式输出。
 * 4。
 * Ps：后续可能的优化方向：
 * 1。根据原图尺寸不同，使用不同的水印文件。避免导致水印过大或过小。
 * 2。
 */

public class HyImagesWatermark_ {

    // 示例调用
    public static void main(String[] args) {

        /** 参数：原图路径，水印图路径，输出路径，图片宽高，透明度，图片质量，水印位置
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
         */

        /** 参数：原图路径，水印图路径，输出路径，图片宽高，透明度，图片质量，水印位置 */
        String result = addWatermark(
                "D:\\temp\\1.jpg",   // 原图路径
                "D:\\temp\\ico.png",   // 水印图片路径
                "D:\\temp\\666",  // 输出图片路径
                800, 500,  // 输出图片的宽和高
                0.68f,  // 水印透明度 (0.0 - 1.0)
                0.8f,  // 输出图片质量 (0.0 - 1.0)
                null,   // 水印位置
                Positions.CENTER         // 裁剪起始位置（如从中心裁剪）

                /**
                 * 水印位置：
                 *  Positions.TOP_CENTER（正上方）
                 *  Positions.TOP_RIGHT（右上方）
                 *  Positions.TOP_LEFT（左上方）
                 *  Positions.CENTER（正中心）
                 *  Positions.CENTER_RIGHT（中右方）
                 *  Positions.CENTER_LEFT（中左方）
                 *  Positions.BOTTOM_RIGHT（右下角）
                 *  Positions.BOTTOM_CENTER（正下角）
                 *  Positions.BOTTOM_LEFT（左下角）
                 */

                /**
                 * 裁剪区域：
                 *  Positions.CENTER（从中心裁剪）
                 *  Positions.BOTTOM_CENTER（正下角）
                 */
        );

        // 根据结果判断处理是否成功
        if (!result.isEmpty()) {
            System.out.println("水印添加并裁剪成功，图片保存至: " + result);
        } else {
            System.out.println("水印添加或裁剪失败。");
        }
    }


    /**
     * 给图片添加水印，并在缩放后进行裁剪（带像素限制，常用推荐）
     *
     * @param inputImagePath     原图路径
     * @param watermarkImagePath 水印图片路径
     * @param outputImagePath    输出图片路径
     * @param width              期望输出的图片宽度
     * @param height             期望输出的图片高度
     * @param transparency       水印透明度（0.0f 完全透明 - 1.0f 完全不透明）
     * @param quality            输出图片质量（0.0 低质量 - 1.0 高质量）
     * @param watermarkPosition  水印位置，如果传递 null 则使用随机位置
     * @param cropPosition       裁剪起始位置（如从中心裁剪，从左上角裁剪等）
     * @return 如果成功返回输出图片路径，失败返回空字符串
     */
    public static String addWatermark(
            String inputImagePath,
            String watermarkImagePath,
            String outputImagePath,
            int width,
            int height,
            float transparency,
            float quality,
            Position watermarkPosition, // 可以为 null
            Positions cropPosition) {

        try {
            // 检查文件路径有效性
            File inputFile = new File(inputImagePath);
            if (!inputFile.exists() || !inputFile.isFile()) {
                throw new IOException("输入图片文件不存在: " + inputImagePath);
            }

            File watermarkFile = new File(watermarkImagePath);
            if (!watermarkFile.exists() || !watermarkFile.isFile()) {
                throw new IOException("水印图片文件不存在: " + watermarkImagePath);
            }

            // 读取原图
            BufferedImage originalImage = ImageIO.read(inputFile);
            if (originalImage == null) {
                throw new IOException("无法读取输入图片: " + inputImagePath);
            }

            // 读取原图
//            BufferedImage originalImage = ImageIO.read(new File(inputImagePath));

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
            Thumbnails.Builder<BufferedImage> thumbnailBuilder = Thumbnails.of(scaledImage)
                    // 进行裁剪，裁剪宽高为用户指定的宽高，裁剪起始位置为 cropPosition
                    .sourceRegion(cropPosition, width, height)
                    // 设置输出图片的大小
                    .size(width, height)
                    // 设置输出图片质量
                    .outputQuality(quality);

            // 如果传入的水印位置为 null，则生成随机位置
            if (watermarkPosition == null) {
                watermarkPosition = getRandomPositionForCrop(width, height, watermarkImage);
            }

            // 添加水印
            thumbnailBuilder.watermark(watermarkPosition, watermarkImage, transparency);

            BufferedImage outputImage = thumbnailBuilder.asBufferedImage(); // 获取处理后的图片

            // 获取输入图片的格式
            String formatName = getImageFormat(inputImagePath);

            // 如果输出路径没有指定文件后缀，则使用原图的格式
            if (!outputImagePath.contains(".")) {
                outputImagePath += "." + formatName;
            }

            // 保存为输出图片格式（支持 WebP 格式）
            String outputFormat = getFormatFromPath(outputImagePath);
            if ("webp".equalsIgnoreCase(outputFormat)) {
                saveAsWebP(outputImage, outputImagePath);  // 调用保存WebP格式的方法
            } else {
                ImageIO.write(outputImage, outputFormat, new File(outputImagePath)); // 保存为指定格式
            }

            // 如果处理成功，返回输出图片路径
            return outputImagePath;

        } catch (IOException e) {
            // 捕获异常，打印错误信息，并返回空字符串
            System.err.println("处理图片时发生错误: " + e.getMessage());
            return "";
        }
    }


    /**
     * 获取随机水印位置，但确保水印位于裁剪区域内
     *
     * @param cropWidth  裁剪区域宽度
     * @param cropHeight 裁剪区域高度
     * @param watermark  水印图片
     * @return 返回裁剪区域内的随机水印位置
     */
    private static Position getRandomPositionForCrop(int cropWidth, int cropHeight, BufferedImage watermark) {
        // 获取水印图片的宽高
        int watermarkWidth = watermark.getWidth();
        int watermarkHeight = watermark.getHeight();

        // 计算水印可放置的最大范围（裁剪区域减去水印宽高的区域）
        int maxX = cropWidth - watermarkWidth;
        int maxY = cropHeight - watermarkHeight;

        // 生成随机的水印位置，确保水印不会超出裁剪区域
        Random rand = new Random();
        int x = rand.nextInt(Math.max(1, maxX + 1));  // 随机生成x坐标，范围在[0, maxX]
        int y = rand.nextInt(Math.max(1, maxY + 1));  // 随机生成y坐标，范围在[0, maxY]

        // 返回自定义的随机位置
        return new Position() {
            @Override
            public Point calculate(int enclosingWidth, int enclosingHeight, int width, int height, int insetLeft,
                                   int insetRight, int insetTop, int insetBottom) {
                return new Point(x, y);  // 返回随机生成的x和y坐标
            }
        };
    }


    /**
     * 给图片添加水印，保持原图尺寸输出
     *
     * @param inputImagePath     原图路径
     * @param watermarkImagePath 水印图片路径
     * @param outputImagePath    输出图片路径
     * @param transparency       水印透明度（0.0f 完全透明 - 1.0f 完全不透明）
     * @param quality            输出图片质量（0.0 低质量 - 1.0 高质量）
     * @param watermarkPosition  水印位置，如果传递 null 则使用随机位置
     * @return 如果成功返回输出图片路径，失败返回空字符串
     */
    public static String addWatermark(
            String inputImagePath,
            String watermarkImagePath,
            String outputImagePath,
            float transparency,
            float quality,
            Position watermarkPosition) {

        try {
            // 读取原图
            BufferedImage originalImage = ImageIO.read(new File(inputImagePath));

            // 读取水印图片
            BufferedImage watermarkImage = ImageIO.read(new File(watermarkImagePath));

            // 获取输入图片的格式
            String formatName = getImageFormat(inputImagePath);

            // 如果输出路径没有指定文件后缀，则使用原图的格式
            if (!outputImagePath.contains(".")) {
                outputImagePath += "." + formatName;
            }

            // 第一步：保持原图尺寸不变，直接添加水印
            Thumbnails.Builder<BufferedImage> thumbnailBuilder = Thumbnails.of(originalImage)
                    .size(originalImage.getWidth(), originalImage.getHeight())
                    .outputQuality(quality);

            // 如果传入的水印位置为 null，则生成随机位置
            if (watermarkPosition == null) {
                watermarkPosition = getRandomPositionForImage(originalImage, watermarkImage);
            }

            // 添加水印
            thumbnailBuilder.watermark(watermarkPosition, watermarkImage, transparency);

            BufferedImage outputImage = thumbnailBuilder.asBufferedImage(); // 获取处理后的图片

            // 保存为输出图片格式（支持 WebP 格式）
            String outputFormat = getFormatFromPath(outputImagePath);
            if ("webp".equalsIgnoreCase(outputFormat)) {
                saveAsWebP(outputImage, outputImagePath);  // 调用保存WebP格式的方法
            } else {
                ImageIO.write(outputImage, outputFormat, new File(outputImagePath)); // 保存为指定格式
            }

            // 如果处理成功，返回输出图片路径
            return outputImagePath;

        } catch (IOException e) {
            System.err.println("处理图片时发生错误: " + e.getMessage());
            return "";
        }
    }

    /**
     * 保存 BufferedImage 为 WebP 格式
     *
     * @param image      BufferedImage 对象
     * @param outputPath 保存文件的路径
     * @throws IOException 保存失败抛出异常
     */
    public static void saveAsWebP(BufferedImage image, String outputPath) throws IOException {
        // 确认是否支持 WebP 格式
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("webp");
        if (!writers.hasNext()) {
            throw new IllegalStateException("没有找到支持WebP格式的ImageWriter");
        }

        ImageWriter writer = writers.next();

        // 创建输出流并保存
        try (FileOutputStream fos = new FileOutputStream(outputPath);
             ImageOutputStream ios = ImageIO.createImageOutputStream(fos)) {
            writer.setOutput(ios);
            writer.write(image);
        }
    }

    /**
     * 获取随机水印位置，确保水印位于图像范围内
     *
     * @param originalImage 原图
     * @param watermark     水印图片
     * @return 返回原图内的随机水印位置
     */
    private static Position getRandomPositionForImage(BufferedImage originalImage, BufferedImage watermark) {
        // 获取水印图片的宽高
        int watermarkWidth = watermark.getWidth();
        int watermarkHeight = watermark.getHeight();

        // 计算水印可放置的最大范围（原图减去水印宽高的区域）
        int maxX = originalImage.getWidth() - watermarkWidth;
        int maxY = originalImage.getHeight() - watermarkHeight;

        // 生成随机的水印位置，确保水印不会超出原图区域
        Random rand = new Random();
        int x = rand.nextInt(Math.max(1, maxX + 1));  // 随机生成x坐标，范围在[0, maxX]
        int y = rand.nextInt(Math.max(1, maxY + 1));  // 随机生成y坐标，范围在[0, maxY]

        // 返回自定义的随机位置
        return new Position() {
            @Override
            public Point calculate(int enclosingWidth, int enclosingHeight, int width, int height, int insetLeft,
                                   int insetRight, int insetTop, int insetBottom) {
                return new Point(x, y);  // 返回随机生成的x和y坐标
            }
        };
    }


    /**
     * 获取图片的格式，例如 jpg, png, webp 等
     *
     * @param imagePath 图片路径
     * @return 图片格式
     * @throws IOException
     */
    private static String getImageFormat(String imagePath) throws IOException {
        try (ImageInputStream iis = ImageIO.createImageInputStream(new File(imagePath))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
            if (readers.hasNext()) {
                ImageReader reader = readers.next();
                return reader.getFormatName();
            } else {
                throw new IOException("无法识别图片格式");
            }
        }
    }

    /**
     * 根据文件路径获取文件格式
     *
     * @param imagePath 文件路径
     * @return 文件格式（jpg, png, webp等），如果没有文件后缀返回空字符串
     */
    private static String getFormatFromPath(String imagePath) {
        int lastDotIndex = imagePath.lastIndexOf('.');
        if (lastDotIndex != -1) {
            return imagePath.substring(lastDotIndex + 1);
        }
        return "";
    }


    /**
     * 给图片添加水印，并在缩放后进行裁剪，确保图片整体完整显示，输出图像大小固定。
     *
     * @param inputImagePath     原图路径
     * @param watermarkImagePath 水印图片路径
     * @param outputImagePath    输出图片路径
     * @param width              期望输出的图片宽度
     * @param height             期望输出的图片高度
     * @param transparency       水印透明度（0.0f 完全透明 - 1.0f 完全不透明）
     * @param quality            输出图片质量（0.0 低质量 - 1.0 高质量）
     * @param watermarkPosition  水印位置（使用 Thumbnailator 的 Positions 枚举类）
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
