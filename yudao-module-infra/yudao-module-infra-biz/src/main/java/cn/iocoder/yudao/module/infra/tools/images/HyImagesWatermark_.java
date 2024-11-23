package cn.iocoder.yudao.module.infra.tools.images;

import cn.hutool.core.io.FileUtil;
import cn.iocoder.yudao.module.infra.tools.web.hyGetCode_;
import jakarta.annotation.Resource;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.geometry.Position;
import net.coobird.thumbnailator.geometry.Positions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Random;
import java.awt.Point;
import java.io.FileOutputStream;
import java.util.Iterator;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;

import java.awt.*;
import java.io.*;


/**
 * @author hy-yfd
 * @date 2024/9/24 5:27
 * 代码说明：
 * 1。给图片添加水印。
 * 2。除了常规的图像格式以外，已完善支持webp，tif，bmp，等
 * 3。参数outputImagePath输出图片路径，如果为指定图片格式，则自动按照原图片格式输出。
 * 4。文字水印已支持，目前只能通过字体倍率来调整字体高度，默认为1，则是1倍。代码会自行根据图片的宽高来确定字体的基础高度。
 * 5。文字水印功能暂不支持指定尺寸输出，默认使用原图尺寸输出，如有该需求，则先通过省略图功能裁剪后再执行文字水印添加。
 * 6。
 * Ps：后续可能的优化方向：
 * 1。根据原图尺寸不同，使用不同的水印文件。避免导致水印过大或过小。
 * 2。
 */
public class HyImagesWatermark_ {

    @Value("${qthy.env}")
    private static String env;
    @Value("${qthy.spider.root-url}")
    private static String rootDir;
    @Value("${qthy.spider.access-url}")
    private static String accessUrl;

    // 示例调用
    public static void main(String[] args) {


        /** 测试生成文字水印功能代码
        String inputPath = "D:\\temp\\1.webp";      // 原图路径
        String outputPath = "D:\\temp\\999.png";    // 输出图像路径
        String text = "Sample Watermark";          // 水印文字
        Font font = new Font("Arial", Font.BOLD, 64);  // 水印字体
        Color color = new Color(255, 0, 0);        // 水印颜色（红色）
        float transparency = 0.5f;                 // 水印透明度
        Positions position = Positions.BOTTOM_RIGHT;  // 水印位置
        float quality = 0.9f;                      // 输出质量
        int width = 500;                           // 输出图像宽度
        int height = 250;                          // 输出图像高度

        String result = addTextWatermark(inputPath, outputPath, text, color, null,0.7f, transparency, 0.6f);
        // 根据结果判断处理是否成功
        if (!result.isEmpty()) {
            System.out.println("水印添加并裁剪成功，图片保存至: " + result);
        } else {
            System.out.println("水印添加或裁剪失败。");
        }
         */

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

        /** 参数：原图路径，水印图路径，输出路径，图片宽高，透明度，图片质量，水印位置
         String result = addWatermark(
         "D:\\temp\\1.png",   // 原图路径
         "D:\\temp\\ico.png",   // 水印图片路径
         "D:\\temp\\6126686.png",  // 输出图片路径
         500, 1000,  // 输出图片的宽和高
         0.68f,  // 水印透明度 (0.0 - 1.0)
         0.8f,  // 输出图片质量 (0.0 - 1.0)
         Positions.BOTTOM_RIGHT   // 水印位置
         //                Positions.CENTER         // 裁剪起始位置（如从中心裁剪）
         */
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
         );
         // 根据结果判断处理是否成功
         if (!result.isEmpty()) {
         System.out.println("水印添加并裁剪成功，图片保存至: " + result);
         } else {
         System.out.println("水印添加或裁剪失败。");
         }
         */

        /**
         * 数据流添加水印，调用示例
         *
        // 定义输入输出文件路径
        String inputImagePath = "D:\\temp\\1.png";
        String watermarkImagePath = "D:\\temp\\1.jpg";
        String outputImagePath = "D:\\temp\\111sy.png";

        // 定义处理参数
        int width = 800;                // 输出图像宽度
        int height = 600;               // 输出图像高度
        float transparency = 0.5f;      // 水印透明度
        float quality = 0.8f;           // 输出图像质量
        Position watermarkPosition = null;  // 随机水印位置
        Positions cropPosition = Positions.CENTER;  // 居中裁剪位置

        // 调用 addWatermark 方法
        try (InputStream inputStream = new FileInputStream(inputImagePath);
             OutputStream outputStream = new FileOutputStream(outputImagePath)) {

            // 调用 addWatermark 方法处理图像
            addWatermark(
                    inputStream,
                    watermarkImagePath,
                    outputStream,
                    width,
                    height,
                    transparency,
                    quality,
                    watermarkPosition,
                    cropPosition
            );

            System.out.println("水印添加成功，输出图像保存在：" + outputImagePath);

        } catch (Exception e) {
            System.err.println("处理图片时出错: " + e.getMessage());
        }
         */
    }

    /****************************************** 添加图片水印（数据流） ******************************************/
    /**
     * 添加水印并对图像进行缩放、裁剪处理，支持 WebP 格式输出。
     *
     * @param inputStream        输入图像的输入流
     * @param watermarkImagePath 水印图片文件路径
     * @param outputStream       输出图像的输出流
     * @param width              最终输出图像的宽度
     * @param height             最终输出图像的高度
     * @param transparency       水印透明度 (0.0 - 1.0)
     * @param quality            输出图像质量 (0.0 - 1.0)
     * @param watermarkPosition  水印位置，可为 null 表示随机位置
     * @param cropPosition       裁剪位置
     * @throws IOException       处理图像时的 I/O 异常
     */
    public static void addWatermark(
            InputStream inputStream,
            String watermarkImagePath,
            OutputStream outputStream,
            int width,
            int height,
            float transparency,
            float quality,
            Position watermarkPosition, // 可以为 null
            Positions cropPosition) throws IOException {

        // 读取原始输入图像
        BufferedImage originalImage = ImageIO.read(inputStream);
        if (originalImage == null) {
            throw new IOException("无法读取输入图像数据流");
        }

        // TODO 本地读取水印图片，检查水印文件路径有效性
        //File watermarkFile = new File(watermarkImagePath);
        //if (!watermarkFile.exists() || !watermarkFile.isFile()) {
        //    throw new IOException("水印图片文件不存在: " + watermarkImagePath);
        //}

        byte[] imageBytes;

        if("local".equals(env)){
            // url下载水印图片
            imageBytes = hyGetCode_.downloadImage(watermarkImagePath);
        }else{
            // 替换水印图片地址，获得图片在服务器的本地路径
            String imagePath = watermarkImagePath.replace("https://dd.qthy.cc", "/wwwqthy");
            imageBytes= FileUtil.readBytes(imagePath);
        }

        InputStream watermarkImageStream = new ByteArrayInputStream(imageBytes);
        // 读取水印图像
        BufferedImage watermarkImage = ImageIO.read(watermarkImageStream);




        if (watermarkImage == null) {
            throw new IOException("无法读取水印图像: " + watermarkImagePath);
        }

        // 获取原始图像的宽高
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();

        // 根据宽高比等比例缩放图像
        if (width == 0) {
            width = originalWidth;
        }
        if (height == 0) {
            height = originalHeight;
        }

        double scaleWidth = (double) width / originalWidth;
        double scaleHeight = (double) height / originalHeight;
        double scaleFactor = Math.max(scaleWidth, scaleHeight); // 使用较大缩放因子

        int scaledWidth = (int) (originalWidth * scaleFactor);
        int scaledHeight = (int) (originalHeight * scaleFactor);

        // 第一步：将原图等比例缩放到大于或等于目标尺寸
        BufferedImage scaledImage = Thumbnails.of(originalImage)
                .size(scaledWidth, scaledHeight)
                .asBufferedImage(); // 缩放后的图像

        // 第二步：对缩放后的图像进行裁剪，并添加水印
        Thumbnails.Builder<BufferedImage> thumbnailBuilder = Thumbnails.of(scaledImage)
                .sourceRegion(cropPosition, width, height) // 按指定裁剪区域裁剪
                .size(width, height) // 输出图像的尺寸
                .outputQuality(quality); // 设置图像质量

        // 如果水印位置未指定，则生成随机位置
        if (watermarkPosition == null) {
            watermarkPosition = getRandomPositionForCrop(width, height, watermarkImage);
        }

        // 添加水印
        thumbnailBuilder.watermark(watermarkPosition, watermarkImage, transparency);

        BufferedImage outputImage = thumbnailBuilder.asBufferedImage(); // 获取处理后的图像

        // 获取输入图像的格式名称
        String formatName = "png"; // 默认格式为 PNG
        saveAsWebPOrDefault(outputImage, outputStream, formatName);
    }
    /**
     * 根据输出格式保存图像，支持 WebP 格式。
     *
     * @param image       要保存的图像
     * @param outputStream 输出图像的输出流
     * @param formatName  输出图像的格式名称
     * @throws IOException 保存时的 I/O 异常
     */
    public static void saveAsWebPOrDefault(BufferedImage image, OutputStream outputStream, String formatName) throws IOException {
        if ("webp".equalsIgnoreCase(formatName)) {
            saveAsWebP(image, outputStream);
        } else {
            ImageIO.write(image, formatName, outputStream);
        }
    }

    /**
     * 将图像保存为 WebP 格式。
     *
     * @param image        要保存的图像
     * @param outputStream 输出流
     * @throws IOException 保存时的 I/O 异常
     */
    public static void saveAsWebP(BufferedImage image, OutputStream outputStream) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("webp");
        if (!writers.hasNext()) {
            throw new IllegalStateException("没有找到支持WebP格式的ImageWriter");
        }

        ImageWriter writer = writers.next();
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(outputStream)) {
            writer.setOutput(ios);
            writer.write(image);
        }
    }


    /****************************************** 添加图片水印（路径版） ******************************************/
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
            if(width == 0 || height == 0) {
                width = originalWidth;
                height = originalHeight;
            }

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
     * 简易模式从图像正中心截取缩略图，严格按照参数宽高裁剪。
     * 不支持判断输出格式，不支持随机水印位置，代码执行效率高一倍。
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
    public static String addWatermark(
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


    /****************************************** 添加文字水印（路径版） ******************************************/
    /**
     * 添加文字水印到图像，并支持输出WebP格式。
     *
     * @param inputImagePath     输入图像路径
     * @param outputImagePath    输出图像路径
     * @param text               文字水印内容
     * @param color              文字颜色
     * @param position           文字水印位置，若为 null 则随机位置
     * @param fontSizeMultiplier 字体大小倍率，默认值为1
     * @param transparency       文字透明度（0.0 - 1.0）
     * @param quality            输出图像质量（0.0 - 1.0）
     * @return 输出图像路径
     */
    public static String addTextWatermark(
            String inputImagePath,
            String outputImagePath,
            String text,
            Color color,
            Positions position,
            float fontSizeMultiplier,
            float transparency,
            float quality) {

        try {
            // 读取原图
            BufferedImage originalImage = ImageIO.read(new File(inputImagePath));

            // 动态调整字体大小，根据图片的宽高综合设置合适的字体
            Font font = getAdaptiveFont(originalImage, text, fontSizeMultiplier);

            // 创建一个和原图大小一样的图像，用来绘制水印
            BufferedImage watermarkedImage = new BufferedImage(
                    originalImage.getWidth(),
                    originalImage.getHeight(),
                    BufferedImage.TYPE_INT_ARGB);

            // 创建图像画布
            Graphics2D g2d = watermarkedImage.createGraphics();

            // 将原图绘制到水印画布上
            g2d.drawImage(originalImage, 0, 0, null);

            // 设置水印文字的透明度
            AlphaComposite alpha = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, transparency);
            g2d.setComposite(alpha);

            // 设置水印文字的字体和颜色
            g2d.setFont(font);
            g2d.setColor(color);

            // 获取文字水印的位置，如果为 null 则生成随机位置
            FontMetrics fontMetrics = g2d.getFontMetrics();
            int textWidth = fontMetrics.stringWidth(text);
            int textHeight = fontMetrics.getHeight();

            Point textPosition;
            if (position == null) {
                // 如果位置为空，生成随机位置
                textPosition = getRandomPosition(originalImage.getWidth(), originalImage.getHeight(), textWidth, textHeight);
            } else {
                // 如果提供了固定位置，计算位置
                textPosition = calculateTextPosition(originalImage.getWidth(), originalImage.getHeight(), textWidth, textHeight, position);
            }

            // 绘制文字水印
            g2d.drawString(text, textPosition.x, textPosition.y);

            // 释放图形资源
            g2d.dispose();

            // 使用 Thumbnailator 保存图像
            Thumbnails.of(watermarkedImage)
                    .size(originalImage.getWidth(), originalImage.getHeight()) // 使用原图宽高
                    .outputQuality(quality) // 设置输出质量
                    .toFile(new File(outputImagePath)); // 输出到文件

            return outputImagePath;

        } catch (IOException e) {
            System.err.println("处理图片时发生错误: " + e.getMessage());
            return "";
        }
    }


    /****************************************** 添加图片水印（数据流） ******************************************/
    /**
     * 添加文字水印到图像，并支持输出WebP格式。
     *
     * @param inputStream        输入图像的输入流
     * @param text               文字水印内容
     * @param color              文字颜色
     * @param position           文字水印位置，若为 null 则随机位置
     * @param fontSizeMultiplier 字体大小倍率，默认值为1
     * @param transparency       文字透明度（0.0 - 1.0）
     * @param quality            输出图像质量（0.0 - 1.0）
     */
    public static void addTextWatermark(
            InputStream inputStream,
            OutputStream outputStream,
            String text,
            Color color,
            Positions position,
            float fontSizeMultiplier,
            float transparency,
            float quality,
            String formatName) {

        try {
            // 读取原图
            BufferedImage originalImage = ImageIO.read(inputStream);
            if (originalImage == null) {
                throw new IOException("无法读取输入图像数据流");
            }

            // 动态调整字体大小，根据图片的宽高综合设置合适的字体
            Font font = getAdaptiveFont(originalImage, text, fontSizeMultiplier);

            // 创建一个和原图大小一样的图像，用来绘制水印
            BufferedImage watermarkedImage = new BufferedImage(
                    originalImage.getWidth(),
                    originalImage.getHeight(),
                    BufferedImage.TYPE_INT_ARGB);

            // 创建图像画布
            Graphics2D g2d = watermarkedImage.createGraphics();

            // 将原图绘制到水印画布上
            g2d.drawImage(originalImage, 0, 0, null);

            // 设置水印文字的透明度
            AlphaComposite alpha = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, transparency);
            g2d.setComposite(alpha);

            // 设置水印文字的字体和颜色
            g2d.setFont(font);
            g2d.setColor(color);

            // 获取文字水印的位置，如果为 null 则生成随机位置
            FontMetrics fontMetrics = g2d.getFontMetrics();
            int textWidth = fontMetrics.stringWidth(text);
            int textHeight = fontMetrics.getHeight();

            Point textPosition;
            if (position == null) {
                // 如果位置为空，生成随机位置
                textPosition = getRandomPosition(originalImage.getWidth(), originalImage.getHeight(), textWidth, textHeight);
            } else {
                // 如果提供了固定位置，计算位置
                textPosition = calculateTextPosition(originalImage.getWidth(), originalImage.getHeight(), textWidth, textHeight, position);
            }

            // 绘制文字水印
            g2d.drawString(text, textPosition.x, textPosition.y);

            // 释放图形资源
            g2d.dispose();

            // 使用 Thumbnailator 保存图像
            Thumbnails.Builder<BufferedImage> thumbnailBuilder = Thumbnails.of(watermarkedImage)
                    .size(originalImage.getWidth(), originalImage.getHeight()) // 使用原图宽高
                    .outputQuality(quality); // 设置输出质量

            if(formatName == null){
                formatName = "png"; // 默认格式为 PNG
            }

            thumbnailBuilder.outputFormat(formatName).toOutputStream(outputStream);

        } catch (IOException e) {
            System.err.println("处理图片时发生错误: " + e.getMessage());
        }

    }

    /**
     * 根据图片的宽和高来动态计算字体大小，并使用字体大小倍率进行调整。
     *
     * @param image             原图像
     * @param text              文字水印内容
     * @param fontSizeMultiplier 字体大小倍率，用户可以调节字体大小
     * @return 返回适应图片大小的字体
     */
    private static Font getAdaptiveFont(BufferedImage image, String text, float fontSizeMultiplier) {
        int imageWidth = image.getWidth();
        int imageHeight = image.getHeight();

        // 假设字体的初始大小为图片高度的 10% 或宽度的 10%，取较小值
        int baseFontSize = (int) (Math.min(imageWidth, imageHeight) * 0.1);

        // 根据字体长度计算需要调整的大小
        int expectedTextWidth = text.length() * baseFontSize / 2;  // 简单估算每个字符占用的宽度

        // 如果文字宽度大于图片宽度的一定比例，缩小字体
        if (expectedTextWidth > imageWidth * 0.8) {
            baseFontSize = (int) (baseFontSize * (imageWidth * 0.8 / expectedTextWidth));
        }

        // 根据倍率调整字体大小
        int finalFontSize = (int) (baseFontSize * fontSizeMultiplier);

        // 返回调整后的字体
        return new Font("Dialog", Font.BOLD, finalFontSize);
    }

    /**
     * 随机生成水印的具体像素位置，确保水印不会超出图像范围。
     *
     * @param imageWidth  图片的宽度
     * @param imageHeight 图片的高度
     * @param textWidth   水印文字的宽度
     * @param textHeight  水印文字的高度
     * @return 随机生成的水印位置坐标
     */
    private static Point getRandomPosition(int imageWidth, int imageHeight, int textWidth, int textHeight) {
        // 确保水印不会超出图片的边界
        int maxX = imageWidth - textWidth;
        int maxY = imageHeight - textHeight;

        // 生成随机坐标
        int x = (int) (Math.random() * maxX); // 随机生成x坐标
        int y = (int) (Math.random() * maxY); // 随机生成y坐标

        return new Point(x, y); // 返回随机位置坐标
    }

    /**
     * 计算水印文本的坐标位置
     *
     * @param imageWidth  图片宽度
     * @param imageHeight 图片高度
     * @param textWidth   文字宽度
     * @param textHeight  文字高度
     * @param position    水印位置
     * @return 返回绘制文字的坐标
     */
    private static Point calculateTextPosition(int imageWidth, int imageHeight, int textWidth, int textHeight, Positions position) {
        int x = 0, y = 0;

        switch (position) {
            case TOP_LEFT:
                x = 10;
                y = textHeight;
                break;
            case TOP_RIGHT:
                x = imageWidth - textWidth - 10;
                y = textHeight;
                break;
            case BOTTOM_LEFT:
                x = 10;
                y = imageHeight - 10;
                break;
            case BOTTOM_RIGHT:
                x = imageWidth - textWidth - 10;
                y = imageHeight - 10;
                break;
            case CENTER:
            default:
                x = (imageWidth - textWidth) / 2;
                y = (imageHeight + textHeight) / 2;
                break;
        }

        return new Point(x, y);
    }

}
