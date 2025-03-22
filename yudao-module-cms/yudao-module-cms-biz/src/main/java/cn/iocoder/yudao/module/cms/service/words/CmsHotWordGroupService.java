package cn.iocoder.yudao.module.cms.service.words;

import java.util.*;

import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordGroupDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordGroupDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 热词分组 Service 接口
 *
 * @author Lilia
 */
public interface CmsHotWordGroupService {

    /**
     * 创建热词分组
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createHotWordGroup(@Valid CmsHotWordGroupSaveReqVO createReqVO);
    void createHotWordGroup(CmsHotWordGroupDO createReqVO);

    void validateHotWordGroupUnique(String owner, Long id, String code);

    /**
     * 更新热词分组
     *
     * @param updateReqVO 更新信息
     */
    void updateHotWordGroup(@Valid CmsHotWordGroupSaveReqVO updateReqVO);
    void updateHotWordGroup(@Valid CmsHotWordGroupDO updateReqVO);

    /**
     * 删除热词分组
     *
     * @param ids 编号
     */
    void deleteHotWordGroup(List<Long> ids);

    /**
     * 获得热词分组
     *
     * @param id 编号
     * @return 热词分组
     */
    CmsHotWordGroupDO getHotWordGroup(Long id);

    /**
     * 获得热词分组分页
     *
     * @param pageReqVO 分页查询
     * @return 热词分组分页
     */
    PageResult<CmsHotWordGroupDO> getHotWordGroupPage(CmsHotWordGroupPageReqVO pageReqVO);

    List<CmsHotWordGroupDO> getHotWordGroupList(Long siteId);


    long selectCountByOwner(Long siteId);

    void deleteByQuery(LambdaQueryWrapper<CmsHotWordGroupDO> wrapper);
}