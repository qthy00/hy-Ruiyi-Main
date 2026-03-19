package cn.iocoder.yudao.module.cms.dal.dataobject.content;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * @author Lilia
 * @Description 信息分配表 DO
 * @date 2024-06-27 13:53
 **/
@TableName("cms_info_exam_assign")
@Data
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsContentAssignDO {
    /**
     * 题目ID
     */
    @TableId
    private Long infoId;
    /**
     * 栏目ID
     */
    private Long categoryId;
    /**
     * 栏目名
     */
    private String categoryName;
    /**
     * 科目ID
     */
    private Long subjectId;
    /**
     * 科目名
     */
    private String subjectName;
    /**
     * 章节ID
     */
    private Long chapterId;
    /**
     * 章节名
     */
    private String chapterName;
    /**
     * 小节ID
     */
    private Long sectionId;
    /**
     * 小节名
     */
    private String sectionName;
    /**
     * 租户ID
     */
    private Long tenantId;

}