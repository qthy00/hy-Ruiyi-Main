package cn.iocoder.yudao.module.spider.tools.file;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * @author hy-yfd
 * @date 2024年09月24日 1:46
 */
public class HyText_ {

    public static void main(String[] args) {

        /** 读取文件 每一行为一个元素 返回集合
        String filePath = "D:\\temp\\1.hy";
        // 调用方法，获取文件内容列表
        List<String> fileContents = readFileToList(filePath);
        // 打印输出读取的文件内容
        for (String line : fileContents) {
            System.out.println(line);
        }
         */

        /** 多维几个中随机取值
        List<List<String>> multiList = new ArrayList<>();
        multiList.add(List.of("11", "22", "33", "44", "55", "66", "77", "88", "99"));
        multiList.add(List.of("AA", "BB", "CC", "EE", "DD", "FF", "GG", "HH", "JJ"));
        multiList.add(List.of("aa", "bb", "cc", "ee", "dd", "ff", "gg", "hh", "jj"));
        // 随机取3个元素并拼接
        String result = pickRandomElements(multiList, 3, ", ");
        System.out.println(result);
         */



    }



    // 从每个子集合中随机取指定个数的内容并拼接
    public static String pickRandomElements(List<List<String>> multiList, int count, String separator) {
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



    // 读取文件内容到 List<String> 中，跳过空行
    public static List<String> readFileToList(String filePath) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            // 按行读取文件内容，跳过空行
            while ((line = reader.readLine()) != null) {
                // 去掉前后空白并检查是否为空行
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("读取文件时出错: " + e.getMessage());
        }
        return lines;
    }
}
