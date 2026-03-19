package cn.iocoder.yudao.module.cms.api;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsContentDTO;
import cn.iocoder.yudao.module.cms.api.faq.CmsFaqApi;
import cn.iocoder.yudao.module.cms.api.faq.dto.CmsFaqSaveDTO;
import cn.iocoder.yudao.module.cms.controller.admin.faq.vo.CmsFaqSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.article.CmsArticleMapper;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.faq.CmsFaqService;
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
public class CmsFaqApiImpl implements CmsFaqApi {

    private final CmsFaqService faqService;


    @Override
    public void createFaqQuestion(CmsFaqSaveDTO reqVO) {
        faqService.createFaq(BeanUtils.toBean(reqVO,  CmsFaqSaveReqVO.class));
    }

    @Override
    public void deleteFaqQuestion(Long siteId, String question, Integer category) {
        faqService.deleteFaqQuestion(siteId, question, category);
    }
}
