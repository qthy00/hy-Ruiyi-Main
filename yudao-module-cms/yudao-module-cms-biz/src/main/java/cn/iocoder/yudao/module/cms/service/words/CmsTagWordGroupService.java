package cn.iocoder.yudao.module.cms.service.words;

import java.util.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordGroupDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 标签词组 Service 接口
 *
 * @author Lilia
 */
public interface CmsTagWordGroupService {

    /**
     * 创建标签词组
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTagWordGroup(@Valid CmsTagWordGroupSaveReqVO createReqVO);
    void createTagWordGroup(CmsTagWordGroupDO createReqVO);
    /**
     * 更新标签词组
     *
     * @param updateReqVO 更新信息
     */
    void updateTagWordGroup(@Valid CmsTagWordGroupSaveReqVO updateReqVO);
    void updateTagWordGroup(@Valid CmsTagWordGroupDO updateReqVO);

    /**
     * 删除标签词组
     *
     * @param ids 编号
     */
    void deleteTagWordGroup(List<Long> ids);

    void validateTagWordGroupUnique(String owner, Long id, String code);

    /**
     * 获得标签词组
     *
     * @param id 编号
     * @return 标签词组
     */
    CmsTagWordGroupDO getTagWordGroup(Long id);

    /**
     * 获得标签词组分页
     *
     * @param pageReqVO 分页查询
     * @return 标签词组分页
     */
    PageResult<CmsTagWordGroupDO> getTagWordGroupPage(CmsTagWordGroupPageReqVO pageReqVO);

    List<CmsTagWordGroupDO> getTagWordGroupList(Long siteId);

    List<CmsTagWordGroupDO> selectListBySiteId(Long siteId);

    long selectCountByOwner(Long siteId);

    void deleteByQuery(LambdaQueryWrapper<CmsTagWordGroupDO> wrapper);
}