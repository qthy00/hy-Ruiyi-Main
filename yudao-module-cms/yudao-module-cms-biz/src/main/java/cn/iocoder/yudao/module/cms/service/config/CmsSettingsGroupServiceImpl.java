package cn.iocoder.yudao.module.cms.service.config;

import cn.hutool.log.Log;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsSettingsGroupDO;
import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;
import cn.iocoder.yudao.module.cms.dal.mysql.config.CmsSettingsGroupMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.apache.velocity.runtime.directive.Foreach;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.SETTINGS_GROUP_NOT_EXISTS;

/**
 * 组合数据 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsSettingsGroupServiceImpl implements CmsSettingsGroupService {

    @Resource
    private CmsSettingsGroupMapper settingsGroupMapper;

    @Override
    public Long createSettingsGroup(CmsSettingsGroupSaveReqVO createReqVO) {
        // 插入
        CmsSettingsGroupDO settingsGroup = BeanUtils.toBean(createReqVO, CmsSettingsGroupDO.class);
        String fields = JsonUtils.toJsonString(createReqVO.getTypeList());
        settingsGroup.setFields(fields);
        settingsGroupMapper.insert(settingsGroup);
        // 返回
        return settingsGroup.getId();
    }

    @Override
    public void updateSettingsGroup(CmsSettingsGroupSaveReqVO updateReqVO) {
        // 校验存在
        validateSettingsGroupExists(updateReqVO.getId());
        // 更新
        CmsSettingsGroupDO updateObj = BeanUtils.toBean(updateReqVO, CmsSettingsGroupDO.class);
        String fields = JsonUtils.toJsonString(updateReqVO.getTypeList());
        updateObj.setFields(fields);
        settingsGroupMapper.updateById(updateObj);
    }

    @Override
    public void deleteSettingsGroup(Long id) {
        // 校验存在
        validateSettingsGroupExists(id);
        // 删除
        settingsGroupMapper.deleteById(id);
    }

    private void validateSettingsGroupExists(Long id) {
        if (settingsGroupMapper.selectById(id) == null) {
            throw exception(SETTINGS_GROUP_NOT_EXISTS);
        }
    }

    @Override
    public CmsSettingsGroupRespVO getSettingsGroup(Long id) {
        CmsSettingsGroupDO settingsGroup = settingsGroupMapper.selectById(id);
        CmsSettingsGroupRespVO respVO = BeanUtils.toBean(settingsGroup, CmsSettingsGroupRespVO.class);
        if(settingsGroup.getFields()!=null){
            List<CmsSettingsGroupRespVO.TypeListItem> typeListItems = JsonUtils.parseObject(settingsGroup.getFields(), new TypeReference<>() {});
            respVO.setTypeList(typeListItems);
        }
        return respVO;
    }

    @Override
    public PageResult<CmsSettingsGroupDO> getSettingsGroupPage(CmsSettingsGroupPageReqVO pageReqVO) {
        return settingsGroupMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CmsSettingsGroupHeaderVO> getSettingsGroupHeader(Long id) {
        CmsSettingsGroupDO settingsGroup = settingsGroupMapper.selectById(id);
        List<CmsSettingsGroupHeaderVO> headerVOS = new ArrayList<>();
        if (settingsGroup.getFields() != null) {
            List<CmsSettingsGroupRespVO.TypeListItem> typeListItems = JsonUtils.parseObject(settingsGroup.getFields(), new TypeReference<>() {});
            for (CmsSettingsGroupRespVO.TypeListItem item : typeListItems) {
                CmsSettingsGroupHeaderVO headerVO = getCmsSettingsGroupHeaderVO(item);
                headerVOS.add(headerVO);
            }
            //在 headerVOS 列表的开头添加一个固定的项。
            headerVOS.addFirst(new CmsSettingsGroupHeaderVO() {{
                setKey("id");
                setTitle("编号");
                setMinWidth(60);
            }});
            //在 headerVOS 列表的末尾添加多个固定的项。
            headerVOS.add(new CmsSettingsGroupHeaderVO() {{
                setKey("status");
                setSlot("status");
                setTitle("是否可用");
                setType("switch");
                setMinWidth(80);
            }});
            headerVOS.add(new CmsSettingsGroupHeaderVO() {{
                setKey("sort");
                setTitle("排序");
                setType("inputNumber");
                setMinWidth(80);
            }});
            headerVOS.add(new CmsSettingsGroupHeaderVO() {{
                setSlot("action");
                setFixed("right");
                setTitle("操作");
                setMinWidth(120);
            }});
        }
        return headerVOS;
    }

    @NotNull
    private static CmsSettingsGroupHeaderVO getCmsSettingsGroupHeaderVO(CmsSettingsGroupRespVO.TypeListItem item) {
        CmsSettingsGroupHeaderVO headerVO = new CmsSettingsGroupHeaderVO();
        if ("upload".equals(item.getType()) || "uploads".equals(item.getType())) {
            headerVO.setKey(item.getTitle());
            headerVO.setMinWidth(60);
            headerVO.setType("img");
        } else if ("url".equals(item.getTitle()) || "wap_url".equals(item.getTitle()) || "link".equals(item.getTitle()) || "wap_link".equals(item.getTitle())) {
            headerVO.setKey(item.getTitle());
            headerVO.setMinWidth(200);
        } else {
            headerVO.setKey(item.getTitle());
            headerVO.setMinWidth(100);
        }
        headerVO.setTitle(item.getName());
        return headerVO;
    }

}