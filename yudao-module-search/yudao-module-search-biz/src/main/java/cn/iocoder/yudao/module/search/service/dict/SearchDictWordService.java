package cn.iocoder.yudao.module.search.service.dict;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.search.controller.admin.dict.vo.*;
import cn.iocoder.yudao.module.search.dal.dataobject.dict.SearchDictWordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import jakarta.validation.constraints.NotEmpty;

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
    void batchAddDictWords(@Valid SearchDictWordSaveReqVO createReqVO);

    /**
     * 删除自定义词词库
     *
     * @param ids 编号
     */
    void deleteDictWord(List<Long> ids);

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
    /**
     * 词库变更标识
     */
    String getLastModified(String wordType);

    List<SearchDictWordDO> selectListByType(@NotEmpty String type);
}