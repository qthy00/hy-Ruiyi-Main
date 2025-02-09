package cn.iocoder.yudao.module.cms.api;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.api.question.CmsQuestionApi;
import cn.iocoder.yudao.module.cms.api.question.dto.QuestionDto;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/6 19:38
 **/
@Service
public class CmsQuestionApiImpl implements CmsQuestionApi {

    @Resource
    private CmsContentService cmsContentService;


    @Override
    public List<QuestionDto> selectQuestionsByPage(int offset, int pageSize) {
        List<CmsContentDO> result = cmsContentService.selectQuestionsByPage(offset, pageSize);
        return BeanUtils.toBean(result, QuestionDto.class);
    }

    @Override
    public void updateFingerprints(List<QuestionDto> documents) {
        cmsContentService.updateFingerprints(BeanUtils.toBean(documents, CmsContentDO.class));
    }

    @Override
    public void updateFingerprint(Long id, Long fingerprint) {
        cmsContentService.updateFingerprint(id, fingerprint);
    }
}
