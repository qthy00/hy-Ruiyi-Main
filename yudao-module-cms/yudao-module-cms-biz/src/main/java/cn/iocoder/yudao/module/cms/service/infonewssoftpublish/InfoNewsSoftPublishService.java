package cn.iocoder.yudao.module.cms.service.infonewssoftpublish;

import cn.iocoder.yudao.module.cms.controller.admin.infonewssoftpublish.vo.InfoNewsSoftPublishPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.infonewssoftpublish.vo.InfoNewsSoftPublishSaveReqVO;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.infonewssoftpublish.InfoNewsSoftPublishDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

/**
 * 软件类资讯表 - 正常信息 Service 接口
 *
 * @author 叶福东
 */
public interface InfoNewsSoftPublishService {

    /**
     * 创建软件类资讯表 - 正常信息
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createInfoNewsSoftPublish(@Valid InfoNewsSoftPublishSaveReqVO createReqVO);

    /**
     * 更新软件类资讯表 - 正常信息
     *
     * @param updateReqVO 更新信息
     */
    void updateInfoNewsSoftPublish(@Valid InfoNewsSoftPublishSaveReqVO updateReqVO);

    /**
     * 删除软件类资讯表 - 正常信息
     *
     * @param id 编号
     */
    void deleteInfoNewsSoftPublish(Long id);

    /**
     * 获得软件类资讯表 - 正常信息
     *
     * @param id 编号
     * @return 软件类资讯表 - 正常信息
     */
    InfoNewsSoftPublishDO getInfoNewsSoftPublish(Long id);

    /**
     * 获得软件类资讯表 - 正常信息分页
     *
     * @param pageReqVO 分页查询
     * @return 软件类资讯表 - 正常信息分页
     */
    PageResult<InfoNewsSoftPublishDO> getInfoNewsSoftPublishPage(InfoNewsSoftPublishPageReqVO pageReqVO);

}