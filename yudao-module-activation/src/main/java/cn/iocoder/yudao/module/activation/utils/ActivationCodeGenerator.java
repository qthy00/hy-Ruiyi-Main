package cn.iocoder.yudao.module.activation.utils;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * @author Lilia
 * @Description
 * @date 2025/10/17 21:32
 **/
@Component
public class ActivationCodeGenerator {
    // 激活码字符集：仅包含大写字母和数字（无特殊符号，排除易混淆字符）
    private static final String CHARACTERS = "ABCDEFGHJKMNVWXY0123456789";
    // 字符集长度
    private static final int CHAR_COUNT = CHARACTERS.length();
    // 随机前缀长度
    private static final int PREFIX_LENGTH = 4;
    // 时间戳混淆部分长度
    private static final int TIMESTAMP_PART_LENGTH = 8;
    // 总长度 = 随机前缀 + 混淆时间戳
    public static final int TOTAL_LENGTH = PREFIX_LENGTH + TIMESTAMP_PART_LENGTH;

    // 用于存储已生成的激活码，确保内存中不重复
    private static final Set<String> generatedCodes = Collections.newSetFromMap(new ConcurrentHashMap<>());

    // 用于跟踪同一毫秒内的生成次数，确保时间戳唯一性
    private final AtomicLong sequence = new AtomicLong(0);
    // 上次生成的时间戳
    private volatile long lastTimestamp = -1;

    private final Random random;

    public ActivationCodeGenerator() {
        this.random = new Random();
    }

    /**
     * 生成单个不重复的激活码
     */
    public String generateUniqueCode() {
        String code;
        // 循环确保生成不重复的激活码
        do {
            code = generateCode();
        } while (!generatedCodes.add(code)); // add返回false表示已存在

        return code;
    }

    /**
     * 批量生成不重复的激活码
     */
    public List<String> generateUniqueCodes(int count) {
        if (count <= 0 || count > 10000) { // 限制单次最大生成量，防止内存溢出
            throw new IllegalArgumentException("生成数量必须为1-10000之间的整数");
        }

        List<String> codes = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            codes.add(generateUniqueCode());
        }
        return codes;
    }

    /**
     * 生成单个激活码（时间戳后置并混淆）
     */
    private String generateCode() {
        StringBuilder codeBuilder = new StringBuilder(TOTAL_LENGTH);

        // 1. 生成随机前缀部分
        for (int i = 0; i < PREFIX_LENGTH; i++) {
            int index = random.nextInt(CHAR_COUNT);
            codeBuilder.append(CHARACTERS.charAt(index));
        }

        // 2. 生成并混淆时间戳部分（包含序列号，确保同一毫秒内不同）
        long uniqueTimestamp = getUniqueTimestamp();
        String obfuscatedTimestamp = obfuscateTimestamp(uniqueTimestamp);
        codeBuilder.append(obfuscatedTimestamp);

        return codeBuilder.toString();
    }

    /**
     * 获取唯一时间戳，同一毫秒内生成时会增加序列号
     */
    private long getUniqueTimestamp() {
        long currentTimestamp = System.currentTimeMillis();

        // 如果当前时间戳小于上次，可能是系统时钟回拨
        if (currentTimestamp < lastTimestamp) {
            // 这里可以根据实际需求处理时钟回拨问题
            currentTimestamp = lastTimestamp;
        }

        // 如果是同一毫秒，增加序列号
        if (currentTimestamp == lastTimestamp) {
            // 序列号取模，确保不会无限制增长
            long seq = sequence.incrementAndGet() % 1000;
            // 将序列号嵌入到时间戳的低位，不影响时间戳的主要部分
            return currentTimestamp * 1000 + seq;
        } else {
            // 新的毫秒，重置序列号
            sequence.set(0);
            lastTimestamp = currentTimestamp;
            return currentTimestamp * 1000;
        }
    }

    /**
     * 对时间戳进行混淆处理，使其不易被识别
     * @param timestamp 时间戳（已包含序列号信息）
     * @return 8位混淆后的时间戳字符串
     */
    private String obfuscateTimestamp(long timestamp) {
        // 1. 使用完整时间戳（包含序列号）进行混淆，而不仅是后8位

        // 2. 更复杂的混淆算法，增加随机性
        long minix = (timestamp << 5) ^ (timestamp >> 3) ^ 0x3C3C3C3C ^ (System.identityHashCode(this) % 0xFFFF);
        long masked = minix & 0x7FFFFFFFFFFFFFFFL; // 确保为正数

        // 3. 转换为字符集大小的进制，确保长度稳定
        StringBuilder result = new StringBuilder();
        long temp = masked;
        for (int i = 0; i < TIMESTAMP_PART_LENGTH; i++) {
            int index = (int) (temp % CHAR_COUNT);
            result.append(CHARACTERS.charAt(index));
            temp = temp / CHAR_COUNT;
        }

        // 4. 反转字符串进一步混淆
        return result.reverse().toString();
    }

    /**
     * 清除已生成的激活码记录（用于测试场景）
     */
    public static void clearGeneratedCodes() {
        generatedCodes.clear();
    }


}
