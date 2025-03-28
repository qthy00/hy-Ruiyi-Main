package cn.iocoder.yudao.module.cms.service.words;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.utils.SortUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordGroupDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.words.CmsHotWordGroupMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 热词分组 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsHotWordGroupServiceImpl implements CmsHotWordGroupService {

    @Resource
    private CmsHotWordGroupMapper hotWordGroupMapper;

    @Override
    public Long createHotWordGroup(CmsHotWordGroupSaveReqVO createReqVO) {
        // 校验存在
        validateHotWordGroupUnique(createReqVO.getOwner(), null, createReqVO.getCode());
        // 插入
        CmsHotWordGroupDO hotWordGroup = BeanUtils.toBean(createReqVO, CmsHotWordGroupDO.class);
        hotWordGroup.setWordTotal(0L);
        hotWordGroup.setSortFlag(SortUtils.getDefaultSortValue());
        hotWordGroupMapper.insert(hotWordGroup);
        // 返回
        return hotWordGroup.getId();
    }

    @Override
    public void createHotWordGroup(CmsHotWordGroupDO createReqVO) {
        hotWordGroupMapper.insert(createReqVO);
    }

    @Override
    public void validateHotWordGroupUnique(String owner, Long id, String code){
        Long count = hotWordGroupMapper.selectCount(new LambdaQueryWrapperX<CmsHotWordGroupDO>()
                .eqIfPresent(CmsHotWordGroupDO::getOwner, owner)
                .ne(IdUtils.validate(id), CmsHotWordGroupDO::getId, id)
                .eq(CmsHotWordGroupDO::getCode, code));
        if(count > 0){
            throw exception(TAG_WORD_GROUP_CODE_EXISTS, code);
        }
    }

    @Override
    public void updateHotWordGroup(CmsHotWordGroupSaveReqVO updateReqVO) {
        // 校验存在
        CmsHotWordGroupDO group = getHotWordGroup(updateReqVO.getId());
        validateHotWordGroupUnique(group.getOwner(), updateReqVO.getId(), updateReqVO.getCode());
        // 更新
        CmsHotWordGroupDO updateObj = BeanUtils.toBean(updateReqVO, CmsHotWordGroupDO.class);
        hotWordGroupMapper.updateById(updateObj);
    }

    @Override
    public void updateHotWordGroup(CmsHotWordGroupDO updateReqVO) {
        hotWordGroupMapper.updateById(updateReqVO);
    }

    @Override
    public void deleteHotWordGroup(List<Long> ids) {
        for (Long id : ids) {
            // 校验存在
            validateHotWordGroupExists(id);
            // 删除
            hotWordGroupMapper.deleteById(id);
        }
    }

    private void validateHotWordGroupExists(Long id) {
        if (hotWordGroupMapper.selectById(id) == null) {
            throw exception(HOT_WORD_GROUP_NOT_EXISTS);
        }
    }

    @Override
    public CmsHotWordGroupDO getHotWordGroup(Long id) {
        CmsHotWordGroupDO groupDO = hotWordGroupMapper.selectById(id);
        if(groupDO == null){
            throw exception(HOT_WORD_GROUP_NOT_EXISTS);
        }
        return groupDO;
    }

    @Override
    public PageResult<CmsHotWordGroupDO> getHotWordGroupPage(CmsHotWordGroupPageReqVO pageReqVO) {
        return hotWordGroupMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CmsHotWordGroupDO> getHotWordGroupList(Long siteId) {
        return hotWordGroupMapper.selectList(CmsHotWordGroupDO::getOwner, siteId);
    }

    @Override
    public long selectCountByOwner(Long siteId) {
        return hotWordGroupMapper.selectCount(CmsHotWordGroupDO::getOwner, siteId);
    }

    @Override
    public void deleteByQuery(LambdaQueryWrapper<CmsHotWordGroupDO> wrapper) {
        hotWordGroupMapper.delete(wrapper);
    }


}