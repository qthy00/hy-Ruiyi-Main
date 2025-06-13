package cn.iocoder.yudao.module.cms.service.words;

import java.util.*;

import cn.iocoder.yudao.module.cms.dal.redis.HotWordMonitoredDAO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 热词 Service 接口
 *
 * @author Lilia
 */
public interface CmsHotWordService {

    /**
     * 创建热词
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createHotWord(@Valid CmsHotWordSaveReqVO createReqVO);
    void createHotWord(CmsHotWordDO createReqVO);
    /**
     * 更新热词
     *
     * @param updateReqVO 更新信息
     */
    void updateHotWord(@Valid CmsHotWordSaveReqVO updateReqVO);

    /**
     * 删除热词
     *
     * @param ids 编号
     */
    void deleteHotWord(List<Long> ids);

    /**
     * 获得热词
     *
     * @param id 编号
     * @return 热词
     */
    CmsHotWordDO getHotWord(Long id);

    /**
     * 获得热词分页
     *
     * @param pageReqVO 分页查询
     * @return 热词分页
     */
    PageResult<CmsHotWordDO> getHotWordPage(CmsHotWordPageReqVO pageReqVO);

    /**
     * 获取指定分组热词集合
     *
     * @param groupCode 热词分组编码
     */
    Map<String, HotWordMonitoredDAO.HotWordCache> getHotWords(String owner, String groupCode);

    /**
     * 按指定热词分组处理内容中的热词
     *
     * @param text 待处理文本
     * @param owner 热词分组所有者
     * @param groupCodes 热词分组编码列表
     * @param target 热词链接跳转方式
     * @param replacementTemplate 自定义替换模板
     */
    String replaceHotWords(String text, String owner, Set<String> groupCodes, String target, String replacementTemplate);

    List<CmsHotWordDO> selectListBySiteId(Long siteId);

    long selectCountByOwner(Long siteId);

    void deleteByQuery(LambdaQueryWrapper<CmsHotWordDO> wrapper);
}