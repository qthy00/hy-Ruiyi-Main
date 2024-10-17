package cn.iocoder.yudao.module.system.tools.images;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/**
 * @author hy-yfd
 * @date 2024/10/17 11:51
 * 代码说明：
 * 1。该类主要用于清理图像文件。主要有NN个功能。
 * CleanValidImages：三个重载方法。
 * 1）传入单个文件路径，判断是否纯色或全透明。返回bool类型。
 * 2）传入 BufferedImage 类型，判断是否纯色或全透明。返回bool类型。
 * 3）传入图像路径集合 List<String> 判断是否纯色或全透明。 返回List<String> 有效的图片路径集合。
 * cleanImage：主要用于将图片周边空白和纯色区域清除。目前测试可以正常执行。未完整完成，还需要考虑返回类型和限制大小。
 *
 */


public class HyImagesClean_ {

    public static void main(String[] args) {
        /** 过滤无效图片文件 测试调用
         List<String> imagePaths = new ArrayList<>();
         imagePaths.add("D:/temp/1/1.jpeg");
         imagePaths.add("D:/temp/1/2.gif");
         imagePaths.add("D:/temp/1/3.jpg");
         imagePaths.add("D:/temp/1/4.jpeg");
         imagePaths.add("D:/temp/1/5.jpeg");
         imagePaths.add("D:/temp/1/6.png");
         imagePaths.add("D:/temp/1/7.png");
         imagePaths.add("D:/temp/1/8.jpg");
         imagePaths.add("D:/temp/1/9.png");
         // 调用过滤方法
         List<String> validImages = CleanListImages(imagePaths)
         // 输出有效图片路径
         System.out.println("有效图片文件：");
         for (String imagePath : validImages) {
         System.out.println(imagePath);
         }
         */

        /** 测试单张图片 是否无效。 返回bool类型
         String imagePath = "D:/temp/1/7.png";
         // 调用isValidImage方法，判断是否是有效图片
         boolean isValid = CleanValidImages(imagePath);
         // 输出结果
         if (isValid) {
         System.out.println(imagePath + " 是有效图片");
         } else {
         System.out.println(imagePath + " 是无效图片（纯色或全透明）");
         }
         */

        /** 将参数改为 BufferedImage 类型 直接对内存中的图像对象进行处理，而不需要再读取文件。
         BufferedImage image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
         // 填充图片为纯色，方便测试（如白色）
         for (int x = 0; x < 100; x++) {
         for (int y = 0; y < 100; y++) {
         image.setRGB(x, y, 0xFFFFFFFF); // 设置白色
         }
         }
         // 调用 isValidImage 方法，判断内存中的图片是否是有效图片
         boolean isValid = CleanValidImages(image);
         // 输出结果
         System.out.println(isValid);
         */


        /** */
        try {
            // 读取图片文件
            BufferedImage image = ImageIO.read(new File("D:/temp/1/a.jpg"));

            // 设置颜色容差，例如 20 表示RGB颜色可以有±20的容差范围
            int tolerance = 20;

            // 调用 cleanImage 方法，清除边缘颜色范围内的区域，裁剪有效区域
            BufferedImage cleanedImage = cleanImage(image, tolerance);

            // 保存处理后的图片
            ImageIO.write(cleanedImage, "jpg", new File("D:/temp/1/11111.jpg"));

            System.out.println("图片处理完成，已保存为 cleaned_image.jpg");
        } catch (IOException e) {
            e.printStackTrace();
        }

    }



    public static BufferedImage cleanImage(BufferedImage image, int tolerance) {
        int width = image.getWidth();
        int height = image.getHeight();

        // 初始化有效区域边界
        int left = 0, right = width - 1, top = 0, bottom = height - 1;

        // 获取基准颜色（通常是左上角第一个像素的颜色）
        int baseColor = image.getRGB(0, 0);

        // 从左到右扫描
        outerLoop:
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (!isSimilarColor(image.getRGB(x, y), baseColor, tolerance)) {
                    left = x;
                    break outerLoop;
                }
            }
        }

        // 从右到左扫描
        outerLoop:
        for (int x = width - 1; x >= 0; x--) {
            for (int y = 0; y < height; y++) {
                if (!isSimilarColor(image.getRGB(x, y), baseColor, tolerance)) {
                    right = x;
                    break outerLoop;
                }
            }
        }

        // 从上到下扫描
        outerLoop:
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (!isSimilarColor(image.getRGB(x, y), baseColor, tolerance)) {
                    top = y;
                    break outerLoop;
                }
            }
        }

        // 从下到上扫描
        outerLoop:
        for (int y = height - 1; y >= 0; y--) {
            for (int x = 0; x < width; x++) {
                if (!isSimilarColor(image.getRGB(x, y), baseColor, tolerance)) {
                    bottom = y;
                    break outerLoop;
                }
            }
        }

        // 裁剪到有效区域
        int newWidth = right - left + 1;
        int newHeight = bottom - top + 1;
        return image.getSubimage(left, top, newWidth, newHeight);
    }

    // 判断两个像素颜色是否在给定的容差范围内
    private static boolean isSimilarColor(int rgb1, int rgb2, int tolerance) {
        int r1 = (rgb1 >> 16) & 0xff;
        int g1 = (rgb1 >> 8) & 0xff;
        int b1 = rgb1 & 0xff;

        int r2 = (rgb2 >> 16) & 0xff;
        int g2 = (rgb2 >> 8) & 0xff;
        int b2 = rgb2 & 0xff;

        return Math.abs(r1 - r2) <= tolerance &&
                Math.abs(g1 - g2) <= tolerance &&
                Math.abs(b1 - b2) <= tolerance;
    }








    /**
     * 判断内存中的图片对象是否为有效图片（不是纯色且不是全透明）
     * 直接对内存中的图像对象进行处理，而不需要再读取文件。
     *
     * @param image 内存中的 BufferedImage 对象
     * @return 如果图片有效（不是纯色也不是全透明），返回true；否则返回false
     */
    public static boolean CleanValidImages(BufferedImage image) {
        // 如果图片为 null，直接返回 false
        if (image == null) {
            System.err.println("图片对象为空");
            return false;
        }
        // 如果图片不是纯色且不是全透明，则认为是有效图片
        return !isSolidColor(image) && !isTransparent(image);
    }


    /**
     * 判断单个图片文件是否为有效图片（不是纯色且不是全透明）
     *
     * @param imagePath 图片的文件路径
     * @return 如果图片有效（不是纯色也不是全透明），返回true；否则返回false
     */
    public static boolean CleanValidImages(String imagePath) {
        try {
            // 读取图片
            BufferedImage image = ImageIO.read(new File(imagePath));
            // 如果无法读取图片，则认为无效
            if (image == null) {
                System.err.println("无法读取图片: " + imagePath);
                return false;
            }
            // 如果图片不是纯色且不是全透明，则认为是有效图片
            return !isSolidColor(image) && !isTransparent(image);
        } catch (IOException e) {
            // 捕获IO异常，返回false
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 筛选有效图片，去除纯色和全透明图片
     *
     * @param imagePaths 图片路径列表，列表中的每一项为图片的完整路径
     * @return 返回过滤后的有效图片路径列表，不包含纯色和全透明图片
     */
    public static List<String> CleanValidImages(List<String> imagePaths) {
        // 创建一个列表用于存储有效的图片路径
        List<String> validImages = new ArrayList<>();

        // 遍历图片路径列表
        for (String imagePath : imagePaths) {
            try {
                // 读取图片
                BufferedImage image = ImageIO.read(new File(imagePath));

                // 如果无法读取图片，输出错误信息并跳过此图片
                if (image == null) {
                    System.err.println("无法读取图片: " + imagePath);
                    continue;
                }

                // 检查图片是否既不是纯色，也不是全透明
                if (!isSolidColor(image) && !isTransparent(image)) {
                    // 添加有效图片到列表
                    validImages.add(imagePath);
                }

            } catch (IOException e) {
                // 捕获IO异常并打印错误信息
                e.printStackTrace();
            }
        }

        // 返回包含有效图片路径的列表
        return validImages;
    }

    /**
     * 判断图片是否为纯色
     *
     * @param image 待检查的图片对象
     * @return 如果图片为纯色返回true，否则返回false
     */
    private static boolean isSolidColor(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        // 获取图片左上角第一个像素的颜色
        int firstPixel = image.getRGB(0, 0);

        // 遍历图片的每个像素，判断颜色是否一致
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (image.getRGB(x, y) != firstPixel) {
                    return false; // 如果有任意一个像素与第一个像素颜色不同，返回false
                }
            }
        }
        // 全部像素都相同，认为图片是纯色，返回true
        return true;
    }

    /**
     * 判断图片是否为全透明
     *
     * @param image 待检查的图片对象
     * @return 如果图片为全透明返回true，否则返回false
     */
    private static boolean isTransparent(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();

        // 遍历图片的每个像素，判断透明度是否全为0
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int pixel = image.getRGB(x, y);
                int alpha = (pixel >> 24) & 0xff; // 提取 alpha 通道值
                if (alpha != 0) {
                    return false; // 如果有任意一个像素不完全透明，返回false
                }
            }
        }
        // 全部像素都为透明，返回true
        return true;
    }


}
