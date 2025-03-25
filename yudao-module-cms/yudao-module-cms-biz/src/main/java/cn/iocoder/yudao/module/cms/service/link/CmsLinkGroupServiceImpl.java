package cn.iocoder.yudao.module.cms.service.link;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkDO;
import cn.iocoder.yudao.module.cms.dal.mysql.link.CmsLinkMapper;
import cn.iocoder.yudao.module.cms.utils.SortUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.aspectj.apache.bcel.classfile.Code;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.link.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.link.CmsLinkGroupDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.link.CmsLinkGroupMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 友链分组 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsLinkGroupServiceImpl implements CmsLinkGroupService {

    @Resource
    private CmsLinkGroupMapper linkGroupMapper;

    @Resource
    private CmsLinkMapper linkMapper;

    @Override
    public Long createLinkGroup(CmsLinkGroupSaveReqVO createReqVO) {
        validateLinkGroupCodeExists(createReqVO.getSiteId(), createReqVO.getCode(), null);
        // 插入
        CmsLinkGroupDO linkGroup = BeanUtils.toBean(createReqVO, CmsLinkGroupDO.class);
        linkGroup.setId(IdUtils.getSnowflakeId());
        linkGroup.setSortFlag(SortUtils.getDefaultSortValue());
        linkGroupMapper.insert(linkGroup);
        // 返回
        return linkGroup.getId();
    }

    @Override
    public void createLinkGroup(CmsLinkGroupDO createReqVO) {
        linkGroupMapper.insert(createReqVO);
    }

    @Override
    public void updateLinkGroup(CmsLinkGroupSaveReqVO updateReqVO) {
        validateLinkGroupCodeExists(updateReqVO.getSiteId(), updateReqVO.getCode(), updateReqVO.getId());
        // 更新
        CmsLinkGroupDO updateObj = BeanUtils.toBean(updateReqVO, CmsLinkGroupDO.class);
        linkGroupMapper.updateById(updateObj);
    }

    @Override
    public void deleteLinkGroup(List<Long> ids) {
        for (Long id : ids) {
            validateLinkGroupExists(id);
            // 删除
            linkGroupMapper.deleteById(id);
            linkMapper.delete(CmsLinkDO::getGroupId, id);
        }
    }

    private void validateLinkGroupExists(Long id) {
        if (linkGroupMapper.selectById(id) == null) {
            throw exception(LINK_GROUP_NOT_EXISTS);
        }
    }

    private void validateLinkGroupCodeExists (Long siteId, String code, Long id) {
        Long count = linkGroupMapper.selectCount(new LambdaQueryWrapperX<CmsLinkGroupDO>()
                .eq(CmsLinkGroupDO::getSiteId, siteId)
                .eq(CmsLinkGroupDO::getCode, code)
                .neIfPresent(CmsLinkGroupDO::getId, id));
        if(count > 0){
            throw exception(LINK_GROUP_CODE_EXISTS);
        }
    }

    @Override
    public CmsLinkGroupDO getLinkGroup(Long id) {
        return linkGroupMapper.selectById(id);
    }

    @Override
    public PageResult<CmsLinkGroupDO> getLinkGroupPage(CmsLinkGroupPageReqVO pageReqVO) {
        return linkGroupMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<CmsLinkGroupDO> getPageByQuery(PageParam pageParam, LambdaQueryWrapper<CmsLinkGroupDO> query) {
        return linkGroupMapper.selectPage(pageParam, query);
    }

    @Override
    public List<CmsLinkGroupDO> getListBySiteId(Long siteId) {
        return linkGroupMapper.selectList(CmsLinkGroupDO::getSiteId, siteId);
    }

}