package cn.iocoder.yudao.module.system.tools.images;


import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;


/**
 * @author hy-yfd
 * @date 2024/10/16 7:46
 * 代码说明：该类中存放常用的 图像 处理功能代码，比：长图裁剪，合并长图，gif拆图，图像批删纯色空白，格式转换，
 * 1。绝大多数操作都支持webp格式，但是尽量不要保存成webp，目前部分支持还不完善。建议常规图像保成jpg，带透明度图像保存png
 * 2。
 */

public class HyImages_ {

    public static void main(String[] args) {

        /** 将图片进行黑白化处理 */
        try {
            // 读取输入的图片文件
            File inputFile = new File("D:\\temp\\1\\11111.jpg");
            BufferedImage originalImage = ImageIO.read(inputFile);

            // 调用convertToGrayscale方法进行黑白化处理
            BufferedImage grayscaleImage = convertToGrayscale(originalImage);

            // 保存黑白化后的图片
            File outputFile = new File("D:\\temp\\1\\zzzzz.jpg");
            ImageIO.write(grayscaleImage, "jpg", outputFile);

            System.out.println("图片已成功处理为黑白，并保存为 grayscale_image.jpg");
        } catch (IOException e) {
            e.printStackTrace();
        }


    }



    // 将图片进行黑白化处理 - 还需要完善代码。
    public static BufferedImage convertToGrayscale(BufferedImage originalImage) {
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        // 创建一个与原图尺寸相同的灰度图像
        BufferedImage grayscaleImage = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);

        // 遍历每个像素，将其转换为灰度值
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                // 获取原图的像素颜色
                Color color = new Color(originalImage.getRGB(x, y));

                // 使用加权平均法将RGB转化为灰度
                int grayLevel = (int)(color.getRed() * 0.299 + color.getGreen() * 0.587 + color.getBlue() * 0.114);
                Color grayColor = new Color(grayLevel, grayLevel, grayLevel);

                // 将灰度像素设置到新图像中
                grayscaleImage.setRGB(x, y, grayColor.getRGB());
            }
        }
        return grayscaleImage;
    }



}
