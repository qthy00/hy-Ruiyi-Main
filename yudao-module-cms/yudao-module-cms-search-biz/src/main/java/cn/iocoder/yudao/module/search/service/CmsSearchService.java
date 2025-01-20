package cn.iocoder.yudao.module.search.service;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.search.controller.admin.vo.CmsSearchQuestionReqVO;
import cn.iocoder.yudao.module.search.vo.CmsQuestionDoc;
import jakarta.validation.Valid;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/20 22:15
 **/
public interface CmsSearchService {
    /**
     * 查询题目列表
     */
    PageResult<CmsQuestionDoc> queryDocument(@Valid CmsSearchQuestionReqVO reqVO);
}
