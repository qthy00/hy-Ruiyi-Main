package cn.iocoder.yudao.module.system.tools.images;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * @author hy-yfd
 * @date 2024/9/24 5:27
 * 代码说明：
 *  1。获取文件的宽和高（像素大小）
 */
public class imagesPx_ {



    // 示例调用
    public static void main(String[] args) {
        // 测试获取图片像素尺寸
        String imagePath = "D:\\temp\\2.png";  // 图片路径
        List<Integer> dimensions = getImageDimensions(imagePath);

        if (!dimensions.isEmpty()) {
            System.out.println("图片宽度: " + dimensions.get(0));
            System.out.println("图片高度: " + dimensions.get(1));
        } else {
            System.out.println("获取图片尺寸失败。");
        }
    }



    /**
     * 获取图片的像素宽高
     *
     * @param imagePath 图片的路径
     * @return 返回包含宽度和高度的列表，第一个元素是宽度，第二个元素是高度。如果读取失败则返回空列表
     */
    public static List<Integer> getImageDimensions(String imagePath) {
        try {
            // 读取图片文件
            BufferedImage image = ImageIO.read(new File(imagePath));

            if (image != null) {
                // 获取图片宽度和高度
                int width = image.getWidth();
                int height = image.getHeight();

                // 创建一个包含宽度和高度的列表并返回
                List<Integer> dimensions = new ArrayList<>(2);
                dimensions.add(width);
                dimensions.add(height);
                return dimensions;
            } else {
                // 如果图片格式不支持或无法读取，返回空列表
                System.err.println("无法读取图片: " + imagePath);
                return Collections.emptyList();
            }
        } catch (IOException e) {
            // 捕获异常，打印错误信息，并返回空列表
            System.err.println("读取图片时发生错误: " + e.getMessage());
            return Collections.emptyList();
        }
    }



}
