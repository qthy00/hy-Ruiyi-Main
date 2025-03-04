package cn.iocoder.yudao.module.cms.service.content;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentOpLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentOpLogMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 内容操作记录 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsContentOpLogServiceImpl implements CmsContentOpLogService {

    @Resource
    private CmsContentOpLogMapper contentOpLogMapper;

    @Override
    public Long createContentOpLog(CmsContentOpLogSaveReqVO createReqVO) {
        // 插入
        CmsContentOpLogDO contentOpLog = BeanUtils.toBean(createReqVO, CmsContentOpLogDO.class);
        contentOpLogMapper.insert(contentOpLog);
        // 返回
        return contentOpLog.getId();
    }

    @Override
    public void updateContentOpLog(CmsContentOpLogSaveReqVO updateReqVO) {
        // 校验存在
        validateContentOpLogExists(updateReqVO.getId());
        // 更新
        CmsContentOpLogDO updateObj = BeanUtils.toBean(updateReqVO, CmsContentOpLogDO.class);
        contentOpLogMapper.updateById(updateObj);
    }

    @Override
    public void deleteContentOpLog(Long id) {
        // 校验存在
        validateContentOpLogExists(id);
        // 删除
        contentOpLogMapper.deleteById(id);
    }

    private void validateContentOpLogExists(Long id) {
        if (contentOpLogMapper.selectById(id) == null) {
            throw exception(CONTENT_OP_LOG_NOT_EXISTS);
        }
    }

    @Override
    public CmsContentOpLogDO getContentOpLog(Long id) {
        return contentOpLogMapper.selectById(id);
    }

    @Override
    public PageResult<CmsContentOpLogDO> getContentOpLogPage(CmsContentOpLogPageReqVO pageReqVO) {
        return contentOpLogMapper.selectPage(pageReqVO);
    }

}