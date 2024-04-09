package cn.iocoder.yudao.module.cms.service.modelrecord;

import java.util.*;
import jakarta.validation.*;
import cn.iocoder.yudao.module.cms.controller.admin.modelrecord.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.modelrecord.ModelRecordDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 信息内容数据表记录 Service 接口
 *
 * @author 叶福东
 */
public interface ModelRecordService {

    /**
     * 创建信息内容数据表记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Integer createModelRecord(@Valid ModelRecordSaveReqVO createReqVO);

    /**
     * 更新信息内容数据表记录
     *
     * @param updateReqVO 更新信息
     */
    void updateModelRecord(@Valid ModelRecordSaveReqVO updateReqVO);

    /**
     * 删除信息内容数据表记录
     *
     * @param id 编号
     */
    void deleteModelRecord(Integer id);

    /**
     * 获得信息内容数据表记录
     *
     * @param id 编号
     * @return 信息内容数据表记录
     */
    ModelRecordDO getModelRecord(Integer id);

    /**
     * 获得信息内容数据表记录分页
     *
     * @param pageReqVO 分页查询
     * @return 信息内容数据表记录分页
     */
    PageResult<ModelRecordDO> getModelRecordPage(ModelRecordPageReqVO pageReqVO);

}