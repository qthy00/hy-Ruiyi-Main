package cn.iocoder.yudao.module.cms.service.columnManager;

import cn.hutool.log.Log;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.record.PageBreakRecord;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.ColumnManagerDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.columnManager.ColumnManagerMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 栏目管理 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
@Slf4j
public class ColumnManagerServiceImpl implements ColumnManagerService {

    @Resource
    private ColumnManagerMapper columnManagerMapper;

    @Override
    public Long createColumnManager(ColumnManagerSaveReqVO createReqVO) {
        // 校验父栏目id的有效性
        validateParentColumnManager(null, createReqVO.getParentId());
        // 校验栏目名称的唯一性
        //validateColumnManagerClassNameUnique(null, createReqVO.getParentId(), createReqVO.getName());
        ColumnManagerDO columnManager = BeanUtils.toBean(createReqVO, ColumnManagerDO.class);
        // 设置父级ID合集
        if (ColumnManagerDO.PARENT_ID_ROOT.equals(createReqVO.getParentId())) {
            columnManager.setParentList(null);
            columnManager.setSonList(null);
            columnManagerMapper.insert(columnManager);
        } else {
            List<Long> parentList = new ArrayList<>();
            parentList.add(createReqVO.getParentId());
            // 递归获取父级栏目ID合集
            recursiveGetParentList(createReqVO.getParentId(), parentList);
            columnManager.setParentList(parentList.toString());
            columnManagerMapper.insert(columnManager);

            // 设置子级栏目ID合集,遍历查询parentList中的id,更新父级栏目所在数据的子栏目ID合集
            updateColumnManagerSonList(parentList);

        }
        // 返回
        return columnManager.getId();
    }

    /*递归获取父级栏目ID合集*/
    private void recursiveGetParentList(Long parentId, List<Long> parentList) {
        // 获取当前父级ID对应的栏目DO
        ColumnManagerDO columnManagerDO = columnManagerMapper.selectById(parentId);
        // 判断是否有父级栏目
        if (columnManagerDO != null && columnManagerDO.getParentId() != null) {
            // 添加父级栏目ID到集合
            parentList.add(columnManagerDO.getParentId());
            if (!ColumnManagerDO.PARENT_ID_ROOT.equals(columnManagerDO.getParentId())) {
                recursiveGetParentList(columnManagerDO.getParentId(), parentList);
            }
        }

    }

    private void updateColumnSonList(Long id, List<Long> sonList) {
        // 校验存在
        validateColumnManagerExists(id);
        // 更新
        ColumnManagerDO updateObj = new ColumnManagerDO();
        updateObj.setId(id);
        updateObj.setSonList(sonList.toString());
        columnManagerMapper.updateById(updateObj);
    }

    private void updateColumnManagerSonList(List<Long> parentList) {
        List<Long> sonList = new ArrayList<>();
        for (Long parentId : parentList) {
            if (!ColumnManagerDO.PARENT_ID_ROOT.equals(parentId)) {
                sonList.addAll(columnManagerMapper.selectSonList(parentId));
                updateColumnSonList(parentId, sonList);
            }
        }
    }

    @Override
    public void updateColumnManager(ColumnManagerSaveReqVO updateReqVO) {
        // 校验存在
        validateColumnManagerExists(updateReqVO.getId());
        // 校验父栏目id的有效性
        validateParentColumnManager(updateReqVO.getId(), updateReqVO.getParentId());
        // 校验栏目名称的唯一性
        //validateColumnManagerClassNameUnique(updateReqVO.getId(), updateReqVO.getParentId(), updateReqVO.getName());
        // 更新
        ColumnManagerDO updateObj = BeanUtils.toBean(updateReqVO, ColumnManagerDO.class);
        columnManagerMapper.updateById(updateObj);
        // 设置父级ID合集
        if (ColumnManagerDO.PARENT_ID_ROOT.equals(updateReqVO.getParentId())) {
            updateObj.setParentList(null);
            updateObj.setSonList(null);
            columnManagerMapper.updateById(updateObj);
        } else {
            List<Long> parentList = new ArrayList<>();
            parentList.add(updateReqVO.getParentId());
            // 递归获取父级栏目ID合集
            recursiveGetParentList(updateReqVO.getParentId(), parentList);
            updateObj.setParentList(parentList.toString());
            columnManagerMapper.updateById(updateObj);
            // 设置子级栏目ID合集,遍历查询parentList中的id,更新父级栏目所在数据的子栏目ID合集
            updateColumnManagerSonList(parentList);
        }





    }

    @Override
    public void deleteColumnManager(Long id) {
        // 校验存在
        validateColumnManagerExists(id);
        // 校验是否有子栏目管理
        if (columnManagerMapper.selectCountByParentId(id) > 0) {
            throw exception(COLUMN_MANAGER_EXITS_CHILDREN);
        }
        ColumnManagerDO deleteObj = columnManagerMapper.selectById(id);
        // 删除
        columnManagerMapper.deleteById(id);
        // 更新父级栏目的子栏目ID合集
        String parentList = deleteObj.getParentList();
        updateColumnManagerSonList(extractIdsFromString(parentList));
    }

    private void validateColumnManagerExists(Long id) {
        if (columnManagerMapper.selectById(id) == null) {
            throw exception(COLUMN_MANAGER_NOT_EXISTS);
        }
    }

    private void validateParentColumnManager(Long id, Long parentId) {
        if (parentId == null || ColumnManagerDO.PARENT_ID_ROOT.equals(parentId)) {
            return;
        }
        // 1. 不能设置自己为父栏目
        if (Objects.equals(id, parentId)) {
            throw exception(COLUMN_MANAGER_PARENT_ERROR);
        }
        // 2. 父栏目不存在时
        ColumnManagerDO parentColumnManager = columnManagerMapper.selectById(parentId);
        if (parentColumnManager == null) {
            throw exception(COLUMN_MANAGER_PARENT_NOT_EXITS);
        }
        // 3. 递归校验父栏目管理，如果父栏目管理是自己的子栏目管理，则报错，避免形成环路
        // id 为空，说明新增，不需要考虑环路
        if (id == null) {
            return;
        }
        for (int i = 0; i < Short.MAX_VALUE; i++) {
            // 3.1 校验环路
            parentId = parentColumnManager.getParentId();
            if (Objects.equals(id, parentId)) {
                throw exception(COLUMN_MANAGER_PARENT_IS_CHILD);
            }
            // 3.2 继续递归下一级父栏目管理
            if (parentId == null || ColumnManagerDO.PARENT_ID_ROOT.equals(parentId)) {
                break;
            }
            parentColumnManager = columnManagerMapper.selectById(parentId);
            if (parentColumnManager == null) {
                break;
            }
        }
    }

    private void validateColumnManagerClassNameUnique(Long id, Long parentId, String className) {
        ColumnManagerDO columnManager = columnManagerMapper.selectByParentIdAndClassName(parentId, className);
        if (columnManager == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的栏目管理
        if (id == null) {
            throw exception(COLUMN_MANAGER_CLASS_NAME_DUPLICATE);
        }
        if (!Objects.equals(columnManager.getId(), id)) {
            throw exception(COLUMN_MANAGER_CLASS_NAME_DUPLICATE);
        }
    }

    @Override
    public ColumnManagerDO getColumnManager(Long id) {
        return columnManagerMapper.selectById(id);
    }

    @Override
    public List<ColumnManagerDO> getColumnManagerList(ColumnManagerListReqVO listReqVO) {
        return columnManagerMapper.selectList(listReqVO);
    }

    @Override
    public void updateColumnStatus(Long id, Integer status) {
        // 校验存在
        validateColumnManagerExists(id);
        // 更新
        ColumnManagerDO updateObj = new ColumnManagerDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        columnManagerMapper.updateById(updateObj);
    }

    @Override
    public List<Long> extractIdsFromString(String input) {
        List<Long> idList = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\d+");
        Matcher matcher = pattern.matcher(input);
        while (matcher.find()) {
            String match = matcher.group();
            Long id = Long.parseLong(match);
            idList.add(id);
        }
        return idList;
    }


}