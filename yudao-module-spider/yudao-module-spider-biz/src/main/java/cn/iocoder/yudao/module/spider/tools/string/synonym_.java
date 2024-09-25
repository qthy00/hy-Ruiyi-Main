package cn.iocoder.yudao.module.system.tools.string;

import java.util.*;


import java.util.Random;


/**
 * @author hy-yfd
 * @date 2024年09月24日 5:02
 */
public class synonym_ {


    public static void main(String[] args) {
        /** 同义词替换 */
        Map<String, List<String>> synonymMap = new HashMap<>();
        synonymMap.put("快速", Arrays.asList("迅速", "飞快", "快捷"));
        synonymMap.put("聪明", Arrays.asList("智慧", "机智", "伶俐"));
        synonymMap.put("美丽", Arrays.asList("漂亮", "迷人", "好看"));
        // 要替换的文本
        String text = "他是一个非常聪明的人，解决问题非常快速，长得也很美丽。";
        // 进行同义词替换
        String replacedText = replaceSynonyms(text, synonymMap);
        System.out.println("替换后的文本: " + replacedText);


    }


    /**
     * 同义词替换功能
     *
     * @param text       要替换的文本
     * @param synonymMap 同义词词典，键是要匹配的词，值是同义词列表
     * @return 替换后的文本
     */
    public static String replaceSynonyms(String text, Map<String, List<String>> synonymMap) {
        // 遍历同义词词典，找到匹配的词进行替换
        for (Map.Entry<String, List<String>> entry : synonymMap.entrySet()) {
            String word = entry.getKey();
            List<String> synonyms = entry.getValue();

            // 如果文本中包含要替换的词，则进行替换
            if (text.contains(word)) {
                // 随机选择一个同义词
                String synonym = synonyms.get(new Random().nextInt(synonyms.size()));
                // 使用替换功能
                text = text.replace(word, synonym);
            }
        }

        return text;
    }


}
