package cn.iocoder.yudao.module.cms.service.faq;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.faq.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.faq.CmsFaqDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 常见问题 Service 接口
 *
 * @author Lilia
 */
public interface CmsFaqService {

    /**
     * 创建常见问题
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFaq(@Valid CmsFaqSaveReqVO createReqVO);

    /**
     * 更新常见问题
     *
     * @param updateReqVO 更新信息
     */
    void updateFaq(@Valid CmsFaqSaveReqVO updateReqVO);

    /**
     * 删除常见问题
     *
     * @param id 编号
     */
    void deleteFaq(Long id);

    /**
     * 获得常见问题
     *
     * @param id 编号
     * @return 常见问题
     */
    CmsFaqDO getFaq(Long id);

    /**
     * 获得常见问题分页
     *
     * @param pageReqVO 分页查询
     * @return 常见问题分页
     */
    PageResult<CmsFaqDO> getFaqPage(CmsFaqPageReqVO pageReqVO);

    List<CmsFaqDO> getFaqCommonList();

    void deleteFaqQuestion(Long siteId, String question, Integer category);
}