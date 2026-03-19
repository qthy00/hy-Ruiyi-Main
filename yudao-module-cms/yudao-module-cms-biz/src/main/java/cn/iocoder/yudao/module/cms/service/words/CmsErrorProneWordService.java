package cn.iocoder.yudao.module.cms.service.words;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsErrorProneWordPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsErrorProneWordSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsErrorProneWordDO;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

/**
 * 易错词 Service 接口
 *
 * @author Lilia
 */
public interface CmsErrorProneWordService {

    /**
     * 创建易错词
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createErrorProneWord(@Valid CmsErrorProneWordSaveReqVO createReqVO);

    /**
     * 更新易错词
     *
     * @param updateReqVO 更新信息
     */
    void updateErrorProneWord(@Valid CmsErrorProneWordSaveReqVO updateReqVO);

    /**
     * 删除易错词
     *
     * @param ids 编号
     */
    void deleteErrorProneWord(List<Long> ids);

    /**
     * 获得易错词
     *
     * @param id 编号
     * @return 易错词
     */
    CmsErrorProneWordDO getErrorProneWord(Long id);

    /**
     * 获得易错词分页
     *
     * @param pageReqVO 分页查询
     * @return 易错词分页
     */
    PageResult<CmsErrorProneWordDO> getErrorProneWordPage(CmsErrorProneWordPageReqVO pageReqVO);
    /**
     * 查找指定文本内容中的易错词
     */
    Map<String, String> check(String text);

    /**
     * 易错词替换
     *
     * @param text 处理文本
     */
    String replaceErrorProneWords(String text);

    List<CmsErrorProneWordDO> getAllErrorProneWords();
}