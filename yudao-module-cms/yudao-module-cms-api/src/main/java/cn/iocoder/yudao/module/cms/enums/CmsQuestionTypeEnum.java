package cn.iocoder.yudao.module.cms.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-24 10:20
 **/
@Getter
@AllArgsConstructor
public enum CmsQuestionTypeEnum {

    // ==================题库-题目来源===========================
    COLLECTION(1, "采集题"),
    AI(2, "AI出题"),
    PAST_PAPER(3, "历年真题"),
    CHAPTER(4, "章节题"),
    USER_UPLOAD(5, "用户上传"),
    ;

    @EnumValue
    private final Integer code;
    private final String name;
}
