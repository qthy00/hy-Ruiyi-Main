package cn.iocoder.yudao.module.cms.dal.dao;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.mybatis.core.service.BackupServiceImpl;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.BCmsContentMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.constraints.NotNull;
import org.apache.poi.ss.formula.functions.T;
import org.checkerframework.checker.units.qual.N;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import java.util.Collection;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 17:28
 **/
@Component
public class CmsContentDAO extends BackupServiceImpl<CmsContentMapper, CmsContentDO, BCmsContentMapper, BCmsContent> {
    @Autowired
    public CmsContentDAO(@Qualifier("cmsContentMapper") CmsContentMapper mainMapper,
                         @Qualifier("bCmsContentMapper") BCmsContentMapper backupMapper) {
        super(mainMapper, backupMapper);
    }

    public final List<BCmsContent> listBackupContentByIds(@NotNull Collection<Long> backupIds,
                                                          List<SFunction<BCmsContent, ?>> columns) {
        if (backupIds.isEmpty()) {
            return List.of();
        }
        LambdaQueryWrapper<BCmsContent> q = new LambdaQueryWrapper<BCmsContent>()
                .select(StrUtils.isNotEmpty(columns), columns)
                .in(BCmsContent::getBackupId, backupIds);
        return this.getBackupMapper().selectList(q);
    }

    public final List<BCmsContent> listBackupContentByContentIds(@NotNull Collection<Long> contentIds,
                                                                 List<SFunction<BCmsContent, ?>> columns) {
        if (contentIds.isEmpty()) {
            return List.of();
        }
        LambdaQueryWrapper<BCmsContent> q = new LambdaQueryWrapper<BCmsContent>()
                .select(StrUtils.isNotEmpty(columns), columns)
                .in(BCmsContent::getId, contentIds);
        return this.getBackupMapper().selectList(q);
    }

    public long countBySiteId(Long siteId) {
        if (!IdUtils.validate(siteId)) {
            return 0;
        }
        return this.count(new LambdaQueryWrapper<CmsContentDO>()
                .eq(CmsContentDO::getSiteId, siteId));
    }

    public Page<CmsContentDO> pageBySiteId(Page<CmsContentDO> page, Long siteId, List<SFunction<CmsContentDO, ?>> columns) {
        if (!IdUtils.validate(siteId)) {
            return page;
        }
        LambdaQueryWrapper<CmsContentDO> q = new LambdaQueryWrapper<CmsContentDO>()
                .select(StrUtils.isNotEmpty(columns), columns)
                .eq(CmsContentDO::getSiteId, siteId);
        return this.page(page, q);
    }

    public long countBackupBySiteId(Long siteId) {
        if (!IdUtils.validate(siteId)) {
            return 0;
        }
        return this.getBackupMapper().selectCount(new LambdaQueryWrapper<BCmsContent>()
                .eq(BCmsContent::getSiteId, siteId));
    }

    public Page<BCmsContent> pageBackupBySiteId(Page<BCmsContent> page, Long siteId, List<SFunction<BCmsContent, ?>> columns) {
        if (!IdUtils.validate(siteId)) {
            return page;
        }
        return this.getBackupMapper().selectPage(page, new LambdaQueryWrapper<BCmsContent>()
                .select(StrUtils.isNotEmpty(columns), columns)
                .eq(BCmsContent::getSiteId, siteId));
    }

    public void removeBackupBatchByIds(List<Long> backupIds) {
        if (StrUtils.isEmpty(backupIds)) {
            return;
        }
        this.getBackupMapper().deleteByIds(backupIds);
    }


}
