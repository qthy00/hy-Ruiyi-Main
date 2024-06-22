package cn.iocoder.yudao.framework.common.util.io;

import cn.hutool.core.io.FileTypeUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import lombok.SneakyThrows;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.security.NoSuchAlgorithmException;


/**
 * 文件工具类
 *
 * @author 芋道源码
 */
public class FileUtils {

    /**
     * 创建临时文件
     * 该文件会在 JVM 退出时，进行删除
     *
     * @param data 文件内容
     * @return 文件
     */
    @SneakyThrows
    public static File createTempFile(String data) {
        File file = createTempFile();
        // 写入内容
        FileUtil.writeUtf8String(data, file);
        return file;
    }

    /**
     * 创建临时文件
     * 该文件会在 JVM 退出时，进行删除
     *
     * @param data 文件内容
     * @return 文件
     */
    @SneakyThrows
    public static File createTempFile(byte[] data) {
        File file = createTempFile();
        // 写入内容
        FileUtil.writeBytes(data, file);
        return file;
    }

    /**
     * 创建临时文件，无内容
     * 该文件会在 JVM 退出时，进行删除
     *
     * @return 文件
     */
    @SneakyThrows
    public static File createTempFile() {
        // 创建文件，通过 UUID 保证唯一
        File file = File.createTempFile(IdUtil.simpleUUID(), null);
        // 标记 JVM 退出时，自动删除
        file.deleteOnExit();
        return file;
    }



    /**
     * 生成文件路径
     *
     * @param content      文件内容
     * @param originalName 原始文件名
     * @return path，唯一不可重复
     */
    public static String generatePath(byte[] content, String originalName) {
        //String sha256Hex = DigestUtil.sha256Hex(content);
        //// 情况一：如果存在 name，则优先使用 name 的后缀
        //if (StrUtil.isNotBlank(originalName)) {
        //    String extName = FileNameUtil.extName(originalName);
        //    return StrUtil.isBlank(extName) ? sha256Hex : sha256Hex + "." + extName;
        //}
        //// 情况二：基于 content 计算
        //return sha256Hex + '.' + FileTypeUtil.getType(new ByteArrayInputStream(content));





        if (content == null || content.length == 0) {
            throw new IllegalArgumentException("文件不能为空");
        }
        // 获取文件长度
        int fileLength = content.length;
        byte[] combinedContent;
        if (fileLength > 5000) {
            // 读取文件内容的前一千个字符
            byte[] firstPart = new byte[1000];
            System.arraycopy(content, 0, firstPart, 0, 1000);
            // 读取文件内容的中间一千个字符
            byte[] middlePart = new byte[1000];
            int middleStart = fileLength / 2 - 500;
            System.arraycopy(content, middleStart, middlePart, 0, 1000);
            // 读取文件内容的最后一千个字符
            byte[] lastPart = new byte[1000];
            System.arraycopy(content, fileLength - 1000, lastPart, 0, 1000);

            // 拼接前三部分和文件长度
            ByteBuffer buffer = ByteBuffer.allocate(3000 + Integer.BYTES);
            buffer.put(firstPart);
            buffer.put(middlePart);
            buffer.put(lastPart);
            buffer.putInt(fileLength);
            combinedContent = buffer.array();
        }else {
            // 直接拼接文件内容
            ByteBuffer buffer = ByteBuffer.allocate(fileLength + Integer.BYTES);
            buffer.put(content);
            buffer.putInt(fileLength);
            combinedContent = buffer.array();
        }
        // 计算 MD5 值
        String md5Hex = DigestUtil.md5Hex(combinedContent);
        // 情况一：如果存在 name，则优先使用 name 的后缀
        if (StrUtil.isNotBlank(originalName)) {
            String extName = FileNameUtil.extName(originalName);
            return StrUtil.isBlank(extName) ? md5Hex : md5Hex + "." + extName;
        }
        // 情况二：基于 content 计算
        return md5Hex + '.' + FileTypeUtil.getType(new ByteArrayInputStream(content));
    }

}
