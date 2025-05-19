package cn.iocoder.yudao.module.cms.service.faq;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.faq.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.faq.CmsFaqDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.faq.CmsFaqMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 常见问题 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsFaqServiceImpl implements CmsFaqService {

    @Resource
    private CmsFaqMapper faqMapper;

    @Override
    public Long createFaq(CmsFaqSaveReqVO createReqVO) {
        // 插入
        CmsFaqDO faq = BeanUtils.toBean(createReqVO, CmsFaqDO.class);
        faq.setId(IdUtils.getSnowflakeId());
        faqMapper.insert(faq);
        // 返回
        return faq.getId();
    }

    @Override
    public void updateFaq(CmsFaqSaveReqVO updateReqVO) {
        // 校验存在
        validateFaqExists(updateReqVO.getId());
        // 更新
        CmsFaqDO updateObj = BeanUtils.toBean(updateReqVO, CmsFaqDO.class);
        faqMapper.updateById(updateObj);
    }

    @Override
    public void deleteFaq(Long id) {
        // 校验存在
        validateFaqExists(id);
        // 删除
        faqMapper.deleteById(id);
    }

    private void validateFaqExists(Long id) {
        if (faqMapper.selectById(id) == null) {
            throw exception(FAQ_NOT_EXISTS);
        }
    }

    @Override
    public CmsFaqDO getFaq(Long id) {
        return faqMapper.selectById(id);
    }

    @Override
    public PageResult<CmsFaqDO> getFaqPage(CmsFaqPageReqVO pageReqVO) {
        return faqMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CmsFaqDO> getFaqCommonList() {
        Long siteId = ServletUtils.getCurrentSite();
        return faqMapper.selectList(new LambdaQueryWrapperX<CmsFaqDO>()
                .eq(CmsFaqDO::getSiteId, siteId)
                .eq(CmsFaqDO::getStatus, 1)
                .orderByDesc(CmsFaqDO::getSort, CmsFaqDO::getId));
    }

    @Override
    public void deleteFaqQuestion(Long siteId, String question, Integer category) {
        List<CmsFaqDO> list = faqMapper.selectList(new LambdaQueryWrapperX<CmsFaqDO>()
                .eq(CmsFaqDO::getSiteId, siteId)
                .eq(CmsFaqDO::getQuestion, question)
                .eq(CmsFaqDO::getCategory, category));
        List<Long> ids = list.stream().map(CmsFaqDO::getId).toList();
        if(!list.isEmpty()){
            faqMapper.deleteByIds(ids);
        }
    }

}