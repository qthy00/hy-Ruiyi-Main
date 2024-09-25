package cn.iocoder.yudao.module.cms.dal.dataobject.column;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 科目 DO
 *
 * @author Lilia
 */
@TableName("cms_column_cate_subject")
@Data
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsColumnSubjectDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 标签ID
     */
    private Long subjectId;
    /**
     * 栏目ID
     */
    private Long categoryId;

}