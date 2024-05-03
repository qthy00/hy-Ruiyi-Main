package cn.iocoder.yudao.module.cms.service.config;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataCreateListReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataTablePageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataTableSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.CmsDataUpdateReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataColumnDO;
import cn.iocoder.yudao.module.cms.dal.mysql.config.CmsDataColumnMapper;
import cn.iocoder.yudao.module.infra.dal.dataobject.codegen.CodegenColumnDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.codegen.CodegenTableDO;
import cn.iocoder.yudao.module.infra.enums.codegen.CodegenSceneEnum;
import cn.iocoder.yudao.module.infra.enums.codegen.CodegenTemplateTypeEnum;
import cn.iocoder.yudao.module.infra.service.db.DatabaseTableService;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import com.google.common.annotations.VisibleForTesting;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsDataTableDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.config.CmsDataTableMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.*;

/**
 * 数据表管理 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsDataTableServiceImpl implements CmsDataTableService {

    @Resource
    private DatabaseTableService databaseTableService;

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
    @Transactional(rollbackFor = Exception.class)
    public void updateDataTable(CmsDataUpdateReqVO updateReqVO) {
        // 校验表是否存在
        validateDataTableExists(updateReqVO.getTable().getId());
        // 更新 table 表定义
        CmsDataTableDO updateObj = BeanUtils.toBean(updateReqVO.getTable(), CmsDataTableDO.class);
        dataTableMapper.updateById(updateObj);
        // 更新 column 字段定义
        //List<CmsDataColumnDO> columns = BeanUtils.toBean(updateReqVO.getColumns(), CmsDataColumnDO.class);
        //columns.forEach(column -> dataColumnMapper.updateById(column));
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> createDataTableList(CmsDataCreateListReqVO reqVO) {
        List<Long> ids = new ArrayList<>(reqVO.getTableNames().size());
        // 遍历添加。虽然效率会低一点，但是没必要做成完全批量，因为不会这么大量
        reqVO.getTableNames().forEach(tableName -> ids.add(importDataTable(reqVO.getDataSourceConfigId(), tableName, reqVO.getSiteId())));
        return ids;
    }

    @Override
    public List<CmsDataTableDO> getDataTableList(CmsDataTablePageReqVO pageReqVO) {
        return dataTableMapper.selectList(pageReqVO);
    }

    @Override
    public List<CmsDataTableDO> getTableList() {
        return dataTableMapper.selectList2();
    }

    private Long importDataTable(Long dataSourceConfigId, String tableName, Long siteId) {
        // 从数据库中，获得数据库表结构
        TableInfo tableInfo = databaseTableService.getTable(dataSourceConfigId, tableName);
        // 导入
        return importDataTable0(dataSourceConfigId, tableInfo, siteId);
    }

    private Long importDataTable0(Long dataSourceConfigId, TableInfo tableInfo, Long siteId) {
        // 校验导入的表和字段非空
        validateTableInfo(tableInfo);
        // 校验是否已经存在
        if (dataTableMapper.selectByTableNameAndDataSourceConfigId(tableInfo.getName(),
                dataSourceConfigId) != null) {
            throw exception(DATA_TABLE_EXISTS);
        }
        // 构建 CmsDataTableDO 对象，插入到 DB 中
        CmsDataTableDO table = CmsDataBuilder.buildTable(tableInfo);
        table.setDataSourceConfigId(dataSourceConfigId);
        table.setSiteId(siteId);
        dataTableMapper.insert(table);
        // 构建 CmsDataColumnDO 数组，插入到 DB 中
        List<CmsDataColumnDO> columns = CmsDataBuilder.buildColumns(table.getId(), tableInfo.getFields());
        // 如果没有主键，则使用第一个字段作为主键
//        if (!tableInfo.isHavePrimaryKey()) {
//            columns.getFirst().setPrimaryKey(true);
//        }
        dataColumnMapper.insertBatch(columns);
        return table.getId();
    }

    @VisibleForTesting
    void validateTableInfo(TableInfo tableInfo) {
        if (tableInfo == null) {
            throw exception(DATA_TABLE_IMPORT_NULL);
        }
        if (StrUtil.isEmpty(tableInfo.getComment())) {
            throw exception(DATA_TABLE_INFO_COMMENT_IS_NULL);
        }
        if (CollUtil.isEmpty(tableInfo.getFields())) {
            throw exception(DATA_TABLE_IMPORT_COLUMNS_NULL);
        }
        tableInfo.getFields().forEach(field -> {
            if (StrUtil.isEmpty(field.getComment())) {
                throw exception(DATA_TABLE_INFO_COLUMN_COMMENT_IS_NULL, field.getName());
            }
        });
    }


}