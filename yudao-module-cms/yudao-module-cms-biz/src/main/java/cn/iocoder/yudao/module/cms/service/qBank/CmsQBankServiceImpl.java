package cn.iocoder.yudao.module.cms.service.qBank;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.TagExamInfoVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppQBankExamReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.dal.mysql.subject.CmsSubjectMapper;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.utils.QBankUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description
 * @date 2026/1/20 22:53
 **/
@Service
@Validated
@RequiredArgsConstructor
public class CmsQBankServiceImpl implements CmsQBankService {


    private final CmsColumnService catalogService;

    private final CmsSubjectMapper subjectMapper;

    @Override
    public List<TagExamInfoVO> getExamInfo(AppQBankExamReqVO reqVO) {
        Long siteId = reqVO.getSiteId();
        CmsColumnDO catalog = null;
        if(IdUtils.validate(reqVO.getCatalogId())){
            catalog = catalogService.getCatalog(reqVO.getCatalogId());
        }

        if(catalog == null && StringUtils.isNotEmpty(reqVO.getCatalogAlias())){
            catalog = catalogService.getCatalogByAlias(siteId, reqVO.getCatalogAlias());
        }

        List<CmsColumnDO> catalogList = catalogService.resolveCatalogList(siteId, catalog, reqVO.getLevel());

        Set<Long> filterCatalogIds = catalogList.stream().map(CmsColumnDO::getId).collect(Collectors.toSet());
        // 4. 获取所有学科
        List<CmsSubjectDO> allSubjects = subjectMapper.selectList(new LambdaQueryWrapper<CmsSubjectDO>()
                .eq(CmsSubjectDO::getSiteId, siteId));

        // 5. 按栏目过滤学科（避免重复）
        List<CmsSubjectDO> filteredSubjects = allSubjects.stream()
                .filter(subject -> {
                    List<Long> categoryIds = subject.getCategoryIds();
                    return CollUtil.isNotEmpty(categoryIds) &&
                            categoryIds.stream().anyMatch(filterCatalogIds::contains);
                })
                .distinct()
                .toList();

        // 提前批量查询所有栏目信息（避免循环查库）
        Set<Long> allCategoryIds = filteredSubjects.stream()
                .flatMap(subject -> Optional.ofNullable(subject.getCategoryIds()).stream().flatMap(List::stream))
                .collect(Collectors.toSet());

        Map<Long, CmsColumnDO> catalogMap = catalogService.getCatalogMap(allCategoryIds);

        // 构造 VO 列表
        List<TagExamInfoVO> voList = filteredSubjects.stream()
                .map(subject -> QBankUtils.buildTagExamInfoVO(subject, catalogMap, catalogService))
                .toList();

        if(Boolean.FALSE.equals(reqVO.getGroup())) {
            voList = QBankUtils.filterLatestByName(voList);
        }

        List<TagExamInfoVO> list = voList
                .stream()
                .filter(vo -> vo.getExamTime() != null && !"--".equals(vo.getExamTime()))
                .toList();

        if(reqVO.getLimit() != null){
            return list.subList(0, reqVO.getLimit());
        }
        return list;

    }


}