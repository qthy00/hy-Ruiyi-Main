package cn.iocoder.yudao.module.cms.api.content;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsContentDTO;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;

import java.util.List;
import java.util.Set;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 08:19
 **/
public interface CmsContentApi {


    Long selectCountByCatalogIdAndStatus(Long catalogId, String status);

    Long selectCountBySiteId(Integer contributorId, Long siteId, String userName, String status);


    List<CmsContentDTO> getContentListByCatalogId(Long catalogId);

    List<CmsContentDTO> getContentListByIds(Set<Long> contentIds);

    String getContentArticle(Long id);

    void updateArticleLikeCount(Long dataId, Integer voteType, Integer oldVoteType);

    List<CmsToolsDTO> getToolsListBySiteId(Long siteId);

    CmsToolsDTO getToolsByContentId(Long contentId);
    List<CmsToolsDTO> getToolsByContentIds(Set<Long> contentIds);

    List<CmsToolsDTO> getToolsListBySiteIdAndName(Long siteId, String name);

    PageResult<CmsToolsDTO> getToolsPageByAffiliate(PageParam pageParam, Long siteId);

    CmsToolsDTO getToolsBySeries(Integer toolsSeries);
}
