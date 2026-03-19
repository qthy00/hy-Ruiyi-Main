package cn.iocoder.yudao.module.cms.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Lilia
 * @Description  试卷状态枚举
 * @date 2025/9/10 13:35
 **/
@Getter
@AllArgsConstructor
public enum CmsExamPaperStatusEnum {

    UNSUBMITTED(0, "未交卷"),
    SUBMITTED(1, "已交卷"),
    AUDITING(2, "批改中"),
    AUDITED(3, "已批改");

    @EnumValue
    private final Integer status;
    private final String name;
}
