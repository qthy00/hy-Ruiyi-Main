package cn.iocoder.yudao.module.system.tools.ryption;

import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.file.Files;
import java.nio.file.Paths;


/**
 * @author hy-yfd
 * @date 2024年09月18日 3:49
 */
@Component
public class HyMd5_ {

    public HyMd5_() {
        System.out.println("@@@@@@@@@@@@@@@@@@@@@ HyMd5_ Bean 被加载！");
    }

    // 调用方法，用于演示计算MD5哈希值。
    public static void main(String[] args) throws NoSuchAlgorithmException {

        long statTime = System.currentTimeMillis();
        String filePath = "D:\\temp\\f5e07408f6de79d35259c56e38daea84.png";
        try {

            File file = new File(filePath); // 文件内容11 + 字符长度2 = "112"
            String md5Hash1 = getMd5(file);
            System.out.println("文件 MD5: " + md5Hash1);

            // 读取文件为字节数组
            byte[] fileContent = Files.readAllBytes(Paths.get(filePath));
            // 调用 getMd5 方法计算 MD5 哈希值
            String md5Hash2 = getMd5(fileContent);
            // 输出结果
            System.out.println("内容 MD5: " + md5Hash2);


            String contentString = "yqrycz8ye";
            String md5StringHash = getMd5(contentString);
            System.out.println("文本 MD5:  " + md5StringHash);

        } catch (IOException | NoSuchAlgorithmException e) {
            e.printStackTrace();
        }

        long endTime = System.currentTimeMillis();

        long executionTime = endTime - statTime;
        System.out.println("执行代码耗时：" + executionTime + " 毫秒");


//        String s = getMd5("66666666666666766666666686");
//
//        System.out.println("MD5值：" + s);
    }


    /**
     * 获取文件的MD5哈希值
     * 调用方式：
     * File file = new File(文件有效路径);
     * getMd5(file)
     *
     * @param file 要计算MD5值的文件 （File）
     * @return 文件的MD5哈希值
     * @throws IOException              读取文件时发生IO异常
     * @throws NoSuchAlgorithmException 不支持MD5算法时抛出
     */
    public static String getMd5(File file) throws IOException, NoSuchAlgorithmException {
        // 检查文件是否有效
        if (file == null || !file.exists() || !file.isFile()) {
            throw new IllegalArgumentException("无效文件！");
        }
        // 初始化MessageDigest为MD5
        MessageDigest messageDigest = MessageDigest.getInstance("MD5");
        // 获取文件大小
        long fileSize = file.length();
        // 如果文件小于 5000 字节，直接读取整个文件
        if (fileSize < 5000) {
            byte[] fileBytes = readFilePart(file, 0, (int) fileSize);
            messageDigest.update(fileBytes);
        } else {
            // 文件起始、中间、末尾的偏移量
            long startOffset = 0;
            long middleOffset = fileSize / 2;
            long endOffset = fileSize - 1000;
            // 读取文件的三个部分
            byte[] startBytes = readFilePart(file, startOffset, 1000);
            byte[] middleBytes = readFilePart(file, middleOffset, 1000);
            byte[] endBytes = readFilePart(file, endOffset, 1000);
            // 更新MessageDigest
            messageDigest.update(startBytes);
            messageDigest.update(middleBytes);
            messageDigest.update(endBytes);
        }
        // 添加文件长度作为附加值
        messageDigest.update(Long.toString(fileSize).getBytes());

        // 计算MD5哈希值
        byte[] digest = messageDigest.digest();

        // 将字节数组转换为十六进制字符串
        return bytesToHex(digest);
    }


    /**
     * 获取内容的MD5哈希值
     *
     * @param content 要计算MD5值的字节数组 （byte[]）
     * @return 内容的MD5哈希值
     * @throws NoSuchAlgorithmException 不支持MD5算法时抛出
     */
    public static String getMd5(byte[] content) throws NoSuchAlgorithmException {
        // 检查内容是否有效
        if (content == null || content.length == 0) {
            throw new IllegalArgumentException("无效内容！");
        }
        // 初始化MessageDigest为MD5
        MessageDigest messageDigest = MessageDigest.getInstance("MD5");
        // 获取内容长度
        int contentLength = content.length;

        // 内容小于等于 5000 字节，直接使用文件内容计算
        if (contentLength < 5000) {
            messageDigest.update(content);
        } else {
            // 内容分块处理，起始、中间、末尾的偏移量
            int startStart = 0;
            int middleStart = contentLength / 2;
            int endStart = contentLength - 1000;
            // 读取内容的三个部分
            byte[] startBytes = readBytesPart(content, startStart, 1000);
            byte[] middleBytes = readBytesPart(content, middleStart, 1000);
            byte[] endBytes = readBytesPart(content, endStart, 1000);
            // 更新MessageDigest
            messageDigest.update(startBytes);
            messageDigest.update(middleBytes);
            messageDigest.update(endBytes);
        }
        // 添加内容长度到MD5哈希中
        messageDigest.update(Long.toString(contentLength).getBytes());
//// 添加内容长度到MD5哈希中
//        messageDigest.update(ByteBuffer.allocate(Long.BYTES).putLong(content.length).array());

        // 计算MD5哈希值
        byte[] digest = messageDigest.digest();

        // 将字节数组转换为十六进制字符串
        return bytesToHex(digest);
    }

    /**
     * 获取字符串内容的MD5哈希值
     *
     * @param content 要计算MD5值的字符串 （String）
     * @return 内容的MD5哈希值
     * @throws IllegalArgumentException 内容为空或无效时抛出
     * @throws NoSuchAlgorithmException 不支持MD5算法时抛出
     */
    public static String getMd5(String content) throws NoSuchAlgorithmException {

        // 检查内容是否有效
        if (content == null || content.isEmpty()) {
            throw new IllegalArgumentException("无效内容！");
        }
        // 将字符串转换为字节数组
        byte[] contentBytes = content.getBytes(); // 使用默认字符集

        // 初始化MessageDigest为MD5
        MessageDigest messageDigest = MessageDigest.getInstance("MD5");

        // 获取内容长度
        int contentLength = contentBytes.length;

        // 内容小于等于 5000 字节，直接使用内容计算
        if (contentLength < 5000) {
            messageDigest.update(contentBytes);
        } else {
            // 内容分块处理，起始、中间、末尾的偏移量
            int startStart = 0;
            int middleStart = contentLength / 2;
            int endStart = contentLength - 1000;

            // 读取内容的三个部分
            byte[] startBytes = readBytesPart(contentBytes, startStart, 1000);
            byte[] middleBytes = readBytesPart(contentBytes, middleStart, 1000);
            byte[] endBytes = readBytesPart(contentBytes, endStart, 1000);

            // 更新MessageDigest
            messageDigest.update(startBytes);
            messageDigest.update(middleBytes);
            messageDigest.update(endBytes);
            // 添加内容长度到MD5哈希中
            messageDigest.update(Long.toString(contentLength).getBytes());
        }

        // 计算MD5哈希值
        byte[] digest = messageDigest.digest();

        // 将字节数组转换为十六进制字符串
        return bytesToHex(digest);

    }


    /**
     * 读取文件的指定部分
     *
     * @param file   要读取的文件
     * @param offset 起始偏移量
     * @param length 要读取的长度
     * @return 读取到的字节数组
     * @throws IOException              读取文件时发生IO异常
     * @throws IllegalArgumentException 偏移量或长度无效时抛出
     */
    private static byte[] readFilePart(File file, long offset, int length) throws IOException {
        // 检查偏移量和长度是否有效
        if (offset < 0 || length < 0 || offset + length > file.length()) {
            throw new IllegalArgumentException("无效的文件长度！");
        }
        // 读取文件的指定部分
        byte[] buffer = new byte[length];
        try (FileInputStream fileInputStream = new FileInputStream(file)) {
            fileInputStream.skip(offset);
            int bytesRead = fileInputStream.read(buffer, 0, length);
            if (bytesRead < length) {
                byte[] actualBytes = new byte[bytesRead];
                System.arraycopy(buffer, 0, actualBytes, 0, bytesRead);
                return actualBytes;
            }
        }
        return buffer;
    }

    /**
     * 辅助方法：从byte数组中读取指定部分的字节
     *
     * @param content 原始字节数组
     * @param offset  偏移量
     * @param length  要读取的长度
     * @return 返回读取的字节数组
     */
    private static byte[] readBytesPart(byte[] content, int offset, int length) {
        // 检查偏移量和长度是否有效
        if (offset < 0 || offset + length > content.length || length < 0) {
            throw new IllegalArgumentException("无效的偏移量或长度！");
        }
        byte[] part = new byte[length];
        System.arraycopy(content, offset, part, 0, length);
        return part;
    }

    private static String bytesToHex(byte[] bytes) {
        char[] hexChars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            hexChars[i * 2] = "0123456789abcdef".charAt(v >>> 4);
            hexChars[i * 2 + 1] = "0123456789abcdef".charAt(v & 0x0F);
        }
        return new String(hexChars);
    }


//    // 缓存的十六进制字符表
//    private static final char[] HEX_ARRAY = "0123456789abcdef".toCharArray();
//
//    /**
//     * 将字节数组转换为十六进制字符串
//     *
//     * @param bytes 要转换的字节数组
//     * @return 转换后的十六进制字符串
//     */
//    private static String bytesToHex(byte[] bytes) {
//        // 创建一个字符数组，长度为字节数组的两倍，因为每个字节需要两个十六进制字符来表示
//        char[] hexChars = new char[bytes.length * 2];
//        // 遍历字节数组
//        for (int i = 0; i < bytes.length; i++) {
//            // 取出当前字节的值（范围为0-255），并通过位运算保留低四位的数值
//            int lowNibble = bytes[i] & 0x0F; // 低四位
//            // 取出当前字节的值，并通过位运算右移4位，保留高四位的数值
//            int highNibble = (bytes[i] >>> 4) & 0x0F; // 高四位
//            // 将高四位和低四位转换为十六进制字符，并存储到字符数组中的对应位置
//            hexChars[i * 2] = HEX_ARRAY[highNibble]; // 存储高四位
//            hexChars[i * 2 + 1] = HEX_ARRAY[lowNibble]; // 存储低四位
//        }
//        // 将字符数组转换为字符串并返回
//        return new String(hexChars);
//    }


}
