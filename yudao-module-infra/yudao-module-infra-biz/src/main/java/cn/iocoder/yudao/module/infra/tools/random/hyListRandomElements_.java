package cn.iocoder.yudao.module.infra.tools.random;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * @author hy-yfd
 * @date 2024/9/27 23:40
 * 代码说明：
 *  1。一维集合、二维集合随机取元素。
 *  2。可以配置从文件中读取每一行到集合，再使用集合做为参数，随机取元素
 */
public class hyListRandomElements_ {


    public static void main(String[] args) {

        /** 多维几个中随机取值 */
         List<List<String>> multiList = new ArrayList<>();
         multiList.add(List.of("11", "22", "33", "44", "55", "66", "77", "88", "99"));
         multiList.add(List.of("AA", "BB", "CC", "EE", "DD", "FF", "GG", "HH", "JJ"));
         multiList.add(List.of("aa", "bb", "cc", "ee", "dd", "ff", "gg", "hh", "jj"));
         // 随机取3个元素并拼接

        List<String> elements = List.of("Apple", "Banana", "Cherry", "Date", "Elderberry");

         String result = pickRandomElements1(elements, 8, " ");
         System.out.println(result);


    }



    // 从集合中随机取指定个数的内容并拼接
    public static String pickRandomElements1(List<String> elements, int count, String separator) {
        // 输入无效，返回空字符串
        if (elements == null || elements.isEmpty() || count <= 0 || separator == null) {
            return "";
        }

        // 创建一个随机数生成器
        Random random = new Random();
        List<String> selectedElements = new ArrayList<>();

        // 如果 count 大于集合大小，则只取所有元素
        int elementsToPick = Math.min(count, elements.size());
        List<String> tempList = new ArrayList<>(elements);  // 创建临时副本，避免修改原集合

        // 随机从当前集合中取出指定数量的元素
        for (int i = 0; i < elementsToPick; i++) {
            int randomIndex = random.nextInt(tempList.size());
            selectedElements.add(tempList.get(randomIndex));
            tempList.remove(randomIndex);  // 避免重复选择
        }

        // 用分隔符拼接取出的元素并返回
        return String.join(separator, selectedElements);
    }

    public static String pickRandomElements2(List<List<String>> multiList, int count, String separator) {
        // 输入无效，返回空字符串
        if (multiList == null || multiList.isEmpty() || count <= 0 || separator == null) {
            return "";
        }
        Random random = new Random();
        List<String> selectedElements = new ArrayList<>();
        // 遍历多维集合中的每一个子集合
        for (List<String> list : multiList) {
            List<String> tempList = new ArrayList<>(list);  // 创建临时副本，避免修改原集合
            // 如果 count 大于子集合大小，则只取所有元素
            int elementsToPick = Math.min(count, tempList.size());
            // 随机从当前子集合中取出指定数量的元素
            for (int i = 0; i < elementsToPick; i++) {
                int randomIndex = random.nextInt(tempList.size());
                selectedElements.add(tempList.get(randomIndex));
                tempList.remove(randomIndex);  // 避免重复选择
            }
        }
        // 用分隔符拼接取出的元素并返回
        return String.join(separator, selectedElements);
    }



}
