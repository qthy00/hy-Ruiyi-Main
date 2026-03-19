package cn.iocoder.yudao.module.member.enums.tool;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/17 12:44
 **/
@AllArgsConstructor
@Getter
public enum ToolAccessTypeEnum {

    LIFETIME("lifetime"),
    SUBSCRIPTION("subscription"),
    COUNT("count"),
    TRIAL("trial"),
    ;

    private final String name;

}
