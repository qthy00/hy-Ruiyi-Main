package cn.iocoder.yudao.module.cms.service.columnSetup;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.cms.controller.admin.columnSetup.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnSetup.ColumnSetupDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.columnSetup.ColumnSetupMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 栏目设置  Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class ColumnSetupServiceImpl implements ColumnSetupService {

    @Resource
    private ColumnSetupMapper columnSetupMapper;

    @Override
    public Integer createColumnSetup(ColumnSetupSaveReqVO createReqVO) {
        // 插入
        ColumnSetupDO columnSetup = BeanUtils.toBean(createReqVO, ColumnSetupDO.class);
        columnSetupMapper.insert(columnSetup);
        // 返回
        return columnSetup.getId();
    }

    @Override
    public void updateColumnSetup(ColumnSetupSaveReqVO updateReqVO) {
        // 校验存在
        validateColumnSetupExists(updateReqVO.getId());
        // 更新
        ColumnSetupDO updateObj = BeanUtils.toBean(updateReqVO, ColumnSetupDO.class);
        columnSetupMapper.updateById(updateObj);
    }

    @Override
    public void deleteColumnSetup(Integer id) {
        // 校验存在
        validateColumnSetupExists(id);
        // 删除
        columnSetupMapper.deleteById(id);
    }

    private void validateColumnSetupExists(Integer id) {
        if (columnSetupMapper.selectById(id) == null) {
            throw exception(COLUMN_SETUP_NOT_EXISTS);
        }
    }

    @Override
    public ColumnSetupDO getColumnSetup(Integer id) {
        return columnSetupMapper.selectById(id);
    }

    @Override
    public PageResult<ColumnSetupDO> getColumnSetupPage(ColumnSetupPageReqVO pageReqVO) {
        return columnSetupMapper.selectPage(pageReqVO);
    }

}