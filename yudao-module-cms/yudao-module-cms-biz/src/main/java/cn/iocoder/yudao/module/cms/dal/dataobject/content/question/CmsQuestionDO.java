package cn.iocoder.yudao.module.cms.dal.dataobject.content.question;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.Map;

/**
 * 考试类信息主表 DO
 *
 * @author Lilia
 */
@TableName(value = CmsQuestionDO.TABLE_NAME, autoResultMap = true)
@Data
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsQuestionDO implements IBackupable<BCmsQuestionDO> {

    public static final String TABLE_NAME = "cms_models_question";

    /**
     * ID
     */
    @TableId
    private Long id;
    /**
     * 所属内容ID
     */
    private Long contentId;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 题目类型[0单项,1多选,2不定项,3判断,4填空,5简答,6案例,8复合]
     */
    private Integer type;
    /**
     * 来源类型【1采集题,2AI出题,3历年真题,4章节题,5用户上传】
     */
    private Integer sourceType;
    /**
     * 试题难度[1-10星]
     */
    private Integer difficulty;
    /**
     * 题面内容
     */
    private String content;
    /**
     * 题面选项
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, String> options;
    /**
     * 正确答案
     */
    private String answer;
    /**
     * 答案解析
     */
    private String analysis;
    /**
     * 题目考点
     */
    private String point;
    /**
     * 题目出处参考-弃用
     */
    private String origin;
    /**
     * 全栈答题次数
     */
    private Long num;
    /**
     * 正确次数
     */
    private Long correctNum;
    /**
     * 是否分配科目
     */
    private Integer subjected;
    /**
     * 是否已去重
     */
    private Boolean duplicated;
    /**
     * 父级ID
     */
    private Long parentId;
    /**
     * 所辖题目类型
     */
    private Integer parentSonType;
    /**
     * 子题顺序
     */
    private Integer parentSonOrder;
    /**
     * 父题目 通用题干
     */
    private String parentQuestion;
    /**
     * 题目年份
     */
    private Integer year;
    /**
     * 题目指纹
     */
    private Long fingerprint;
    /**
     * 是否AI处理
     */
    private Boolean aiHandle;

    /**
     * 题目归属
     */
    @TableField(exist = false)
    private List<CmsClassificationsReqVO> classifications;


    @TableField(exist = false)
    private Long uncheckId;

    @Override
    public BCmsQuestionDO toBackupEntity() {
        BCmsQuestionDO backupEntity = new BCmsQuestionDO();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }

}