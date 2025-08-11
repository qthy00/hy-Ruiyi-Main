package cn.iocoder.yudao.module.infra.tools.string;

import java.util.*;
import java.util.stream.Collectors;


/**
 * @author hy-yfd
 * @date 2024/9/28 12:11
 * 代码说明：内容摘要功能
 * 1。通过正则表达式将文章分割成句子，句子的结束标志是中文的句号（。）、感叹号（！）和问号（？）。
 * 2。使用简单的词频方法对句子进行评分。每个句子的得分是根据其包含的词汇在整个文章中的频率计算的。
 * 3。根据句子的得分，选择得分最高的若干个句子作为摘要的内容。
 * 4。将选择的句子用空格连接起来并返回。
 */

public class hyAbstract_ {


    public static void main(String[] args) {
        /** 内容摘要功能
         String article = "机器学习是人工智能的一个分支。它涉及到计算机如何从数据中学习并作出决策。"
         + "通过使用算法，计算机可以识别模式并进行预测。"
         + "机器学习已经在许多领域得到了应用，例如自然语言处理和图像识别。";
         String a = "与学习为伴，与智慧同行。《学次元》汇聚资源，引领你不断前行。在学海里航行，让《学次元》为你指引方向。下载学习资源，开启知识之旅。智慧与进步之家，提供丰富资源、精选课程，满足你的学习渴望。";
         // 调用摘要函数，生成摘要
         String summary = summarizeArticle(article, 2);
         System.out.println("生成的摘要: " + summary);
         */
    }


    /**
     * 摘要函数，生成给定文章的摘要
     *
     * @param article      需要摘要的文章内容
     * @param numSentences 需要返回的句子数量
     * @return 文章的摘要内容
     */
    public static String summarizeArticle(String article, int numSentences) {
        // 将文章分割成句子
        String[] sentences = article.split("(?<=。|！|？)");

        // 计算每个句子的得分（基于简单词频）
        Map<String, Double> sentenceScores = scoreSentences(sentences);

        // 根据得分对句子进行排序，选择最重要的句子
        List<String> topSentences = sentenceScores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(numSentences)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 返回摘要内容，句子用空格连接
        return String.join(" ", topSentences);
    }

    /**
     * 给每个句子评分，基于词频的简单方法
     *
     * @param sentences 需要评分的句子数组
     * @return 句子及其对应得分的映射
     */
    public static Map<String, Double> scoreSentences(String[] sentences) {
        Map<String, Double> sentenceScores = new HashMap<>();
        Map<String, Integer> wordFrequencies = getWordFrequencies(sentences);

        // 计算每个句子的得分
        for (String sentence : sentences) {
            double score = 0.0;
            // 分割句子为单词，注意可能的标点符号
            String[] words = sentence.replaceAll("[^\\w]", " ").split("\\s+");
            for (String word : words) {
                // 忽略空字符串和常见词
                if (!word.isEmpty() && !isCommonWord(word)) {
                    score += wordFrequencies.getOrDefault(word, 0);
                }
            }
            sentenceScores.put(sentence, score);
        }

        return sentenceScores;
    }

    /**
     * 计算词频，返回每个词的出现次数
     *
     * @param sentences 需要计算词频的句子数组
     * @return 词及其出现次数的映射
     */
    public static Map<String, Integer> getWordFrequencies(String[] sentences) {
        Map<String, Integer> wordFrequencies = new HashMap<>();
        for (String sentence : sentences) {
            // 分割句子为单词，注意可能的标点符号
            String[] words = sentence.replaceAll("[^\\w]", " ").split("\\s+");
            for (String word : words) {
                if (!word.isEmpty() && !isCommonWord(word)) {
                    wordFrequencies.put(word, wordFrequencies.getOrDefault(word, 0) + 1);
                }
            }
        }
        return wordFrequencies;
    }

    /**
     * 判断一个词是否为常见词
     *
     * @param word 需要判断的词
     * @return true 如果是常见词，false 否则
     */
    private static boolean isCommonWord(String word) {
        // 定义常见词的集合
        Set<String> commonWords = new HashSet<>(Arrays.asList("的", "是", "在", "和", "有", "了", "这", "个", "我", "他", "她", "它"));
        return commonWords.contains(word);
    }


}
