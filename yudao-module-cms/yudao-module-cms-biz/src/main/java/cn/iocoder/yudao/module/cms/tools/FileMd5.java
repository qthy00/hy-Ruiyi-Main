package cn.iocoder.yudao.module.cms.tools;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * @author hy-yfd
 * 计算MD5哈希值。（内容去重）
 * 1. 文件：计算文件的MD5哈希值。如果小于 5000 字节，则直接读取整个文件；否则，读取文件的起始、中间和末尾各 1000 字节，并添加文件长度作为附加值计算MD5。
 * 2. byte[]：计算内容的MD5哈希值。
 * 3. string：将字符串转换为字节数组（使用UTF-8 编码），然后调用字节数组的MD5计算方法计算MD5哈希值。
 */

public class FileMd5 {

    // 调用方法，用于演示计算文件的MD5哈希值。
    public static void main(String[] args) {
        try {
            // 1. 传入文件路径（URL暂不支持）
            File file = new File("C:\\Users\\qthy-YFD\\AppData\\Local\\qthyToolsFiles\\1.txt"); // 文件内容11 + 字符长度2 = "112"
            String md5Hash = getMd5(file);
            System.out.println("File MD5: " + md5Hash);

            // 2. 传入 byte[] 类型时，调用方法。（已读到内存中则不需再进行拆分，效率会更高）
            byte[] content = "112".getBytes();
            String md5ContentHash = getMd5(content);
            System.out.println("byte[] MD5: " + md5ContentHash);

            // 3. 传入 string 类型时，调用方法。（已读到内存中则不需再进行拆分，效率会更高）
            String contentString = "112";
            String md5StringHash = getMd5(contentString);
            System.out.println("String MD5: " + md5StringHash);

        } catch (IOException | NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取文件的MD5哈希值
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
        // 更新MessageDigest
        messageDigest.update(content);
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
        // 将字符串转换为字节数组，使用UTF-8 编码
        byte[] contentBytes = content.getBytes(StandardCharsets.UTF_8);
        // 调用字节数组的MD5方法
        return getMd5(contentBytes);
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
     * 下述代码为第一版，直观易读，但是执行效率不高。
     */
//    private static String bytesToHex(byte[] bytes) {
//        StringBuilder hexString = new StringBuilder();
//        for (byte b : bytes) {
//            hexString.append(String.format("%02x", b));
//        }
//        return hexString.toString();
//    }


    // 缓存的十六进制字符表
    private static final char[] HEX_ARRAY = "0123456789abcdef".toCharArray();

    /**
     * 将字节数组转换为十六进制字符串
     *
     * @param bytes 要转换的字节数组
     * @return 转换后的十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        // 创建一个字符数组，长度为字节数组的两倍，因为每个字节需要两个十六进制字符来表示
        char[] hexChars = new char[bytes.length * 2];
        // 遍历字节数组
        for (int i = 0; i < bytes.length; i++) {
            // 取出当前字节的值（范围为0-255），并通过位运算保留低四位的数值
            int lowNibble = bytes[i] & 0x0F; // 低四位
            // 取出当前字节的值，并通过位运算右移4位，保留高四位的数值
            int highNibble = (bytes[i] >>> 4) & 0x0F; // 高四位
            // 将高四位和低四位转换为十六进制字符，并存储到字符数组中的对应位置
            hexChars[i * 2] = HEX_ARRAY[highNibble]; // 存储高四位
            hexChars[i * 2 + 1] = HEX_ARRAY[lowNibble]; // 存储低四位
        }
        // 将字符数组转换为字符串并返回
        return new String(hexChars);
    }


}
