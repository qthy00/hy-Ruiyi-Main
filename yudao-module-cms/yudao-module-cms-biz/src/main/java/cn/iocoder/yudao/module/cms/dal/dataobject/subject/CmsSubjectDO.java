package cn.iocoder.yudao.module.cms.dal.dataobject.subject;

import cn.iocoder.yudao.framework.mybatis.core.type.LongListTypeHandler;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectWithChapterVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import org.apache.catalina.LifecycleState;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 科目 DO
 *
 * @author Lilia
 */
@TableName(value = CmsSubjectDO.TABLE_NAME, autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsSubjectDO extends BaseDO {

    public static final String TABLE_NAME = "cms_column_subject";

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 科目名
     */
    private String name;
    /*
      科目简称
     */
    private String aliasName;
    /*
       所属站点
      */
    private Long siteId;
    /*
      关联栏目
     */
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> categoryIds;
    /*
       是否为默认科目
      */
    private Integer isDefault;
    /*
   是否为公共科目
  */
    private Boolean isPublic;
    /*
       排序
      */
    private Integer myOrder;
    /*
       其他属性
      */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private CmsSubjectWithChapterVO.SubjectInfo properties;




}