package cn.iocoder.yudao.module.search.service.dict;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.search.controller.admin.dict.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.dict.SearchDictWordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 自定义词词库 Service 接口
 *
 * @author Lilia
 */
public interface SearchDictWordService {

    /**
     * 创建自定义词词库
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDictWord(@Valid SearchDictWordSaveReqVO createReqVO);

    /**
     * 更新自定义词词库
     *
     * @param updateReqVO 更新信息
     */
    void updateDictWord(@Valid SearchDictWordSaveReqVO updateReqVO);

    /**
     * 删除自定义词词库
     *
     * @param id 编号
     */
    void deleteDictWord(Long id);

    /**
     * 获得自定义词词库
     *
     * @param id 编号
     * @return 自定义词词库
     */
    SearchDictWordDO getDictWord(Long id);

    /**
     * 获得自定义词词库分页
     *
     * @param pageReqVO 分页查询
     * @return 自定义词词库分页
     */
    PageResult<SearchDictWordDO> getDictWordPage(SearchDictWordPageReqVO pageReqVO);

}