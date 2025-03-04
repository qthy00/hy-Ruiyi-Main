package cn.iocoder.yudao.module.statistic.service.userContentStat;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.statistic.controller.admin.userContentStat.vo.*;
import cn.iocoder.yudao.module.statistic.dal.dataobject.userContentStat.CmsUserContentStatDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.statistic.dal.mysql.userContentStat.CmsUserContentStatMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.statistic.enums.ErrorCodeConstants.*;

/**
 * 后台用户内容统计数据 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsUserContentStatServiceImpl implements CmsUserContentStatService {

    @Resource
    private CmsUserContentStatMapper cmsUserContentStatMapper;

    @Override
    public Long createCmsUserContentStat(CmsUserContentStatSaveReqVO createReqVO) {
        // 插入
        CmsUserContentStatDO cmsUserContentStat = BeanUtils.toBean(createReqVO, CmsUserContentStatDO.class);
        cmsUserContentStatMapper.insert(cmsUserContentStat);
        // 返回
        return cmsUserContentStat.getId();
    }

    @Override
    public void updateCmsUserContentStat(CmsUserContentStatSaveReqVO updateReqVO) {
        // 校验存在
        validateCmsUserContentStatExists(updateReqVO.getId());
        // 更新
        CmsUserContentStatDO updateObj = BeanUtils.toBean(updateReqVO, CmsUserContentStatDO.class);
        cmsUserContentStatMapper.updateById(updateObj);
    }

    @Override
    public void deleteCmsUserContentStat(Long id) {
        // 校验存在
        validateCmsUserContentStatExists(id);
        // 删除
        cmsUserContentStatMapper.deleteById(id);
    }

    private void validateCmsUserContentStatExists(Long id) {
        if (cmsUserContentStatMapper.selectById(id) == null) {
            throw exception(CMS_USER_CONTENT_STAT_NOT_EXISTS);
        }
    }

    @Override
    public CmsUserContentStatDO getCmsUserContentStat(Long id) {
        return cmsUserContentStatMapper.selectById(id);
    }

    @Override
    public PageResult<CmsUserContentStatDO> getCmsUserContentStatPage(CmsUserContentStatPageReqVO pageReqVO) {
        return cmsUserContentStatMapper.selectPage(pageReqVO);
    }

}