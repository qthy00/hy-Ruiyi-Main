package cn.iocoder.yudao.module.system.service.dict;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.dict.vo.type.DictTypePageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dict.vo.type.DictTypeSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dict.DictTypeDO;
import cn.iocoder.yudao.module.system.dal.mysql.dict.DictTypeMapper;
import cn.iocoder.yudao.module.system.enums.DictModuleEnum;
import com.google.common.annotations.VisibleForTesting;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

/**
 * 字典类型 Service 实现类
 *
 * @author 芋道源码
 */
@Service
public class DictTypeServiceImpl implements DictTypeService {

    @Resource
    private DictDataService dictDataService;

    @Resource
    private DictTypeMapper dictTypeMapper;

    @Override
    public PageResult<DictTypeDO> getDictTypePage(DictTypePageReqVO pageReqVO) {
        return dictTypeMapper.selectPage(pageReqVO);
    }

    @Override
    public DictTypeDO getDictType(Long id) {
        DictTypeDO dictType = dictTypeMapper.selectById(id);
        if (dictType == null) {
            throw exception(DICT_TYPE_NOT_EXISTS);
        }
        return dictType;
    }
    @Override
    public DictTypeDO getDictType(String dictType, DictModuleEnum moduleEnum, Long siteId) {
        Integer module = moduleEnum != null ? moduleEnum.getStatus() : 0;
        Long sid = siteId != null ? siteId : 0L;
        return dictTypeMapper.selectFirstOne(
                DictTypeDO::getType, dictType,
                DictTypeDO::getModule, module,
                DictTypeDO::getSiteId, sid);
    }

    @Override
    public Long createDictType(DictTypeSaveReqVO createReqVO, DictModuleEnum module, Long siteId) {
        // 插入字典类型
        DictTypeDO dictType = BeanUtils.toBean(createReqVO, DictTypeDO.class);
        dictType.setSiteId(siteId);
        dictType.setModule(module != null ? module.getStatus() : null);

        // 校验字典类型的名字和类型的唯一性
        validateDictTypeNameAndTypeUnique(null, createReqVO.getName(), createReqVO.getType(), module, siteId);
        dictTypeMapper.insert(dictType);
        return dictType.getId();
    }

    private void validateDictTypeNameAndTypeUnique(Long id, String name, String type, DictModuleEnum module, Long siteId) {
        Long count = dictTypeMapper.selectForValidateUnique(id, name, type, module, siteId);
        if(count > 0){
            throw exception(DICT_TYPE_NAME_AND_TYPE_DUPLICATE);
        }
    }

    @Override
    public void updateDictType(DictTypeSaveReqVO updateReqVO, DictModuleEnum module, Long siteId) {
        // 校验自己存在
        validateDictTypeExists(updateReqVO.getId());
        // 校验字典类型的名字和类型的唯一性
        validateDictTypeNameAndTypeUnique(updateReqVO.getId(), updateReqVO.getName(), updateReqVO.getType(), module, siteId);
        // 更新字典类型
        DictTypeDO updateObj = BeanUtils.toBean(updateReqVO, DictTypeDO.class);
        dictTypeMapper.updateById(updateObj);
    }

    @Override
    public void deleteDictType(Long id) {
        // 校验是否存在
        DictTypeDO dictType = validateDictTypeExists(id);
        // 校验是否有字典数据
        if (dictDataService.getDictDataCountByDictId(dictType.getId()) > 0) {
            throw exception(DICT_TYPE_HAS_CHILDREN);
        }
        // 删除字典类型
        dictTypeMapper.updateToDelete(id, LocalDateTime.now());
    }

    @Override
    public String deleteDictTypeList(List<Long> ids) {
        // 分离可删除和不可删除的ID
        List<Long> deletableIds = new ArrayList<>();
        List<String> nonDeletableNames = new ArrayList<>();

        List<DictTypeDO> dictTypes = dictTypeMapper.selectByIds(ids);
        dictTypes.forEach(dictType -> {
            if (dictDataService.getDictDataCountByDictId(dictType.getId()) == 0) {
                deletableIds.add(dictType.getId());
            } else {
                nonDeletableNames.add(dictType.getName());
            }
        });

        // 批量删除可删除的字典类型
        if (!deletableIds.isEmpty()) {
            LocalDateTime now = LocalDateTime.now();
            deletableIds.forEach(id -> dictTypeMapper.updateToDelete(id, now));
        }

        // 构建返回提示信息
        StringBuilder message = new StringBuilder();
        if (!deletableIds.isEmpty()) {
            message.append("成功删除 ").append(deletableIds.size()).append(" 个字典类型。");
        } else {
            message.append("没有可删除的字典类型。");
        }

        if (!nonDeletableNames.isEmpty()) {
            message.append(" 以下字典类型存在关联数据，未删除：")
                    .append(String.join("、", nonDeletableNames));
        }

        return message.toString();
    }

    @Override
    public List<DictTypeDO> getDictTypeListByModule(Integer module, Long siteId) {
        return dictTypeMapper.selectList(new LambdaQueryWrapperX<DictTypeDO>()
                .eqIfPresent(DictTypeDO::getModule, module)
                .eqIfPresent(DictTypeDO::getSiteId, siteId));
    }

    @VisibleForTesting
    DictTypeDO validateDictTypeExists(Long id) {
        if (id == null) {
            return null;
        }
        DictTypeDO dictType = dictTypeMapper.selectById(id);
        if (dictType == null) {
            throw exception(DICT_TYPE_NOT_EXISTS);
        }
        return dictType;
    }

}
