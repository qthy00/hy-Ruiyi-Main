package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.mybatis.core.service.BackupServiceImpl;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsArticle;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.BCmsArticleMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsArticleMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.media.BCmsAudioMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.media.CmsAudioMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 22:22
 **/
@Component
public class CmsArticleDAO extends BackupServiceImpl<CmsArticleMapper, CmsArticleDO,
        BCmsArticleMapper, BCmsArticle> {

    @Autowired
    public CmsArticleDAO(@Qualifier("cmsArticleMapper") CmsArticleMapper cmsArticleMapper,
                       @Qualifier("bCmsArticleMapper") BCmsArticleMapper bCmsArticleMapper) {
        super(cmsArticleMapper, bCmsArticleMapper);
    }

    public long countBySiteId(Long siteId) {
        if (!IdUtils.validate(siteId)) {
            return 0;
        }
        return this.count(new LambdaQueryWrapper<CmsArticleDO>()
                .eq(CmsArticleDO::getSiteId, siteId));
    }

    public Page<CmsArticleDO> pageBySiteId(Page<CmsArticleDO> page, Long siteId, List<SFunction<CmsArticleDO, ?>> columns) {
        if (!IdUtils.validate(siteId)) {
            return page;
        }
        LambdaQueryWrapper<CmsArticleDO> q = new LambdaQueryWrapper<CmsArticleDO>()
                .select(StrUtils.isNotEmpty(columns), columns)
                .eq(CmsArticleDO::getSiteId, siteId);
        return this.page(page, q);
    }

    public long countBackupBySiteId(Long siteId) {
        if (!IdUtils.validate(siteId)) {
            return 0;
        }
        return this.getBackupMapper().selectCount(new LambdaQueryWrapper<BCmsArticle>()
                .eq(BCmsArticle::getSiteId, siteId));
    }

    public Page<BCmsArticle> pageBackupBySiteId(Page<BCmsArticle> page, Long siteId, List<SFunction<BCmsArticle, ?>> columns) {
        if (!IdUtils.validate(siteId)) {
            return page;
        }
        return this.getBackupMapper().selectPage(page, new LambdaQueryWrapper<BCmsArticle>()
                .select(StrUtils.isNotEmpty(columns), columns)
                .eq(BCmsArticle::getSiteId, siteId));
    }

    public void removeBackupBatchByIds(List<Long> backupIds) {
        if (StrUtils.isEmpty(backupIds)) {
            return;
        }
        this.getBackupMapper().deleteBatchIds(backupIds);
    }

}
