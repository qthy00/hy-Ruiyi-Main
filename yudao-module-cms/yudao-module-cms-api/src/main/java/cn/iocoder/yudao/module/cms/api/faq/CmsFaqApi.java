package cn.iocoder.yudao.module.cms.api.faq;

import cn.iocoder.yudao.module.cms.api.faq.dto.CmsFaqSaveDTO;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 08:19
 **/
public interface CmsFaqApi {

    void createFaqQuestion(CmsFaqSaveDTO reqVO);

    void deleteFaqQuestion(Long siteId, String question, Integer category);
}
