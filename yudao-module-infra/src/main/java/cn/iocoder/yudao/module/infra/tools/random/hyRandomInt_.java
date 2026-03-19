package cn.iocoder.yudao.module.infra.tools.random;

import java.util.*;

/**
 * @author hy-yfd
 * @date 2024/9/27 23:41
 * 代码说明：
 *  1。用于获取随机数
 */

public class hyRandomInt_ {


    public static void main(String[] args) {
        // 示例调用
        int min = 88;
        int max = 888;
        int count = 10;
        boolean sorted = true;  // 控制是否进行排序，true不允许数字重复
//        int randomNumber = RandomNum(min, max);
//        System.out.println("Generated random number between " + min + " and " + max + ": " + randomNumber);

        List<Integer> randomNumbers = RandomNum(min, max, count, sorted);
        System.out.println("Generated random numbers when min > max: " + randomNumbers);


    }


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


}
