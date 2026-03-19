package cn.iocoder.yudao.module.cms.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * @author Lilia
 * @Description  * 版权范围枚举类
 *                 定义内容使用的版权授权范围，匹配《著作权法》相关条款及常见业务场景
 * @date 2025/11/3 12:44
 **/
@Getter
@AllArgsConstructor
public enum CopyrightScopeEnum {
    // 个人非商业使用
    PRIVATE_NON_COMM("PRIVATE_NON_COMM", "个人非商业使用", "仅限个人用于学习、研究、欣赏，无任何盈利行为，不得公开传播或二次修改"),

    // 企业商用使用
    ENTERPRISE_COMM("ENTERPRISE_COMM", "企业商用使用", "企业/商家用于经营相关盈利活动，含营销推广、产品包装、付费内容等，需获得完整商用授权"),

    // 教育非商用使用
    EDU_NON_COMM("EDU_NON_COMM", "教育非商用使用", "教育机构用于教学、科研，无盈利性质的使用，需标注原作者及作品来源"),

    // 媒体报道使用
    MEDIA_REPORT("MEDIA_REPORT", "媒体报道使用", "新闻媒体为报道时事新闻，不可避免地再现或引用已发表作品，需符合“新闻必要性”"),

    // 政府公共事务使用
    GOV_PUBLIC("GOV_PUBLIC", "政府公共事务使用", "政府机关/事业单位用于公共管理、政策宣传、公益通知，无商业属性"),

    // 衍生创作使用
    DERIVATIVE_CREATION("DERIVATIVE_CREATION", "衍生创作使用", "基于原作品进行二次创作（改编、剪辑、重组等），需明确是否附带“商用权限”"),

    // 有限范围传播
    LIMITED_DIST("LIMITED_DIST", "有限范围传播", "仅在特定封闭范围使用，不公开扩散，无盈利行为，范围需明确界定"),

    // 公益慈善使用
    CHARITY_WELFARE("CHARITY_WELFARE", "公益慈善使用", "公益组织用于慈善活动宣传、救助项目推广，无任何盈利或商业关联");


    /**
     * 枚举编码（数据库存储用）
     */
    @EnumValue
    private final String code;

    /**
     * 枚举名称（前端展示用）
     */
    private final String name;

    /**
     * 详细说明（版权协议或系统备注用）
     */
    private final String description;



    // -------------------- 常用方法 --------------------

    /**
     * 根据编码获取枚举
     * @param code 枚举编码
     * @return 匹配的枚举，无匹配时返回null
     */
    public static CopyrightScopeEnum getByCode(String code) {
        if (code == null || code.isEmpty()) {
            return null;
        }
        for (CopyrightScopeEnum scope : values()) {
            if (scope.code.equals(code)) {
                return scope;
            }
        }
        return null;
    }

    /**
     * 获取所有枚举的列表（用于前端下拉选择等场景）
     * @return 包含所有枚举的列表
     */
    public static List<CopyrightScopeEnum> getAll() {
        return Arrays.asList(values());
    }

    /**
     * 检查编码是否有效
     * @param code 枚举编码
     * @return 有效返回true，否则false
     */
    public static boolean isValidCode(String code) {
        return getByCode(code) != null;
    }


}
