package cn.iocoder.yudao.module.cms.service.contentRela;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.contentRela.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.contentRela.CmsContentRelaDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.contentRela.CmsContentRelaMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 相关内容 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsContentRelaServiceImpl implements CmsContentRelaService {

    @Resource
    private CmsContentRelaMapper contentRelaMapper;

    @Override
    public Long createContentRela(CmsContentRelaSaveReqVO createReqVO) {
        // 插入
        CmsContentRelaDO contentRela = BeanUtils.toBean(createReqVO, CmsContentRelaDO.class);
        contentRelaMapper.insert(contentRela);
        // 返回
        return contentRela.getId();
    }

    @Override
    public void updateContentRela(CmsContentRelaSaveReqVO updateReqVO) {
        // 校验存在
        validateContentRelaExists(updateReqVO.getId());
        // 更新
        CmsContentRelaDO updateObj = BeanUtils.toBean(updateReqVO, CmsContentRelaDO.class);
        contentRelaMapper.updateById(updateObj);
    }

    @Override
    public void deleteContentRela(Long id) {
        // 校验存在
        validateContentRelaExists(id);
        // 删除
        contentRelaMapper.deleteById(id);
    }

    private void validateContentRelaExists(Long id) {
        if (contentRelaMapper.selectById(id) == null) {
            throw exception(CONTENT_RELA_NOT_EXISTS);
        }
    }

    @Override
    public CmsContentRelaDO getContentRela(Long id) {
        return contentRelaMapper.selectById(id);
    }

    @Override
    public PageResult<CmsContentRelaDO> getContentRelaPage(CmsContentRelaPageReqVO pageReqVO) {
        return contentRelaMapper.selectPage(pageReqVO);
    }

}