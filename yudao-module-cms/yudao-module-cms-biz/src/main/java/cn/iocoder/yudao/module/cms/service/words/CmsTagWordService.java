package cn.iocoder.yudao.module.cms.service.words;

import java.util.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import jakarta.validation.constraints.Min;

/**
 * 标签词 Service 接口
 *
 * @author Lilia
 */
public interface CmsTagWordService {

    /**
     * 创建标签词
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTagWord(@Valid CmsTagWordSaveReqVO createReqVO);
    void createTagWord(CmsTagWordDO createReqVO);
    List<String> batchAddTagWord(CmsTagWordBatchSaveReqVO reqVO);

    /**
     * 更新标签词
     *
     * @param updateReqVO 更新信息
     */
    void updateTagWord(@Valid CmsTagWordSaveReqVO updateReqVO);

    /**
     * 删除标签词
     *
     * @param ids 编号
     */
    void deleteTagWord(List<Long> ids);

    /**
     * 获得标签词
     *
     * @param id 编号
     * @return 标签词
     */
    CmsTagWordDO getTagWord(Long id);
    List<CmsTagWordDO> getTagWords(List<Long> tagIds);
    /**
     * 获得标签词分页
     *
     * @param pageReqVO 分页查询
     * @return 标签词分页
     */
    PageResult<CmsTagWordDO> getTagWordPage(CmsTagWordPageReqVO pageReqVO);

    List<CmsTagWordDO> selectListBySiteId(Long siteId);

    long selectCountByOwner(Long siteId);

    void deleteByQuery(LambdaQueryWrapper<CmsTagWordDO> wrapper);

    List<CmsTagWordDO> getTagWordList(Long groupId, String query);

    Map<String, List<CmsTagWordRespVO>> getContentTypeTagMap(Long siteId);

    Set<Long> getTagIds(List<String> tagCodes);
}