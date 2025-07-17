package cn.iocoder.yudao.module.cms.api.content;

import cn.iocoder.yudao.module.cms.api.content.dto.CmsContentDTO;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 08:19
 **/
public interface CmsContentApi {


    Long selectCountByCatalogIdAndStatus(Long catalogId, String status);

    Long selectCountBySiteId(Integer contributorId, Long siteId, String userName, String status);


    List<CmsContentDTO> getContentListByCatalogId(Long catalogId);

    String getContentArticle(Long id);

    void updateArticleLikeCount(Long dataId, Integer voteType, Integer oldVoteType);

    List<CmsToolsDTO> getToolsListBySiteId(Long siteId);

    CmsToolsDTO getToolsByContentId(Long contentId);

}
