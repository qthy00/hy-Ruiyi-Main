package cn.iocoder.yudao.module.system.tools.string;

import java.util.*;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;

/**
 * @author hy-yfd
 * @date 2024年09月24日 5:14
 */
public class contentCore_ {

    // 主函数，调用文章摘要功能
    public static void main(String[] args) {
        /** 文章核心摘要
        String article = "荣耀崛起官方版是一款休闲的放置回合制游戏，是时下非常火爆的一款放置类手游，因为该游戏有着得天独厚的优势和福利，吸引了海量玩家的加入。值得一提的是，荣耀崛起官方版主打Q版画风，不仅把人物模型设计成一个个非常Q萌的形象，而且在战斗画面上，也去除了血腥与暴力，更多地是将战斗特效化，形象化，让玩家能在游戏中感受休闲解压，放松身心。既然是放置类游戏，那最关键的就是与玩家们结伴的小伙伴们，在荣耀崛起最新版手游中，此类小伙伴被称为英雄，当玩家收集到了他们，那他们将会终身陪伴在左右，为我们战斗，尽心尽力，而且游戏为大家准备了众多Q萌霸气的英雄，助力玩家闯荡在这片大陆。";
        int summarySize = 1;  // 要生成摘要的句子数
        // 调用摘要函数
        String summary = summarizeArticle(article, summarySize);
        System.out.println("摘要: " + summary);
         */

        /** 提取文章关键词 */
        //String article = "荣耀崛起官方版是一款休闲的放置回合制游戏，是时下非常火爆的一款放置类手游，因为该游戏有着得天独厚的优势和福利，吸引了海量玩家的加入。值得一提的是，荣耀崛起官方版主打Q版画风，不仅把人物模型设计成一个个非常Q萌的形象，而且在战斗画面上，也去除了血腥与暴力，更多地是将战斗特效化，形象化，让玩家能在游戏中感受休闲解压，放松身心。既然是放置类游戏，那最关键的就是与玩家们结伴的小伙伴们，在荣耀崛起最新版手游中，此类小伙伴被称为英雄，当玩家收集到了他们，那他们将会终身陪伴在左右，为我们战斗，尽心尽力，而且游戏为大家准备了众多Q萌霸气的英雄，助力玩家闯荡在这片大陆。";
        String article = "自然语言处理是人工智能领域中的重要分支。自然语言处理旨在实现计算机对自然语言的理解、处理与生成。"
                + "在过去的几十年里，自然语言处理取得了许多重要进展，尤其是在机器翻译、文本摘要和情感分析等任务上。"
                + "通过使用深度学习模型，NLP正在成为许多领域的核心技术。";
        int numKeywords = 3;  // 指定提取关键词个数
        String separator = ", ";  // 指定关键词之间的分隔符

        // 调用提取关键词函数
        String keywords = extractKeywords(article, numKeywords, separator);
        System.out.println("提取的关键词: " + keywords);
    }



    // 提取关键词的函数
    public static String extractKeywords(String article, int numKeywordGroups, String separator) {
        // 分词，将文章拆分为词语短语，可以使用不同的分词方法
        List<String> words = splitIntoWords(article);

        // 计算词频
        Map<String, Integer> wordFrequency = calculateWordFrequency(words);

        // 按词频排序并提取高频词
        List<String> topKeywords = wordFrequency.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(numKeywordGroups)  // 限制提取的关键词组数
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 将关键词用指定的分隔符拼接起来
        return String.join(separator, topKeywords);
    }

    // 分词函数
    public static List<String> splitIntoWords(String article) {
        // 通过正则表达式实现简单的分词，可以替换为更好的分词库如 Jieba
        return Arrays.asList(article.split("[，。！？、\\s]+"));
    }

    // 计算词频的函数
    public static Map<String, Integer> calculateWordFrequency(List<String> words) {
        Map<String, Integer> wordFrequency = new HashMap<>();
        for (String word : words) {
            // 只统计长度大于1的词组，避免无效词
            if (StringUtils.isNotEmpty(word) && word.length() > 1) {
                wordFrequency.put(word, wordFrequency.getOrDefault(word, 0) + 1);
            }
        }
        return wordFrequency;
    }









    // 摘要函数
    public static String summarizeArticle(String article, int numSentences) {
        // 将文章分割成句子
        String[] sentences = article.split("(?<=。|！|？)");

        // 计算每个句子的得分（基于TF-IDF或简单词频）
        Map<String, Double> sentenceScores = scoreSentences(sentences);

        // 根据得分对句子进行排序，选择最重要的句子
        List<String> topSentences = sentenceScores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(numSentences)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 返回摘要内容
        return String.join(" ", topSentences);
    }

    // 给每个句子评分，简单地基于词频
    public static Map<String, Double> scoreSentences(String[] sentences) {
        Map<String, Double> sentenceScores = new HashMap<>();
        Map<String, Integer> wordFrequencies = getWordFrequencies(sentences);

        for (String sentence : sentences) {
            double score = 0.0;
            String[] words = sentence.split("\\s+");
            for (String word : words) {
                score += wordFrequencies.getOrDefault(word, 0);
            }
            sentenceScores.put(sentence, score);
        }

        return sentenceScores;
    }

    // 计算词频
    public static Map<String, Integer> getWordFrequencies(String[] sentences) {
        Map<String, Integer> wordFrequencies = new HashMap<>();
        for (String sentence : sentences) {
            String[] words = sentence.split("\\s+");
            for (String word : words) {
                wordFrequencies.put(word, wordFrequencies.getOrDefault(word, 0) + 1);
            }
        }
        return wordFrequencies;
    }

}
