package cn.iocoder.yudao.module.system.tools.images;

import cn.iocoder.yudao.module.system.api.tools.ryption.HyMd5Api;

import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;


/**
 * @author hy-yfd
 * @date 2024/10/16 7:46
 * 代码说明：该类中存放常用的 图像 处理功能代码，比：长图裁剪，合并长图，gif拆图，图像批删纯色空白，格式转换，
 * 1。绝大多数操作都支持webp格式，但是尽量不要保存成webp，目前部分支持还不完善。建议常规图像保成jpg，带透明度图像保存png
 * 2。
 */

@Component
public class HyImages_ {

    public HyImages_() {
        System.out.println("@@@@@@@@@@@@@@@@@@@@@HyImages_ Bean 被加载！");
    }

    @Resource
    private HyMd5Api hyMd5Api;

//    public void main(String[] args) {
//
//        /** 测试 长图 切片功能*/
//        String s1 = "D:\\temp\\1.webp";
//        String s2 = "D:\\temp\\";
//        String s3 = "5";
//        String s4 = "png";
//        int i1 = 300;
//        int i2 = 150;
//
//        // 测试调用示例
//        // cutImage(s1, s2, s3, s4, i1, i2);
//
//
//        /** 长图切片 以每个切片图像生成md5值为文件名保存 */
//        List<String> generatedFiles = cutImageWithMd5(s1, s2, i1, i2,s4);
//
//        // 输出生成的文件路径
//        for (String filePath : generatedFiles) {
//            System.out.println(filePath);
//        }
//
//
//    }

    /**
     * 裁剪长图并返回裁剪后的文件列表，使用裁剪出来的图片内容生成MD5哈希值作为文件名
     *
     * @param sourceImagePath  被裁剪的源文件路径
     * @param outputDirPath    输出目录的路径，裁剪生成的图片将保存在这个目录下
     * @param targetWidth      裁剪后图像的宽度，用于控制输出图片的宽度
     * @param targetHeight     裁剪后图像的高度，固定高度切分图片
     * @param imageFormat      输出图像格式，如"jpeg"、"png"，默认"jpeg"
     * @return 返回裁剪后图片的路径列表
     */
    public List<String> cutImageWithMd5(
            String sourceImagePath,
            String outputDirPath,
            int targetWidth,
            int targetHeight,
            String imageFormat) {

        List<String> outputFilePaths = new ArrayList<>();

        // 如果没有指定格式，默认为jpeg
        if (imageFormat == null || imageFormat.isEmpty()) {
            imageFormat = "jpeg";
        }

        try {
            // 读取源图像
            BufferedImage originalImage = ImageIO.read(new File(sourceImagePath));

            // 原始图像宽高
            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();

            // 计算图像的缩放比例
            double scale = (double) targetWidth / originalWidth;

            // 计算缩放后的图像高度
            int scaledHeight = (int) (originalHeight * scale);

            // 将图像宽度拉伸到目标宽度，同时保持比例
            BufferedImage resizedImage = Thumbnails.of(originalImage)
                    .size(targetWidth, scaledHeight)
                    .asBufferedImage();

            // 裁剪并保存每一张图片
            int numberOfImages = (int) Math.ceil((double) scaledHeight / targetHeight);
            for (int i = 0; i < numberOfImages; i++) {
                int y = i * targetHeight;
                int height = Math.min(targetHeight, scaledHeight - y); // 确保最后一张图片不超出范围

                // 裁剪指定区域的图片
                BufferedImage subImage = resizedImage.getSubimage(0, y, targetWidth, height);

                // 使用裁剪后的图像内容生成MD5值
                String md5FileName = generateMd5FromImage(subImage);

                // 输出文件路径（带文件格式后缀）
                String outputFilePath = String.format("%s/%s.%s", outputDirPath, md5FileName, imageFormat);

                // 保存裁剪后的图片，指定文件格式
                ImageIO.write(subImage, imageFormat, new File(outputFilePath));

                // 将生成的文件路径添加到列表
                outputFilePaths.add(outputFilePath);
            }

        } catch (IOException e) {
            System.err.println("处理图片时发生错误: " + e.getMessage());
        } catch (NoSuchAlgorithmException e) {
            System.err.println("MD5算法不支持: " + e.getMessage());
        }

        return outputFilePaths;
    }


//    private HyMd5Api hyMd5Api = new HyMd5Api();  // 手动初始化
    /**
     * 根据裁剪后的图片内容生成MD5哈希值，用作文件名
     *
     * @param image 要生成MD5的图片
     * @return 图片的MD5哈希值
     * @throws NoSuchAlgorithmException 如果不支持MD5算法，抛出异常
     */

    @SneakyThrows
    private String generateMd5FromImage(BufferedImage image) throws NoSuchAlgorithmException {
        // 将BufferedImage转换为字节数组
        byte[] imageBytes = getImageBytes(image);

        // 生成 文件Md5值
        return hyMd5Api.getMd5(imageBytes);
//        return getMd5(imageBytes);
    }

    /**
     * 将BufferedImage转换为字节数组
     *
     * @param image BufferedImage对象
     * @return 图片的字节数组
     */
    private static byte[] getImageBytes(BufferedImage image) {
        try {
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            ImageIO.write(image, "png", baos); // 这里用 "png" 是为了保持无损压缩，生成MD5
            return baos.toByteArray();
        } catch (IOException e) {
            System.err.println("图片转换字节数组失败: " + e.getMessage());
            return null;
        }
    }


    /**
     * 获取内容的MD5哈希值
     *
     * @param content 要计算MD5值的字节数组 （byte[]）
     * @return 内容的MD5哈希值
     * @throws NoSuchAlgorithmException 不支持MD5算法时抛出
     */
    public static String getMd5(byte[] content) throws NoSuchAlgorithmException {
        if (content == null || content.length == 0) {
            throw new IllegalArgumentException("无效内容！");
        }
        MessageDigest messageDigest = MessageDigest.getInstance("MD5");
        int contentLength = content.length;

        if (contentLength < 5000) {
            messageDigest.update(content);
        } else {
            // 分块处理
            int startStart = 0;
            int middleStart = contentLength / 2;
            int endStart = contentLength - 1000;
            byte[] startBytes = readBytesPart(content, startStart, 1000);
            byte[] middleBytes = readBytesPart(content, middleStart, 1000);
            byte[] endBytes = readBytesPart(content, endStart, 1000);
            messageDigest.update(startBytes);
            messageDigest.update(middleBytes);
            messageDigest.update(endBytes);
        }
        messageDigest.update(Long.toString(contentLength).getBytes());

        byte[] digest = messageDigest.digest();
        return bytesToHex(digest);
    }

    private static byte[] readBytesPart(byte[] content, int start, int length) {
        byte[] part = new byte[length];
        System.arraycopy(content, start, part, 0, length);
        return part;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }



    /**
     * 裁剪长图并返回裁剪后的文件列表
     *
     * @param sourceImagePath 被裁剪的源文件路径
     * @param outputDirPath   输出目录的路径，裁剪生成的图片将保存在这个目录下
     * @param baseFileName    保存图片的基础文件名，不包括文件扩展名
     * @param outputFormat    指定输出图片的格式，默认 jpeg
     * @param targetWidth     裁剪后图像的宽度，用于控制输出图片的宽度
     * @param targetHeight    裁剪后图像的高度，固定高度切分图片
     * @return 返回裁剪后图片的路径列表
     */
    public static List<String> cutImage(
            String sourceImagePath,
            String outputDirPath,
            String baseFileName,
            String outputFormat,
            int targetWidth,
            int targetHeight) {

        List<String> outputFilePaths = new ArrayList<>();

        try {
            // 读取源图像
            BufferedImage originalImage = ImageIO.read(new File(sourceImagePath));

            // 原始图像宽高
            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();

            // 计算图像的缩放比例
            double scale = (double) targetWidth / originalWidth;

            // 计算缩放后的图像高度
            int scaledHeight = (int) (originalHeight * scale);

            // 将图像宽度拉伸到目标宽度，同时保持比例
            BufferedImage resizedImage = Thumbnails.of(originalImage)
                    .size(targetWidth, scaledHeight)
                    .asBufferedImage();

            // 裁剪并保存每一张图片
            int numberOfImages = (int) Math.ceil((double) scaledHeight / targetHeight);
            for (int i = 0; i < numberOfImages; i++) {
                int y = i * targetHeight;
                int height = Math.min(targetHeight, scaledHeight - y); // 确保最后一张图片不超出范围

                // 裁剪指定区域的图片
                BufferedImage subImage = resizedImage.getSubimage(0, y, targetWidth, height);

                // 输出文件路径
                String outputFilePath = String.format("%s/%s_part%d.%s", outputDirPath, baseFileName, i + 1, outputFormat);

                // 保存裁剪后的图片
                ImageIO.write(subImage, outputFormat, new File(outputFilePath));

                // 将生成的文件路径添加到列表
                outputFilePaths.add(outputFilePath);
            }

        } catch (IOException e) {
            System.err.println("处理图片时发生错误: " + e.getMessage());
        }

        return outputFilePaths;
    }


}
