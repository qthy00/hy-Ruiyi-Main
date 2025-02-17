package cn.iocoder.yudao.module.spider.service.publish;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.spider.controller.admin.publish.vo.SpiderPublishPageReqVO;
import cn.iocoder.yudao.module.spider.controller.admin.publish.vo.SpiderPublishSaveReqVO;
import cn.iocoder.yudao.module.spider.dal.dataobject.publish.SpiderPublishDO;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Set;

/**
 * 发布规则 Service 接口
 *
 * @author 叶福东
 */
public interface SpiderPublishService {

    /**
     * 创建发布规则
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Integer createPublish(@Valid SpiderPublishSaveReqVO createReqVO);

    /**
     * 更新发布规则
     *
     * @param updateReqVO 更新信息
     */
    void updatePublish(@Valid SpiderPublishSaveReqVO updateReqVO);

    /**
     * 删除发布规则
     *
     * @param id 编号
     */
    void deletePublish(Integer id);

    /**
     * 获得发布规则
     *
     * @param id 编号
     * @return 发布规则
     */
    SpiderPublishDO getPublish(Integer id);

    /**
     * 获得发布规则分页
     *
     * @param pageReqVO 分页查询
     * @return 发布规则分页
     */
    PageResult<SpiderPublishDO> getPublishPage(SpiderPublishPageReqVO pageReqVO);

    void updateStatus(Integer id, Integer status);


    List<SpiderPublishDO> getPublishListByStatus(Integer status);
}