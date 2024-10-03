package cn.iocoder.yudao.module.infra.tools.webb;



/**
 * @author hy-yfd
 * @date 2024/9/21 11:45
 * 代码说明：
 * 一：匹配文本内容，从源码中提取关键性内容。功能区分三个方法
 * 1。extractContent为普通没有模糊匹配功能，执行效率快2-3倍，三个方法都区分大小写。如果硬性匹配则建议调用该方法。（执行代码耗时：340900 纳秒）
 * 2。extractContentS：支持模糊匹配，从前往后查找第一次标志。 通配符固定使用 (*) 来表示，并且支持多重通配（执行代码耗时：960800 纳秒）
 * 3。extractContentE：支持模糊匹配，从后往前查找匹配。 通配符固定使用 (*) 来表示，倒叙匹配并不需要多重通配（执行代码耗时：726600 纳秒）
 * 调用说明：
 * 参数1：aabbTTTTTlccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiipAAAAApppccc
 * 参数2：TTTTT(*)XXee
 * 参数3：AAAAA
 * extractContentS 返回结果：dddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiippppccc aabbccXXeedddddhhhh iiiip
 * extractContentE 返回结果：dddddhhhh iiiip
 * 二、批量替换文本中的内容，传递参数map集合，key匹配值，value替换值。支持多组数据，支持多次出现即全部替换。返回处理后的字符串（执行代码耗时：1056000 纳秒）
 * 三、循环提取文本内容，重复标签等，从源码中提取图片集等
 * extractContentPro：支持模糊匹配，通配符固定使用 (*) 来表示，并且支持多重通配。返回提取到的内容集合（执行代码耗时：1220600 纳秒）
 * 调用说明： List<String> extractedContents = extractContentPro(originalText, startPattern, endPattern);
 * 参数1： "QQQQQQ\n<li><img src=\"https://111SSS /></li>\n<li><img src=\"https://222SSS /></li>\n<li><img src=\"https://333SSS /></li>\nEEEEEE";
 * 参数2："<li><img(*)src=";
 * 参数3："/>(*)</li>";
 * 返回结果：["https://111SSS, "https://222SSS, "https://333SSS]
 * <p>
 * <p>
 * 七、通过正则表达式替换内容，返回处理后文本。补充说明：如果要过滤指定内容，只要把第三个参数传递空字符串，则可实现过滤。
 * <p>
 * 八、通过正则表达式提取内容，返回提取的内容集合
 * <p>
 * 九、内容摘要，截取字符串指定长度，支持正向和反向截取。汉字和字母都按数量 1 计算
 * <p>
 * 十一、计算文本长度
 * 十二、随机位置插入内容，默认无参则完全随机插入，第三个参数true则避免插入到HTML标签内以防止混乱
 * 十三、通过时间变化，数值变化，字母变化等，批量处理url地址，返回集合
 * 十四、
 * 支持多重模糊匹配，通配符 (*) ，执行效率比没有模糊匹配的 extractContent方法要慢2-3倍；
 * 2。
 */


public class HyExtractContent_ {


    public static void main(String[] args) {

        //long statTime = System.currentTimeMillis();   //毫秒
        long qs = System.nanoTime();        //纳秒


        /** 批量处理url地址，返回集合
         String urlTemplate = "https://www.qq.com/data/180-[param].html";
         // 数字变化
         //        List<String> numericUrls = generateUrls(urlTemplate, "110000-1000000");
         //        System.out.println("数字变化的 URLs:");
         //        numericUrls.forEach(System.out::println);
         // 字母变化
         //        List<String> letterUrls = generateUrls(urlTemplate, "F-Z");
         //        System.out.println("字母变化的 URLs:");
         //        letterUrls.forEach(System.out::println);
         // 日期变化
         //        List<String> dateUrls = generateUrls(urlTemplate, "ddyyyyMM", -10, 0);
         //        System.out.println("日期变化的 URLs（10天前到今天）:");
         //        dateUrls.forEach(System.out::println);
         //
         //        List<String> dateUrlsFuture = generateUrls(urlTemplate, "yyyyddMM", 0, 10);
         //        System.out.println("日期变化的 URLs（今天到10天后）:");
         //        dateUrlsFuture.forEach(System.out::println);
         */

        long js = System.nanoTime();

        long executionTime = js - qs;
        System.out.println("执行代码耗时：" + executionTime + " 纳秒");

    }












}
