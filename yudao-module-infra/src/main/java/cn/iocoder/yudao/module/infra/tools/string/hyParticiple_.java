package cn.iocoder.yudao.module.infra.tools.string;


import com.huaban.analysis.jieba.JiebaSegmenter;
import com.huaban.analysis.jieba.SegToken;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


/**
 * @author hy-yfd
 * @date 2024/9/28 12:19
 * 代码说明：文章提取搜索关键词。
 * 1。引入第三方库【jieba】，测试环境版本为1.0.2
 */


public class hyParticiple_ {

    public static void main(String[] args) {
        /** 引入库 分词*/
        String article = "与学习为伴，与智慧同行。《学次元》汇聚资源，引领你不断前行。在学海里航行，让《学次元》为你指引方向。下载学习资源，开启知识之旅。智慧与进步之家，提供丰富资源、精选课程，满足你的学习渴望。";
        int numKeywords = 50; // 要提取的关键词个数
        int minLength = 2;   // 限制每个词的最小长度
        int maxLength = 10;   // 限制每个词的最大长度

        List<String> keywords = extractKeywordsGL(article, numKeywords, minLength, maxLength);
        System.out.println("提取的关键词: " + keywords);


        /** 原生调用，输出所有结果
        JiebaSegmenter segmenter = new JiebaSegmenter();
        String text = "与学习为伴，与智慧同行。《学次元》汇聚资源，引领你不断前行。在学海里航行，让《学次元》为你指引方向。下载学习资源，开启知识之旅。智慧与进步之家，提供丰富资源、精选课程，满足你的学习渴望。";

        List<String> words = segmenter.sentenceProcess(text);
        System.out.println("分词结果: " + words);
         */
    }




    // 常用的无意义词
    private static final Set<String> COMMON_WORDS = new HashSet<>(Arrays.asList(
            "的", "了", "在", "是", "与", "和", "就", "有", "我", "他", "她", "它", "这", "那", "一个", "并", "也", "会", "能", "去", "对"
            // 可以添加更多常用词
    ));


    public static List<String> extractKeywords(String text, int numKeywords, int minLength, int maxLength) {
        JiebaSegmenter segmenter = new JiebaSegmenter();

        // 分词
        List<SegToken> tokens = segmenter.process(text, JiebaSegmenter.SegMode.INDEX);

        // 统计词频
        Map<String, Integer> wordFrequency = new HashMap<>();

        // 正则表达式用于过滤非字母数字字符
        Pattern pattern = Pattern.compile("[^a-zA-Z0-9\u4E00-\u9FA5]+"); // 允许汉字、字母和数字

        for (SegToken token : tokens) {
            String word = token.word;

            // 限制词的长度范围，并过滤掉无效词（纯符号）
            if (word.length() >= minLength && word.length() <= maxLength && !pattern.matcher(word).matches()) {
                wordFrequency.put(word, wordFrequency.getOrDefault(word, 0) + 1);
            }
        }

        // 按照词频排序并提取高频词
        List<String> topKeywords = wordFrequency.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(numKeywords)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        return topKeywords;
    }

    public static List<String> extractKeywordsGL(String text, int numKeywords, int minLength, int maxLength) {
        JiebaSegmenter segmenter = new JiebaSegmenter();

        // 分词
        List<SegToken> tokens = segmenter.process(text, JiebaSegmenter.SegMode.INDEX);

        // 统计词频
        Map<String, Integer> wordFrequency = new HashMap<>();

        // 正则表达式用于过滤非字母数字字符
        Pattern pattern = Pattern.compile("[^a-zA-Z0-9\u4E00-\u9FA5]+"); // 允许汉字、字母和数字

        for (SegToken token : tokens) {
            String word = token.word;

            // 限制词的长度范围，并过滤掉常用词和无效词（纯符号）
            if (word.length() >= minLength && word.length() <= maxLength &&
                    !COMMON_WORDS.contains(word) && !pattern.matcher(word).matches()) {
                wordFrequency.put(word, wordFrequency.getOrDefault(word, 0) + 1);
            }
        }

        // 按照词频排序并提取高频词
        List<String> topKeywords = wordFrequency.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(numKeywords)
                .map(Map.Entry::getKey)
                .distinct() // 确保唯一性
                .collect(Collectors.toList());

        return topKeywords;
    }
}
