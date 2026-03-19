package cn.iocoder.yudao.module.cms.dal.dataobject.questionpackage;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 题库套餐 DO
 *
 * @author 系统生成
 */
@TableName("cms_question_package")
@KeySequence("cms_question_package_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsQuestionPackageDO extends TenantBaseDO {

    /**
     * 套餐ID
     */
    @TableId
    private Long id;

    /**
     * 套餐名称
     */
    private String name;

    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 关联栏目ID（终极栏目，即证书/考试分类）
     */
    private Long columnId;

    /**
     * 套餐价格（单位：分）
     */
    private Integer price;

    /**
     * 原价（单位：分）
     */
    private Integer originalPrice;

    /**
     * 有效期（天），0表示永久有效
     */
    private Integer validDays;

    /**
     * 题目数量限制，0表示不限制
     */
    private Integer questionLimit;

    /**
     * 允许做题次数，0表示不限制
     */
    private Integer practiceLimit;

    /**
     * 套餐描述
     */
    private String description;

    /**
     * 套餐图标
     */
    private String icon;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态
     * @see CommonStatusEnum
     */
    private Integer status;

}