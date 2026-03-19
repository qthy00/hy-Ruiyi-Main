package cn.iocoder.yudao.module.cms.service.words;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordDO;
import cn.iocoder.yudao.module.cms.dal.mysql.words.CmsTagWordMapper;
import cn.iocoder.yudao.module.cms.utils.SortUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordGroupDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.words.CmsTagWordGroupMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 标签词组 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsTagWordGroupServiceImpl implements CmsTagWordGroupService {

    @Resource
    private CmsTagWordGroupMapper tagWordGroupMapper;

    @Resource
    private CmsTagWordMapper tagWordMapper;
    @Override
    public Long createTagWordGroup(CmsTagWordGroupSaveReqVO createReqVO) {
        // 校验存在
        validateTagWordGroupUnique(createReqVO.getOwner(), null, createReqVO.getCode());
        // 插入
        CmsTagWordGroupDO tagWordGroup = BeanUtils.toBean(createReqVO, CmsTagWordGroupDO.class);
        tagWordGroup.setWordTotal(0L);
        tagWordGroup.setSortFlag(SortUtils.getDefaultSortValue());
        tagWordGroupMapper.insert(tagWordGroup);
        // 返回
        return tagWordGroup.getId();
    }

    @Override
    public void createTagWordGroup(CmsTagWordGroupDO createReqVO) {
        tagWordGroupMapper.insert(createReqVO);
    }

    @Override
    public void updateTagWordGroup(CmsTagWordGroupSaveReqVO updateReqVO) {
        // 校验存在
        CmsTagWordGroupDO group = getTagWordGroup(updateReqVO.getId());
        validateTagWordGroupUnique(group.getOwner(), updateReqVO.getId(), updateReqVO.getCode());
        // 更新
        CmsTagWordGroupDO updateObj = BeanUtils.toBean(updateReqVO, CmsTagWordGroupDO.class);

        tagWordGroupMapper.updateById(updateObj);
    }

    @Override
    public void updateTagWordGroup(CmsTagWordGroupDO updateReqVO) {
        tagWordGroupMapper.updateById(updateReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTagWordGroup(List<Long> ids) {
        for (Long id : ids){
            // 校验存在
            validateTagWordGroupExists(id);
            // 删除
            tagWordGroupMapper.deleteById(id);
            tagWordMapper.delete(CmsTagWordDO::getGroupId, id);
        }
    }

    private CmsTagWordGroupDO validateTagWordGroupExists(Long id) {
        CmsTagWordGroupDO groupDO = tagWordGroupMapper.selectById(id);
        if (groupDO == null) {
            throw exception(TAG_WORD_GROUP_NOT_EXISTS);
        }
        return groupDO;
    }

    @Override
    public void validateTagWordGroupUnique(String owner, Long id, String code){
        Long count = tagWordGroupMapper.selectCount(new LambdaQueryWrapperX<CmsTagWordGroupDO>()
                .eqIfPresent(CmsTagWordGroupDO::getOwner, owner)
                .ne(IdUtils.validate(id), CmsTagWordGroupDO::getId, id)
                .eq(CmsTagWordGroupDO::getCode, code));
        if(count > 0){
            throw exception(TAG_WORD_GROUP_CODE_EXISTS, code);
        }
    }

    @Override
    public CmsTagWordGroupDO getTagWordGroup(Long id) {
        CmsTagWordGroupDO groupDO = tagWordGroupMapper.selectById(id);
        if(groupDO == null){
            throw exception(TAG_WORD_GROUP_NOT_EXISTS);
        }
        return groupDO;
    }

    @Override
    public PageResult<CmsTagWordGroupDO> getTagWordGroupPage(CmsTagWordGroupPageReqVO pageReqVO) {
        return tagWordGroupMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CmsTagWordGroupDO> getTagWordGroupList(Long siteId) {
        return tagWordGroupMapper.selectList(CmsTagWordGroupDO::getOwner, siteId);
    }

    @Override
    public List<CmsTagWordGroupDO> selectListBySiteId(Long siteId) {
        return tagWordGroupMapper.selectList(CmsTagWordGroupDO::getOwner, siteId);
    }

    @Override
    public long selectCountByOwner(Long siteId) {
        return tagWordGroupMapper.selectCount(CmsTagWordGroupDO::getOwner, siteId);
    }

    @Override
    public void deleteByQuery(LambdaQueryWrapper<CmsTagWordGroupDO> wrapper) {
        tagWordGroupMapper.delete(wrapper);
    }

}