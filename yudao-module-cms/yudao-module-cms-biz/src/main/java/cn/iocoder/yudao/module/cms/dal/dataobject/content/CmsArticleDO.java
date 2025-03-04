package cn.iocoder.yudao.module.cms.dal.dataobject.content;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import lombok.*;
import java.util.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import org.springframework.beans.BeanUtils;

/**
 * 文章详情 DO
 *
 * @author Lilia
 */
@TableName(CmsArticleDO.TABLE_NAME)
@KeySequence("cms_article_detail_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsArticleDO extends BaseDO implements IBackupable<BCmsArticle> {

    public static final String TABLE_NAME = "cms_article_detail";

    /**
     * ID
     */
    @TableId
    private Long contentId;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 文章正文（json格式）
     */
    private String contentHtml;
    /**
     * 分页标题
     */
    private String pageTitles;
    /**
     * 是否下载远程图片
     */
    private Boolean downloadRemoteImage;
    /**
     * 控件类型
     */
    private String format;

    @Override
    public BCmsArticle toBackupEntity() {
        BCmsArticle backupEntity = new BCmsArticle();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }

}