package cn.iocoder.yudao.module.cms.tools;

import org.apache.commons.math3.dfp.DfpField;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.util.*;

public class Random_ {


    /**
     * 随时生成
     * 1.
     */


//    public static void main(String[] args) {
//        // 示例调用
//        int min = 88;
//        int max = 1999999999;
//        int randomNumber = RandomNum(min, max);
//        System.out.println("Generated random number between " + min + " and " + max + ": " + randomNumber);
//    }

//    public static void main(String[] args) {
//        // 示例调用
//        int min = 10;
//        int max = 20;
//        int count = 5;
//        List<Integer> randomNumbers = RandomNum(min, max, count);
//        System.out.println("Generated random numbers between " + min + " and " + max + ": " + randomNumbers);
//
//        // 示例调用，当 min 大于 max
//        min = -10;
//        max = 20;
//        count = 10;
//        randomNumbers = RandomNum(min, max, count);
//        System.out.println("Generated random numbers when min > max: " + randomNumbers);
//    }

//    public static void main(String[] args) {
//        // 示例调用
//        int minValue = 1;
//        int maxValue = 100;
//        int quantity = 8;
//        boolean sorted = true;
//
//        List<Integer> randomNumbers = RandomNum(minValue, maxValue, quantity, sorted);
//        System.out.println(randomNumbers);
//    }

//    public static void main(String[] args) {
//        // 示例调用
//        int minLength = 6;
//        int maxLength = 8;
//        int quality = 5;
//
//        List<String> userIds = new ArrayList<>();
//        for (int i = 0; i < 10; i++) {
//            userIds.add(GitUserId(minLength, maxLength, quality));
//        }
//
//        // 打印生成的用户ID
//        for (String userId : userIds) {
//            System.out.println(userId);
//        }
//    }

//    public static void main(String[] args) {
//        int minLength = 5;
//        int maxLength = 8;
//        int quality = 5;
//        int[] idArray = {1, 2, 3, 9, 0};
//
//        String userId = GitUserId(minLength, maxLength, quality, idArray);
//        System.out.println("生成的随机用户ID：" + userId);
//    }

//    public static void main(String[] args) {
//        int min = 11;
//        int max = 1110;
//        int decimals = 5;
//
//        double randomFloat = RandomDouble(min, max, decimals);
//        System.out.println("生成的随机浮点数：" + randomFloat);
//    }

//    public static void main(String[] args) {
//        int min = 1;
//        int max = 1110;
//        int decimals = 3;
//        int quantity = 5;
//
//        List<Double> randomFloatList = generateRandomFloatList(min, max, decimals, quantity);
//        System.out.println("生成的随机浮点数列表：" + randomFloatList);
//    }

//    public static void main(String[] args) {
//        int min = 1;
//        int max = 1011;
//        int decimals = 2;
//        int quantity = 5;
//        boolean sort = false;
//
//        List<Double> randomFloatList = RandomDouble(min, max, decimals, quantity, sort);
//        System.out.println("生成的随机浮点数列表：" + randomFloatList);
//    }

//    public static void main(String[] args) {
//        int length = 30;
//        String charPool = "㛑返回隔热管二个等等等副热带多少度安抚阿达杂费安全法人";
//
//        String randomString = RandomString(length,charPool);
//        System.out.println("生成的随机字符串：" + randomString);
//    }


    /**
     * 生成指定区间的随机整数
     *
     * @param min 最小值（包含）
     * @param max 最大值（包含）
     * @return 生成的随机整数，如果最小值大于最大值，则返回最小值
     */
    public static int RandomNum(int min, int max) {
        // 如果最小值大于最大值，返回最小值
        if (min > max) {
            return min;
        }
        // 创建一个随机数生成器对象
        Random random = new Random();
        // 生成[min, max]范围的随机整数
        return random.nextInt((max - min) + 1) + min;
    }


    /**
     * 生成指定区间的随机整数列表（生成数值允许重复）
     *
     * @param min   最小值（包含）
     * @param max   最大值（包含）
     * @param count 生成随机数的数量
     * @return 包含生成的随机整数的列表，如果最小值大于最大值，则每个值为最小值
     */
    public static List<Integer> RandomNum(int min, int max, int count) {
        List<Integer> randomNumbers = new ArrayList<>();
        // 如果最小值大于最大值，返回包含最小值的列表
        if (min > max) {
            for (int i = 0; i < count; i++) {
                randomNumbers.add(min);
            }
            return randomNumbers;
        }
        // 创建一个随机数生成器对象
        Random random = new Random();
        // 生成指定数量的随机整数
        for (int i = 0; i < count; i++) {
            int randomNumber = random.nextInt((max - min) + 1) + min;
            randomNumbers.add(randomNumber);
        }
        return randomNumbers;
    }


    /**
     * 生成指定区间的随机整数集合（生成数值不允许重复）
     *
     * @param minValue 最小值
     * @param maxValue 最大值
     * @param quantity 生成数量
     * @param sorted   是否排序
     * @return 随机整数集合
     * @throws IllegalArgumentException 数值区间不足时抛出
     */
    public static List<Integer> RandomNum(int minValue, int maxValue, int quantity, boolean sorted) {
        if (minValue > maxValue) {
            // 如果最小值大于最大值，则生成固定值
            minValue = maxValue;
        }
        // 数值区间不足时抛出异常
        if (quantity > (maxValue - minValue + 1)) {
            throw new IllegalArgumentException("范围太小，无法生成所需数量的唯一随机数。");
        }
        Set<Integer> numbersSet = new HashSet<>();
        Random random = new Random();
        // 生成不重复的随机整数
        while (numbersSet.size() < quantity) {
            int randomNumber = random.nextInt((maxValue - minValue) + 1) + minValue;
            numbersSet.add(randomNumber);
        }
        // 转换为列表并排序
        List<Integer> randomNumbersList = new ArrayList<>(numbersSet);
        if (sorted) {
            Collections.sort(randomNumbersList);
        }
        return randomNumbersList;
    }


    /**
     * 生成指定范围内的随机浮点数，并保留指定的小数位数
     *
     * @param min      最小值
     * @param max      最大值
     * @param decimals 小数点后的位数
     * @return 生成的随机浮点数
     */
    public static double RandomDouble(int min, int max, int decimals) {
        if (min > max) {
            throw new IllegalArgumentException("最小值不能大于最大值！");
        }
        if (decimals < 0) {
            throw new IllegalArgumentException("小数位数不能为负数！");
        }

        Random random = new Random();
        double randomValue = min + (max - min) * random.nextDouble();

        // 计算10的decimals次方
        double scale = Math.pow(10, decimals);

        // 将随机值乘以scale，然后再四舍五入，并除以scale以保留指定的小数位数
        double roundedValue = Math.round(randomValue * scale) / scale;

        return roundedValue;
    }

    /**
     * 生成指定范围内的随机浮点数列表，并保留指定的小数位数
     *
     * @param min      最小值
     * @param max      最大值
     * @param decimals 小数点后的位数
     * @param quantity 生成随机数的数量
     * @return 生成的随机浮点数列表
     */
    public static List<Double> RandomDouble(int min, int max, int decimals, int quantity) {
        if (min > max) {
            throw new IllegalArgumentException("最小值不能大于最大值！");
        }
        if (decimals < 0) {
            throw new IllegalArgumentException("小数位数不能为负数！");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("生成数量必须大于0！");
        }

        List<Double> randomFloatList = new ArrayList<>();
        Random random = new Random();

        double scale = Math.pow(10, decimals);

        for (int i = 0; i < quantity; i++) {
            double randomValue = min + (max - min) * random.nextDouble();
            double roundedValue = Math.round(randomValue * scale) / scale;
            randomFloatList.add(roundedValue);
        }

        return randomFloatList;
    }


    /**
     * 生成指定范围内的随机浮点数列表，并保留指定的小数位数
     *
     * @param min      最小值
     * @param max      最大值
     * @param decimals 小数点后的位数
     * @param quantity 生成随机数的数量
     * @param sort     是否排序
     * @return 生成的随机浮点数列表
     */
    public static List<Double> RandomDouble(int min, int max, int decimals, int quantity, boolean sort) {
        if (min > max) {
            throw new IllegalArgumentException("最小值不能大于最大值！");
        }
        if (decimals < 0) {
            throw new IllegalArgumentException("小数位数不能为负数！");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("生成数量必须大于0！");
        }
        if ((max - min + 1) * Math.pow(10, decimals) < quantity) {
            throw new IllegalArgumentException("生成数量超过了指定范围内的可能数量！");
        }

        Set<Double> uniqueRandomFloats = new HashSet<>();
        Random random = new Random();

        double scale = Math.pow(10, decimals);

        while (uniqueRandomFloats.size() < quantity) {
            double randomValue = min + (max - min) * random.nextDouble();
            double roundedValue = Math.round(randomValue * scale) / scale;
            uniqueRandomFloats.add(roundedValue);
        }

        List<Double> randomFloatList = new ArrayList<>(uniqueRandomFloats);

        if (sort) {
            Collections.sort(randomFloatList);
        }

        return randomFloatList;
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

    /**
     * 生成指定长度的随机字符串
     *
     * @param length 生成的字符串长度
     * @return 生成的随机字符串
     */
    public static String RandomString(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("字符串长度必须大于0！");
        }
        String charPool = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

        return getString(length, charPool);
    }

    /**
     * 生成指定长度的随机字符串
     *
     * @param length   生成的字符串长度
     * @param charPool 生成的字符串范围
     * @return 生成的随机字符串
     */
    public static String RandomString(int length, String charPool) {
        if (length <= 0) {
            throw new IllegalArgumentException("字符串长度必须大于0！");
        }
        if (charPool == null || charPool.isEmpty()) {
            throw new IllegalArgumentException("字符池不能为空！");
        }

        return getString(length, charPool);
    }

    @NotNull
    private static String getString(int length, String charPool) {
        Random random = new Random();
        StringBuilder randomString = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(charPool.length());
            randomString.append(charPool.charAt(randomIndex));
        }

        return randomString.toString();
    }
}

