package cn.iocoder.yudao.module.infra.tools.random;

import java.util.Random;

/**
 * @author hy-yfd
 * @date 2024/9/27 23:46
 * 代码说明：
 *  1。随机获取用户id
 */

public class hyRandomUserId_ {


    public static void main(String[] args) {
        int minLength = 8;
        int maxLength = 8;
        int quality = 9;       // 1-9  1完全随机，9则90%大概率连续数字
        int[] idArray = {1, 2, 3, 5, 6, 7, 8, 9, 0};

        String userId = GetUserId(minLength, maxLength, quality);
        System.out.println("生成的随机用户ID：" + userId);
    }


    /**
     * 生成随机用户ID
     *
     * @param minLength 最小位数
     * @param maxLength 最大位数
     * @param quality   质量控制级别（0-9）
     * @return 生成的用户ID
     */
    public static String GetUserId(int minLength, int maxLength, int quality) {
        // 检查最小长度和最大长度是否有效
        checkLengthParameters(minLength, maxLength);
        // 检查质量参数是否在有效范围内（0到9）
        checkQualityParameter(quality);
        // 创建一个随机数生成器
        Random random = new Random();
        // 随机生成一个在最小长度和最大长度之间的长度
        int length = random.nextInt(maxLength - minLength + 1) + minLength;
        // 创建一个StringBuilder对象来存储生成的用户ID
        StringBuilder userId = new StringBuilder(length);
        // 生成第一位随机数
        int previousDigit = random.nextInt(10);
        // 将第一位随机数添加到用户ID中
        userId.append(previousDigit);
        // 从第二位开始生成随机数
        for (int i = 1; i < length; i++) {
            // 根据前一位数字和质量参数生成下一位数字
            int nextDigit = GetNextDigit(random, previousDigit, quality);
            // 将生成的下一位数字添加到用户ID中
            userId.append(nextDigit);
            // 更新前一位数字
            previousDigit = nextDigit;
        }
        // 返回生成的用户ID
        return userId.toString();
    }


    /**
     * 根据优质级别生成下一位数字
     *
     * @param random        随机数生成器
     * @param previousDigit 上一位数字
     * @param quality       质量控制级别
     * @return 生成的下一位数字
     */
    private static int GetNextDigit(Random random, int previousDigit, int quality) {
        // 随机生成一个0到9之间的数字作为初始值
        int nextDigit = random.nextInt(10);
        // 根据质量级别计算相同和相邻数字的概率
        int probabilitySame = quality * 5; // 相同数字的概率
        int probabilityAdjacent = quality * 5; // 相邻数字的概率
        int randValue = random.nextInt(100); // 生成0到99之间的随机数
        // 如果随机数小于相同数字的概率，则下一位数字与上一位相同
        if (randValue < probabilitySame) {
            nextDigit = previousDigit;
        }
        // 如果随机数介于相同数字概率和相邻数字概率之间，则下一位数字与上一位相邻
        else if (randValue < probabilitySame + probabilityAdjacent) {
            // 随机决定是加一还是减一
            nextDigit = random.nextBoolean() ? previousDigit + 1 : previousDigit - 1;
        }
        // 如果下一位数字小于0，则设置为1；如果大于9，则设置为8，以保证数字在0到9之间
        if (nextDigit < 0) {
            nextDigit = 1;
        } else if (nextDigit > 9) {
            nextDigit = 8;
        }
        // 返回生成的下一位数字
        return nextDigit;
    }


    /**
     * 生成指定长度的随机用户ID。
     *
     * @param minLength 最小长度限制（大于0）
     * @param maxLength 最大长度限制（大于0且大于等于minLength）
     * @param quality   质量级别，介于0和9之间，控制相邻数字相同或相差一个数的概率
     * @param idArray   可选的数字数组，生成的ID仅从该数组中选取
     * @return 生成的随机用户ID
     * @throws IllegalArgumentException 当参数不符合要求时抛出异常
     */
    public static String GetUserId(int minLength, int maxLength, int quality, int[] idArray) {
        // 检查参数有效性
        checkLengthParameters(minLength, maxLength);
        checkQualityParameter(quality);
        checkIdArray(idArray);

        Random random = new Random();
        // 生成随机长度
        int length = random.nextInt(maxLength - minLength + 1) + minLength;
        StringBuilder userId = new StringBuilder(length);
        // 生成第一位随机数
        int previousIndex = random.nextInt(idArray.length);
        userId.append(idArray[previousIndex]);
        for (int i = 1; i < length; i++) {
            // 获取下一个索引
            int nextIndex = GetNextIndex(random, previousIndex, idArray.length, quality);
            userId.append(idArray[nextIndex]);
            previousIndex = nextIndex;
        }
        return userId.toString();
    }


    /**
     * 根据优质级别和前一个索引获取下一个索引。
     *
     * @param random        随机数生成器
     * @param previousIndex 前一个索引
     * @param arrayLength   数组长度
     * @param quality       优质级别，介于0和9之间，控制相邻数字相同或相差一个数的概率
     * @return 下一个索引
     */
    private static int GetNextIndex(Random random, int previousIndex, int arrayLength, int quality) {
        int nextIndex = random.nextInt(arrayLength);
        // 根据优质级别调整概率
        int probabilitySame = quality * 5;
        int probabilityAdjacent = quality * 5;
        int randValue = random.nextInt(100);
        if (randValue < probabilitySame) {
            nextIndex = previousIndex;
        } else if (randValue < probabilitySame + probabilityAdjacent) {
            nextIndex = random.nextBoolean() ? (previousIndex + 1) % arrayLength : (previousIndex - 1 + arrayLength) % arrayLength;
        }
        return nextIndex;
    }

    private static void checkLengthParameters(int minLength, int maxLength) {
        if (minLength <= 0 || maxLength <= 0 || minLength > maxLength) {
            throw new IllegalArgumentException("无效的长度参数！");
        }
    }

    private static void checkQualityParameter(int quality) {
        if (quality < 0 || quality > 9) {
            throw new IllegalArgumentException("质量必须介于0和9之间！");
        }
    }

    private static void checkIdArray(int[] idArray) {
        if (idArray == null || idArray.length == 0) {
            throw new IllegalArgumentException("ID数组不能为空！");
        }
    }


}
