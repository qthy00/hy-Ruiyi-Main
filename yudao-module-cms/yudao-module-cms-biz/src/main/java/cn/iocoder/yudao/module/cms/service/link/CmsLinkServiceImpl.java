package cn.iocoder.yudao.module.cms.service.link;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.utils.SortUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.link.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.link.CmsLinkMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 网站友链配置 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsLinkServiceImpl implements CmsLinkService {

    @Resource
    private CmsLinkMapper linkMapper;

    @Override
    public Long createLink(CmsLinkSaveReqVO createReqVO) {
        // 插入
        CmsLinkDO link = BeanUtils.toBean(createReqVO, CmsLinkDO.class);
        link.setId(IdUtils.getSnowflakeId());
        link.setSortFlag(SortUtils.getDefaultSortValue());
        linkMapper.insert(link);
        // 返回
        return link.getId();
    }

    @Override
    public void createLink(CmsLinkDO createReqVO) {
        linkMapper.insert(createReqVO);
    }

    @Override
    public void updateLink(CmsLinkSaveReqVO updateReqVO) {
        // 校验存在
        validateLinkExists(updateReqVO.getId());
        // 更新
        CmsLinkDO updateObj = BeanUtils.toBean(updateReqVO, CmsLinkDO.class);
        linkMapper.updateById(updateObj);
    }

    @Override
    public void deleteLink(List<Long> ids) {
        // 删除
        linkMapper.deleteByIds(ids);
    }

    private void validateLinkExists(Long id) {
        if (linkMapper.selectById(id) == null) {
            throw exception(LINK_NOT_EXISTS);
        }
    }

    @Override
    public CmsLinkDO getLink(Long id) {
        return linkMapper.selectById(id);
    }

    @Override
    public PageResult<CmsLinkDO> getLinkPage(CmsLinkPageReqVO pageReqVO) {
        return linkMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CmsLinkDO> getListBySiteId(Long siteId) {
        return linkMapper.selectList(CmsLinkDO::getSiteId, siteId);
    }

}