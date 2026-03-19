package cn.iocoder.yudao.module.infra.tools.file;

import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;


/**
 * @author hy-yfd
 * @date 2024/9/27 21:22
 * 代码说明：
 * 1。该类主要提供读取文本文件的功能，最终返回读取每一行的文本，并且返回 List<String>对象 。
 * 2。接受使用【文件路径】、【File 对象】、【InputStream 数据流】等来读取文本数据，并能够根据需求限制每行的最大长度。
 * 3。该类默认且仅支持使用 UTF-8 编码进行文件读取，如果文件编码不匹配则提示用户修改文件编码。
 * 4。核心功能已完善，后续根据需求，是否需要完善通过Url参数来读取文本
 * Ps：应用于Spider爬虫-
 */

@Component
public class hyReadTextToList_ {

    //public void main(String[] args) {
    //
    //
    //    /**
    //     * 调用示例代码 文件路径
    //     * */
    //    String filePath = "D:\\temp\\2.hy";  // 指定文件路径
    //    // 调用不限制长度的版本
    //    List<String> lines = readTextToList(filePath);
    //    System.out.println("路径读取的内容（不限制长度）：");
    //    lines.forEach(System.out::println);  // 输出所有行
    //
    //    /**
    //     * 调用示例代码 File 对象
    //     * */
    //    File file = new File("D:\\temp\\1.hy");
    //    int maxLineLength = 50;  // 每行最大长度为 50 字符
    //    lines = readTextToList(file, maxLineLength);
    //    System.out.println("\nFile对象 读取的内容（限制长度为 " + maxLineLength + "）：");
    //    lines.forEach(System.out::println);  // 输出截断后的行
    //
    //    /**
    //     * 调用示例代码 InputStream 数据流
    //     * */
    //    try (InputStream inputStream = new FileInputStream(file)) {
    //        // 调用 readTextToList 方法
    //        List<String> lines1 = readTextToList(inputStream, maxLineLength, true);   //参数3不传递则不自动关闭数据流
    //        System.out.println("\ninputStream数据流 读取的内容（限制长度为 " + maxLineLength + "）：");
    //        // 输出读取的内容
    //        for (String line : lines1) {
    //            System.out.println(line);
    //        }
    //    } catch (IOException e) {
    //        System.err.println("打开文件时出错: " + e.getMessage());
    //    }
    //
    //    /** 多维几个中随机取值
    //     List<List<String>> multiList = new ArrayList<>();
    //     multiList.add(List.of("11", "22", "33", "44", "55", "66", "77", "88", "99"));
    //     multiList.add(List.of("AA", "BB", "CC", "EE", "DD", "FF", "GG", "HH", "JJ"));
    //     multiList.add(List.of("aa", "bb", "cc", "ee", "dd", "ff", "gg", "hh", "jj"));
    //     // 随机取3个元素并拼接
    //     String result = pickRandomElements(multiList, 3, ", ");
    //     System.out.println(result);
    //     */
    //
    //}


    /**
     * 读取输入流中的文本内容，并使用 UTF-8 编码。
     *
     * @param inputStream   输入流对象，指向要读取的文件。
     * @param maxLineLength 每行最大长度，若超过则会截断，使用 Integer.MAX_VALUE 表示不限制。
     * @param closeStream   是否关闭输入流，true 表示关闭，false 表示不关闭。
     * @return 读取到的文本行组成的列表。
     */
    public List<String> readTextToList(InputStream inputStream, int maxLineLength, boolean closeStream) {
        List<String> lines = new ArrayList<>();  // 用于存储读取的行

        // 创建 BufferedReader 用于按行读取文本
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            // 按行读取文件内容，跳过空行
            while ((line = reader.readLine()) != null) {
                // 去掉前后空白并检查是否为空行
                if (!line.trim().isEmpty()) {
                    // 如果行的长度超过最大限制，则截断
                    if (line.length() > maxLineLength) {
                        line = line.substring(0, maxLineLength);  // 截断到指定长度
                    }
                    lines.add(line);  // 添加有效行到列表中
                }
            }
        } catch (IOException e) {
            System.err.println("读取文件时出错: " + e.getMessage());  // 异常处理
        } finally {
            // 根据参数决定是否关闭流
            if (closeStream) {
                try {
                    inputStream.close();  // 关闭输入流
                } catch (IOException e) {
                    System.err.println("关闭流时出错: " + e.getMessage());
                }
            }
        }
        return lines;  // 返回读取的所有行
    }

    /**
     * 使用 InputStream 读取文件，不限制每行长度。
     *
     * @param inputStream 输入流对象。
     * @return 读取到的文本行组成的列表。
     */
    public List<String> readTextToList(InputStream inputStream) {
        return readTextToList(inputStream, Integer.MAX_VALUE, true);  // 默认不限制长度
    }

    /**
     * 使用 InputStream 读取文件，限制每行长度。
     *
     * @param inputStream   输入流对象。
     * @param maxLineLength 每行最大长度。
     * @return 读取到的文本行组成的列表。
     */
    public List<String> readTextToList(InputStream inputStream, int maxLineLength) {
        return readTextToList(inputStream, maxLineLength, true);  // 关闭流
    }

    /**
     * 使用文件路径读取文件的重载方法，限制每行长度。
     *
     * @param filePath      文件路径。
     * @param maxLineLength 每行最大长度。
     * @return 读取到的文本行组成的列表。
     */
    public List<String> readTextToList(String filePath, int maxLineLength) {
        try (InputStream inputStream = new FileInputStream(filePath)) {
            return readTextToList(inputStream, maxLineLength, true);  // 关闭流
        } catch (FileNotFoundException e) {
            System.err.println("文件未找到: " + filePath);  // 异常处理
            return new ArrayList<>();  // 返回空列表
        } catch (IOException e) {
            System.err.println("读取文件时出错: " + e.getMessage());
            return new ArrayList<>();  // 返回空列表
        }
    }

    /**
     * 重载方法，使用文件路径读取文件，不限制每行长度。
     *
     * @param filePath 文件路径。
     * @return 读取到的文本行组成的列表。
     */
    public List<String> readTextToList(String filePath) {
        return readTextToList(filePath, Integer.MAX_VALUE);  // 默认不限制长度
    }

    /**
     * 使用 File 对象读取文件的重载方法，限制每行长度。
     *
     * @param file          文件对象。
     * @param maxLineLength 每行最大长度。
     * @return 读取到的文本行组成的列表。
     */
    public List<String> readTextToList(File file, int maxLineLength) {
        return readTextToList(file.getAbsolutePath(), maxLineLength);  // 通过文件路径调用
    }

    /**
     * 重载方法，使用 File 对象读取文件，不限制每行长度。
     *
     * @param file 文件对象。
     * @return 读取到的文本行组成的列表。
     */
    public List<String> readTextToList(File file) {
        return readTextToList(file, Integer.MAX_VALUE);  // 默认不限制长度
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
