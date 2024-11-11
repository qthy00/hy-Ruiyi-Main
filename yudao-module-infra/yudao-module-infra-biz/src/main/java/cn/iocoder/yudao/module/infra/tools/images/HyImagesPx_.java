package cn.iocoder.yudao.module.infra.tools.images;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.coobird.thumbnailator.Thumbnails;



/**
 * @author hy-yfd
 * @date 2024/9/24 5:27
 * 代码说明：
 * 1。获取文件的宽和高（像素大小）
 * 2。除了常规的图像格式以外，已完善支持webp，psd，tif，等
 * 3。
 */
public class HyImagesPx_ {


    // 示例调用
    public static void main(String[] args) {
        // 测试获取图片像素尺寸
        String imagePath = "D:\\temp\\3.psd";  // 图片路径
        List<Integer> dimensions = getImageDimensions(imagePath);

        if (!dimensions.isEmpty()) {
            System.out.println("图片宽度: " + dimensions.get(0));
            System.out.println("图片高度: " + dimensions.get(1));
        } else {
            System.out.println("获取图片尺寸失败。");
        }
    }
    /****************************************** 获取图像像素宽高（数据流） ******************************************/
    /**
     * 获取图片的像素宽高（数据流版本）
     *
     * @param inputStream 图片的输入流
     * @return 返回包含宽度和高度的列表，第一个元素是宽度，第二个元素是高度。如果读取失败则返回空列表
     */
    public static List<Integer> getImageDimensions(InputStream inputStream) {
        try {
            // 使用 Thumbnailator 从输入流中读取图片
            BufferedImage image = Thumbnails.of(inputStream).scale(1).asBufferedImage();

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
                System.err.println("无法读取图片数据流");
                return Collections.emptyList();
            }
        } catch (IOException e) {
            // 捕获异常，打印错误信息，并返回空列表
            System.err.println("读取图片数据流时发生错误: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /****************************************** 获取图像像素宽高（路径） ******************************************/
    /**
     * 获取图片的像素宽高
     *
     * @param imagePath 图片的路径
     * @return 返回包含宽度和高度的列表，第一个元素是宽度，第二个元素是高度。如果读取失败则返回空列表
     */
    public static List<Integer> getImageDimensions(String imagePath) {
        try {
            // 尝试使用 Thumbnailator 读取图片文件，支持多种格式，包括 WebP 和 PSD
            BufferedImage image = Thumbnails.of(new File(imagePath)).scale(1).asBufferedImage();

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
