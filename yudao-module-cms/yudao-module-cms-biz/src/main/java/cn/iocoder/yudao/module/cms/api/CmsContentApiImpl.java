package cn.iocoder.yudao.module.cms.api;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsContentDTO;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.article.CmsArticleMapper;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.tools.CmsToolsService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 08:28
 **/
@Service
@RequiredArgsConstructor
public class CmsContentApiImpl implements CmsContentApi {

    private final CmsContentService cmsContentService;

    private final CmsArticleMapper articleMapper;

    private final CmsToolsService toolsService;


    @Override
    @TenantIgnore
    public Long selectCountByCatalogIdAndStatus(Long catalogId, String status) {
        return cmsContentService.getContentCountByQuery(
                new MPJLambdaWrapper<CmsContentDO>()
                        .leftJoin(CmsContentAssignDO.class, CmsContentAssignDO::getInfoId, CmsContentDO::getId)
                        .eq(CmsContentAssignDO::getCategoryId, catalogId)
                        .eq(CmsContentDO::getStatus, status)
        );
    }

    @Override
    public Long selectCountBySiteId(Integer contributorId, Long siteId, String userName, String status) {
        return cmsContentService.selectCount(
                new LambdaQueryWrapper<CmsContentDO>()
                        .ne(CmsContentDO::getContributorId, contributorId)
                        .eq(CmsContentDO::getSiteId, siteId)
                        .eq(CmsContentDO::getStatus, status)
                        .eq(CmsContentDO::getCreator, userName)
        );
    }

    @Override
    public List<CmsContentDTO> getContentListByCatalogId(Long catalogId) {
        List<CmsContentDO> list = cmsContentService.getContentListByQuery(new MPJLambdaWrapper<CmsContentDO>()
                .leftJoin(CmsContentAssignDO.class, CmsContentAssignDO::getInfoId, CmsContentDO::getId)
                .eq(CmsContentAssignDO::getCategoryId, catalogId));
        return BeanUtils.toBean(list,  CmsContentDTO.class);
    }

    @Override
    public String getContentArticle(Long id) {
        CmsArticleDO cmsArticleDO = articleMapper.selectOne(CmsArticleDO::getContentId, id);
        return cmsArticleDO != null ? cmsArticleDO.getContentHtml() : "";
    }

    @Override
    public void updateArticleLikeCount(Long dataId, Integer voteType, Integer oldVoteType) {
        cmsContentService.updateLikeCount(dataId, voteType, oldVoteType);


    }

    @Override
    public List<CmsToolsDTO> getToolsListBySiteId(Long siteId) {
        List<CmsToolsDO> list = toolsService.dao().lambdaQuery()
                .eq(CmsToolsDO::getSiteId, siteId)
                .orderByAsc(CmsToolsDO::getSeries)
                .list();
        return BeanUtils.toBean(list, CmsToolsDTO.class);
    }

    @Override
    public CmsToolsDTO getToolsByContentId(Long contentId) {
        CmsToolsDO toolsDO = toolsService.dao()
                .getOne(new LambdaQueryWrapperX<CmsToolsDO>()
                        .eq(CmsToolsDO::getContentId, contentId)
                        .last("limit 1")
                );
        return toolsDO != null ? BeanUtils.toBean(toolsDO, CmsToolsDTO.class) : null;
    }


}
