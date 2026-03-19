package cn.iocoder.yudao.module.cms.api.questionpackage;

import cn.iocoder.yudao.module.cms.api.questionpackage.dto.CmsQuestionPackageDTO;
import cn.iocoder.yudao.module.cms.dal.dataobject.questionpackage.CmsQuestionPackageDO;
import cn.iocoder.yudao.module.cms.service.questionpackage.CmsQuestionPackageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 题库套餐API实现
 */
@Service
@RequiredArgsConstructor
public class CmsQuestionPackageApiImpl implements CmsQuestionPackageApi {

    private final CmsQuestionPackageService questionPackageService;

    @Override
    public CmsQuestionPackageDTO getQuestionPackage(Long id) {
        CmsQuestionPackageDO pkg = questionPackageService.getQuestionPackage(id);
        if (pkg == null) {
            return null;
        }
        CmsQuestionPackageDTO dto = new CmsQuestionPackageDTO();
        dto.setId(pkg.getId());
        dto.setName(pkg.getName());
        dto.setColumnId(pkg.getColumnId());
        dto.setPrice(pkg.getPrice());
        dto.setOriginalPrice(pkg.getOriginalPrice());
        dto.setValidDays(pkg.getValidDays());
        dto.setQuestionLimit(pkg.getQuestionLimit());
        dto.setPracticeLimit(pkg.getPracticeLimit());
        dto.setDescription(pkg.getDescription());
        dto.setIcon(pkg.getIcon());
        dto.setStatus(pkg.getStatus());
        return dto;
    }

    @Override
    public CmsQuestionPackageDTO getQuestionPackageByColumnId(Long columnId) {
        CmsQuestionPackageDO pkg = questionPackageService.getQuestionPackageByColumnId(columnId);
        if (pkg == null) {
            return null;
        }
        CmsQuestionPackageDTO dto = new CmsQuestionPackageDTO();
        dto.setId(pkg.getId());
        dto.setName(pkg.getName());
        dto.setColumnId(pkg.getColumnId());
        dto.setPrice(pkg.getPrice());
        dto.setOriginalPrice(pkg.getOriginalPrice());
        dto.setValidDays(pkg.getValidDays());
        dto.setQuestionLimit(pkg.getQuestionLimit());
        dto.setPracticeLimit(pkg.getPracticeLimit());
        dto.setDescription(pkg.getDescription());
        dto.setIcon(pkg.getIcon());
        dto.setStatus(pkg.getStatus());
        return dto;
    }

}