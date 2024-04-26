package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentNewsSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.*;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import java.util.List;

/**
 * 软件类资讯表 - 正常信息 Service 接口
 *
 * @author 叶福东
 */
public interface CmsContentService {

    /**
     * 创建软件类资讯表 - 正常信息
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createInfoNewsSoftPublish(@Valid CmsContentNewsSaveReqVO createReqVO);

    /**
     * 更新软件类资讯表 - 正常信息
     *
     * @param updateReqVO 更新信息
     */
    void updateInfoNewsSoftPublish(@Valid CmsContentNewsSaveReqVO updateReqVO);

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
     * @param tableName 所属数据表名
     * @return 软件类资讯表 - 正常信息
     */
    CmsContentDO getContentDetail(Long id, String tableName);

    /**
     * 获得软件类资讯表 - 正常信息分页
     *
     * @param pageReqVO 分页查询
     * @return 软件类资讯表 - 正常信息分页
     */
    PageResult<CmsContentDO> getContentPage(CmsContentPageReqVO pageReqVO);
}