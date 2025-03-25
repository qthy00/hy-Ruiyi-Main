package cn.iocoder.yudao.module.search.service;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.search.controller.admin.vo.CmsSearchPageReqVO;
import cn.iocoder.yudao.module.search.controller.admin.vo.CmsSearchQuestionReqVO;
import cn.iocoder.yudao.module.search.dal.doc.CmsQuestionDoc;
import cn.iocoder.yudao.module.search.dal.doc.ESContent;
import cn.iocoder.yudao.module.search.vo.ESContentVO;
import jakarta.validation.Valid;

import java.io.IOException;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/1/20 22:15
 **/
public interface CmsSearchService {
    /**
     * 查询题目列表
     */
    PageResult<CmsQuestionDoc> queryDocument(CmsSearchQuestionReqVO reqVO);
    /**
     * 分页处理文档数据，计算并更新 fingerprint
     *
     * @param pageSize 每页大小
     */
    void updateFingerprint(int pageSize);

    List<List<CmsQuestionDoc>> groupDocuments(Integer threshold) throws IOException;

    PageResult<List<CmsQuestionDoc>> groupDuplicateDocuments(CmsSearchQuestionReqVO reqVO) throws IOException;

    PageResult<ESContentVO> selectDocumentList(CmsSearchPageReqVO reqVO, Long siteId) throws IOException;

}
