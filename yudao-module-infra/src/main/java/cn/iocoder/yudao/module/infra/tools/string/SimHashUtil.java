package cn.iocoder.yudao.module.infra.tools.string;

import org.wltea.analyzer.core.IKSegmenter;
import org.wltea.analyzer.core.Lexeme;

import java.io.IOException;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/6 19:08
 **/
public class SimHashUtil {
    /**
     * 计算给定文本的 SimHash 值，返回 64 位 long 类型的指纹。
     * 使用 IK 分词器进行分词，并对每个 token 使用 MD5 进行哈希，
     * 然后对每一位累加 token 的权重，最后根据累加结果确定最终指纹。
     *
     * @param text 待计算文本
     * @return 64 位指纹
     *
     */
    public static long computeSimHash(String text) {
        if (text == null || text.isEmpty()) {
            return 0L;
        }

        // 使用 IK 分词器进行分词
        List<String> tokens = new ArrayList<>();
        try (StringReader reader = new StringReader(text)) {
            // true 启用智能分词
            IKSegmenter segmenter = new IKSegmenter(reader, true);
            Lexeme lexeme;
            while ((lexeme = segmenter.next()) != null) {
                String token = lexeme.getLexemeText();
                if (!token.isEmpty()) {
                    tokens.add(token);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("IK 分词器初始化失败", e);
        }

        int[] bitVector = new int[64];

        for (String token : tokens) {
            long tokenHash = hash(token);
            // 遍历 64 位，对每一位进行加减累加
            for (int i = 0; i < 64; i++) {
                // 检查 tokenHash 的第 i 位是否为 1
                if (((tokenHash >> i) & 1L) == 1L) {
                    bitVector[i] += 1;
                } else {
                    bitVector[i] -= 1;
                }
            }
        }

        // 根据累加结果构造最终指纹
        long simHash = 0L;
        for (int i = 0; i < 64; i++) {
            if (bitVector[i] > 0) {
                simHash |= (1L << i);
            }
        }
        return simHash;
    }

    /**
     * 对 token 使用 MD5 哈希算法，并取前 8 个字节转换为 long。
     *
     * @param token 输入字符串
     * @return 64 位哈希值
     */
    private static long hash(String token) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(token.getBytes(StandardCharsets.UTF_8));
            // 将前 8 个字节转换为 long 值
            ByteBuffer buffer = ByteBuffer.wrap(bytes);
            return buffer.getLong();
        } catch (NoSuchAlgorithmException e) {
            // 如果系统不支持 MD5，抛出运行时异常
            throw new RuntimeException("MD5 algorithm not available", e);
        }
    }
}
