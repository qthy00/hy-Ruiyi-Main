package cn.iocoder.yudao.module.cms.dal.dataobject.content.article;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import org.springframework.beans.BeanUtils;

/**
 * 文章详情 DO
 *
 * @author Lilia
 */
@TableName(CmsArticleDO.TABLE_NAME)
@Data
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsArticleDO implements IBackupable<BCmsArticle> {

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