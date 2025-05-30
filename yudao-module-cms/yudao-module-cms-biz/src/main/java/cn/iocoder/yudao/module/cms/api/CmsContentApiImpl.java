package cn.iocoder.yudao.module.cms.api;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsContentDTO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.article.CmsArticleMapper;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.member.enums.like.MemberLikeVoteTypeEnum;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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




    @Override
    public Long selectCountByCatalogIdAndStatus(Long catalogId, String status) {
        return cmsContentService.selectCount(
                new LambdaQueryWrapper<CmsContentDO>()
                        .eq(CmsContentDO::getCatalogId, catalogId)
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
        List<CmsContentDO> list = cmsContentService.selectListByQuery(new LambdaQueryWrapperX<CmsContentDO>()
                .eq(CmsContentDO::getCatalogId, catalogId));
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


}
