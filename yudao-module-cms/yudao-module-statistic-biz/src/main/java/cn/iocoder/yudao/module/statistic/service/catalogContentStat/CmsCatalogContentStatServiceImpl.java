package cn.iocoder.yudao.module.statistic.service.catalogContentStat;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.statistic.controller.admin.catalogContentStat.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.catalogContentStat.CmsCatalogContentStatDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.statistic.dal.mysql.catalogContentStat.CmsCatalogContentStatMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.statistic.enums.ErrorCodeConstants.*;

/**
 * 栏目内容统计数据 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsCatalogContentStatServiceImpl implements CmsCatalogContentStatService {

    @Resource
    private CmsCatalogContentStatMapper cmsCatalogContentStatMapper;

    @Override
    public Long createCmsCatalogContentStat(CmsCatalogContentStatSaveReqVO createReqVO) {
        // 插入
        CmsCatalogContentStatDO cmsCatalogContentStat = BeanUtils.toBean(createReqVO, CmsCatalogContentStatDO.class);
        cmsCatalogContentStatMapper.insert(cmsCatalogContentStat);
        // 返回
        return cmsCatalogContentStat.getCatalogId();
    }

    @Override
    public void updateCmsCatalogContentStat(CmsCatalogContentStatSaveReqVO updateReqVO) {
        // 校验存在
        validateCmsCatalogContentStatExists(updateReqVO.getCatalogId());
        // 更新
        CmsCatalogContentStatDO updateObj = BeanUtils.toBean(updateReqVO, CmsCatalogContentStatDO.class);
        cmsCatalogContentStatMapper.updateById(updateObj);
    }

    @Override
    public void deleteCmsCatalogContentStat(Long id) {
        // 校验存在
        validateCmsCatalogContentStatExists(id);
        // 删除
        cmsCatalogContentStatMapper.deleteById(id);
    }

    private void validateCmsCatalogContentStatExists(Long id) {
        if (cmsCatalogContentStatMapper.selectById(id) == null) {
            throw exception(CMS_CATALOG_CONTENT_STAT_NOT_EXISTS);
        }
    }

    @Override
    public CmsCatalogContentStatDO getCmsCatalogContentStat(Long id) {
        return cmsCatalogContentStatMapper.selectById(id);
    }

    @Override
    public PageResult<CmsCatalogContentStatDO> getCmsCatalogContentStatPage(CmsCatalogContentStatPageReqVO pageReqVO) {
        return cmsCatalogContentStatMapper.selectPage(pageReqVO);
    }

}