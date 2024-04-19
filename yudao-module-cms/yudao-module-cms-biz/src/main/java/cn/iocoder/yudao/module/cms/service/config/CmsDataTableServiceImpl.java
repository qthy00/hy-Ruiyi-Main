package cn.iocoder.yudao.module.cms.service.config;

import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataTablePageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataTableSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataUpdateReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataColumnDO;
import cn.iocoder.yudao.module.cms.dal.mysql.config.CmsDataColumnMapper;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataTableDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.config.CmsDataTableMapper;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 数据表管理 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsDataTableServiceImpl implements CmsDataTableService {

    @Resource
    private CmsDataTableMapper dataTableMapper;
    @Resource
    private CmsDataColumnMapper dataColumnMapper;



    @Override
    public Long createDataTable(CmsDataUpdateReqVO createReqVO) {
        // 插入
        CmsDataTableDO dataTable = BeanUtils.toBean(createReqVO.getTable(), CmsDataTableDO.class);
        dataTableMapper.insert(dataTable);
        // 返回
        return dataTable.getId();
    }

    @Override
    public void updateDataTable(CmsDataUpdateReqVO updateReqVO) {
        // 校验存在
        validateDataTableExists(updateReqVO.getTable().getId());
        // 更新
        CmsDataTableDO updateObj = BeanUtils.toBean(updateReqVO, CmsDataTableDO.class);
        dataTableMapper.updateById(updateObj);
    }

    @Override
    public void deleteDataTable(Long id) {
        // 校验存在
        validateDataTableExists(id);
        // 删除
        dataTableMapper.deleteById(id);
    }

    private void validateDataTableExists(Long id) {
        if (dataTableMapper.selectById(id) == null) {
            throw exception(DATA_TABLE_NOT_EXISTS);
        }
    }

    @Override
    public CmsDataTableDO getDataTable(Long id) {
        return dataTableMapper.selectById(id);
    }

    @Override
    public PageResult<CmsDataTableDO> getDataTablePage(CmsDataTablePageReqVO pageReqVO) {
        return dataTableMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CmsDataColumnDO> getCodegenColumnListByTableId(Long id) {
        return dataColumnMapper.selectListByTableId(id);
    }

}