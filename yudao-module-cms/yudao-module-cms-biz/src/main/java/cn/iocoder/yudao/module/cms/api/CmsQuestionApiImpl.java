package cn.iocoder.yudao.module.cms.api;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.api.question.CmsQuestionApi;
import cn.iocoder.yudao.module.cms.api.question.dto.QuestionDto;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsExamDO;
import cn.iocoder.yudao.module.cms.service.content.exam.CmsExamService;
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
    private CmsExamService cmsExamService;


    @Override
    public List<QuestionDto> selectQuestionsByPage(int offset, int pageSize) {
        List<CmsExamDO> result = cmsExamService.selectQuestionsByPage(offset, pageSize);
        return BeanUtils.toBean(result, QuestionDto.class);
    }

    @Override
    public void updateFingerprints(List<QuestionDto> documents) {
        cmsExamService.updateFingerprints(BeanUtils.toBean(documents, CmsExamDO.class));
    }

    @Override
    public void updateFingerprint(Long id, Long fingerprint) {
        cmsExamService.updateFingerprint(id, fingerprint);
    }
}
