package cn.iocoder.yudao.module.cms.service.config;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import java.util.*;

import cn.iocoder.yudao.module.cms.controller.admin.config.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.config.CmsSettingsGroupDataDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.config.CmsSettingsGroupDataMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 组合数据详情 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class CmsSettingsGroupDataServiceImpl implements CmsSettingsGroupDataService {

    @Resource
    private CmsSettingsGroupDataMapper settingsGroupDataMapper;

    @Resource
    private CmsSettingsGroupService settingsGroupService;

    @Override
    public Long createSettingsGroupData(CmsSettingsGroupDataSaveReqVO createReqVO) {
        CmsSettingsGroupDataDO settingsGroupData = BeanUtils.toBean(createReqVO, CmsSettingsGroupDataDO.class);
        CmsSettingsGroupDataDO existItem = isExist(createReqVO.getGid(), createReqVO.getValue());
        Long id = 0L;
        if(existItem == null){
            settingsGroupDataMapper.insert(settingsGroupData);
            id = settingsGroupData.getId();
        }else if (existItem.getDeleted())  {
            settingsGroupDataMapper.recoverDeleted(existItem.getId());
            id = existItem.getId();
        }
        // 返回
        return id;
    }

    @Override
    public void updateSettingsGroupData(CmsSettingsGroupDataSaveReqVO updateReqVO) {
        // 校验存在
        validateSettingsGroupDataExists(updateReqVO.getId());
        // 更新
        CmsSettingsGroupDataDO updateObj = BeanUtils.toBean(updateReqVO, CmsSettingsGroupDataDO.class);
        settingsGroupDataMapper.updateById(updateObj);
    }

    @Override
    public void deleteSettingsGroupData(Long id) {
        // 校验存在
        validateSettingsGroupDataExists(id);
        // 删除
        settingsGroupDataMapper.deleteById(id);
    }

    private void validateSettingsGroupDataExists(Long id) {
        if (settingsGroupDataMapper.selectById(id) == null) {
            throw exception(SETTINGS_GROUP_DATA_NOT_EXISTS);
        }
    }

    private CmsSettingsGroupDataDO isExist(Long gid, String value) {
        return settingsGroupDataMapper.isExist(gid, value);
    }

    @Override
    public CmsSettingsGroupDataDO getSettingsGroupData(Long id) {
        return settingsGroupDataMapper.selectById(id);
    }

    //@Override
    //public PageResult<Map<String, Object>> getSettingsGroupDataPage(CmsSettingsGroupDataPageReqVO pageReqVO) {
    //    PageResult<CmsSettingsGroupDataDO> pageResult  = settingsGroupDataMapper.selectPage(pageReqVO);
    //    List<CmsSettingsGroupDataDO> list = pageResult.getList();
    //    List<Map<String, Object>> respList = new ArrayList<>();
    //
    //    for (CmsSettingsGroupDataDO settingsGroupData : list){
    //        Map<String, Object> respMap = new HashMap<>();
    //        // 解析 JSON 字符串为 Map
    //        Map<String, Map<String, Object>> fields = JsonUtils.parseObject(settingsGroupData.getValue(), new TypeReference<>() {});
    //        // 构造响应对象
    //        respMap.put("id", settingsGroupData.getId());
    //        respMap.put("status", settingsGroupData.getStatus());
    //        respMap.put("sort", settingsGroupData.getSort());
    //        respMap.put("create_time", settingsGroupData.getCreateTime());
    //        respMap.put("gid", settingsGroupData.getGid());
    //        // 遍历字段并填充数据
    //        int index =0;
    //        for (Map.Entry<String, Map<String, Object>> entry : fields.entrySet()) {
    //            String key = entry.getKey();
    //            Map<String, Object> field = entry.getValue();
    //            respMap.put(key, field.get("value"));
    //        }
    //        respList.add(respMap);
    //    }
    //
    //    // 构造响应的 PageResult 对象
    //    return new PageResult<>(respList, pageResult.getTotal());
    //}

    @Override
    public PageResult<Map<String, Object>> getSettingsGroupDataPage(CmsSettingsGroupDataPageReqVO pageReqVO) {
        PageResult<CmsSettingsGroupDataDO> pageResult  = settingsGroupDataMapper.selectPage(pageReqVO);
        List<CmsSettingsGroupDataDO> list = pageResult.getList();

        CmsSettingsGroupRespVO group = settingsGroupService.getSettingsGroup(pageReqVO.getGid());
        List<CmsSettingsGroupRespVO.TypeListItem> header = group.getTypeList();
        Map<String, Object> title = new LinkedHashMap<>();
        Map<String, String> param = new HashMap<>();
        String type = "";

        for (CmsSettingsGroupRespVO.TypeListItem item : header) {
            if("order_details_images".equals(group.getConfigName()) && "order_status".equals(item.getTitle())){
                String status = item.getParam().replace("\r\n", "\n");
                Arrays.stream(status.split("\n")).forEach(v -> {
                    String[] vl = v.split("=>");
                    if (vl.length == 2) {
                        param.put(vl[0], vl[1]);
                    }
                });
            }
            if("upload".equals(item.getType()) || "uploads".equals(item.getType())){
                title.put(item.getTitle(), new ArrayList<>());
                type = item.getTitle();
            }else {
                title.put(item.getTitle(),"");
            }
        }


        List<Map<String, Object>> respList = new ArrayList<>();

        for (CmsSettingsGroupDataDO settingsGroupData : list){
            // 解析 JSON 字符串为 Map
            Map<String, Map<String, Object>> fields = JsonUtils.parseObject(settingsGroupData.getValue(), new TypeReference<>() {});
            // 构造响应对象
            Map<String, Object> respMap = new HashMap<>(title);
            respMap.put("id", settingsGroupData.getId());
            respMap.put("status", settingsGroupData.getStatus());
            respMap.put("sort", settingsGroupData.getSort());
            respMap.put("create_time", settingsGroupData.getCreateTime());
            respMap.put("gid", settingsGroupData.getGid());
            // 遍历字段并填充数据
            int index =0;
            for (Map.Entry<String, Map<String, Object>> entry : fields.entrySet()) {
                String key = entry.getKey();
                Map<String, Object> value = entry.getValue();
                if (value != null) {
                    String fieldType = (String) value.get("type");
                    Object fieldValue = value.get("value");

                    if ("order_details_images".equals(group.getConfigName()) && "order_status".equals(key)) {
                        respMap.put(key, param.getOrDefault(fieldValue.toString(), "") + "/" + fieldValue);
                    } else {
                        if ("checkbox".equals(fieldType)) {
                            respMap.put(key, String.join(",", (List<String>) fieldValue));
                        } else {
                            respMap.put(key, fieldValue);
                        }
                    }
                }
            }
            respList.add(respMap);
        }

        // 构造响应的 PageResult 对象
        return new PageResult<>(respList, pageResult.getTotal());
    }
}