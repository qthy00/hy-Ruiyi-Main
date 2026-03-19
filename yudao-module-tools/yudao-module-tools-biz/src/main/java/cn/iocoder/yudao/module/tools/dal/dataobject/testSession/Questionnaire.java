package cn.iocoder.yudao.module.tools.dal.dataobject.testSession;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/11 10:39
 **/
@Data
public class Questionnaire {

    private Integer id;

    private String text; // 问题文本
    private String dimension; // 维度：EI, SN, TF, JP

    private String optionA; // 选项A文本
    private String optionB; // 选项B文本

    private String optionAValue; // A代表哪一端（如 E）
    private String optionBValue; // B代表哪一端（如 I）
}
