package cn.iocoder.yudao.module.cms.dal.dataobject.content;

import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.datasource.domain.BackupBaseEntity;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import org.springframework.beans.BeanUtils;

/**
 * 文章详情 DO
 *
 * @author Lilia
 */
@TableName(BCmsArticle.TABLE_NAME)
@Data
public class BCmsArticle extends BackupBaseEntity<CmsArticleDO> {

    public static final String TABLE_NAME = DataSourceEnum.BACKUP_TABLE_PREFIX + CmsArticleDO.TABLE_NAME;
    /**
     * 内容ID
     */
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
    public CmsArticleDO toSourceEntity() {
        CmsArticleDO entity = new CmsArticleDO();
        BeanUtils.copyProperties(this, entity);
        return entity;
    }

}