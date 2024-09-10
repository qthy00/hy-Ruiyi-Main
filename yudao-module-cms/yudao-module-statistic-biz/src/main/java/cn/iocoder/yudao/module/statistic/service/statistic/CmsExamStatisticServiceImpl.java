package cn.iocoder.yudao.module.statistic.service.statistic;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.statistic.controller.admin.statistic.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.statistic.CmsExamStatisticDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.statistic.dal.mysql.statistic.CmsExamStatisticMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.statistic.enums.ErrorCodeConstants.*;

/**
 * 用户答题统计 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class CmsExamStatisticServiceImpl implements CmsExamStatisticService {

    @Resource
    private CmsExamStatisticMapper cmsExamStatisticMapper;

    @Override
    public Long createCmsExamStatistic(CmsExamStatisticSaveReqVO createReqVO) {
        // 插入
        CmsExamStatisticDO cmsExamStatistic = BeanUtils.toBean(createReqVO, CmsExamStatisticDO.class);
        cmsExamStatisticMapper.insert(cmsExamStatistic);
        // 返回
        return cmsExamStatistic.getId();
    }

    @Override
    public void updateCmsExamStatistic(CmsExamStatisticSaveReqVO updateReqVO) {
        // 校验存在
        validateCmsExamStatisticExists(updateReqVO.getId());
        // 更新
        CmsExamStatisticDO updateObj = BeanUtils.toBean(updateReqVO, CmsExamStatisticDO.class);
        cmsExamStatisticMapper.updateById(updateObj);
    }

    @Override
    public void deleteCmsExamStatistic(Long id) {
        // 校验存在
        validateCmsExamStatisticExists(id);
        // 删除
        cmsExamStatisticMapper.deleteById(id);
    }

    private void validateCmsExamStatisticExists(Long id) {
        if (cmsExamStatisticMapper.selectById(id) == null) {
            throw exception(CMS_EXAM_STATISTIC_NOT_EXISTS);
        }
    }

    @Override
    public CmsExamStatisticDO getCmsExamStatistic(Long id) {
        return cmsExamStatisticMapper.selectById(id);
    }

    @Override
    public PageResult<CmsExamStatisticDO> getCmsExamStatisticPage(CmsExamStatisticPageReqVO pageReqVO) {
        return cmsExamStatisticMapper.selectPage(pageReqVO);
    }

}