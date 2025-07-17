package cn.iocoder.yudao.module.tools.controller.app.mentalTest.mbti.vo;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/11 09:59
 **/

import lombok.Data;

import java.util.Map;

@Data
public class MbtiResult {

    private String type;
    private Map<String, Integer> scores;
    private String description;

    public MbtiResult(String type, Map<String, Integer> scores, String description) {
        this.type = type;
        this.scores = scores;
        this.description = description;
    }


}
