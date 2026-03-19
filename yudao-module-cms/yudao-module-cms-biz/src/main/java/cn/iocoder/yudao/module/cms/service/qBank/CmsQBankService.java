package cn.iocoder.yudao.module.cms.service.qBank;

import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.TagExamInfoVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppExamDetailRespVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppQBankExamReqVO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * @author Lilia
 * @Description 题库相关
 * @date 2026/1/20 22:52
 **/
public interface CmsQBankService {


    List<TagExamInfoVO> getExamInfo(@Valid AppQBankExamReqVO reqVO);

    /**
     * 获取考试详情
     *
     * @param catalogId 栏目ID
     * @param siteId    站点ID
     * @return 考试详情
     */
    AppExamDetailRespVO getExamDetail(Long catalogId, Long siteId);
}