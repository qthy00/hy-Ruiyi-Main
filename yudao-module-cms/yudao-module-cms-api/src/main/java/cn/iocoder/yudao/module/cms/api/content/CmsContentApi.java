package cn.iocoder.yudao.module.cms.api.content;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 08:19
 **/
public interface CmsContentApi {


    Long selectCountByCatalogIdAndStatus(Long catalogId, String status);

    Long selectCountBySiteId(Integer contributorId, Long siteId, String userName, String status);


}
