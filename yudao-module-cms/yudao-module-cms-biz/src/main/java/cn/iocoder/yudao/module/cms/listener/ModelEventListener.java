package cn.iocoder.yudao.module.cms.listener;


import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.fixed.dict.ModelDataType;
import cn.iocoder.yudao.module.cms.listener.event.*;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.model.IModelDataService;
import cn.iocoder.yudao.module.cms.service.model.impl.CmsExtendMetaModelType;
import cn.iocoder.yudao.module.cms.service.property.impl.CatalogExtendModelProperty;
import cn.iocoder.yudao.module.cms.service.property.impl.ContentExtendModelProperty;
import cn.iocoder.yudao.module.cms.service.property.impl.SiteExtendModelProperty;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ModelEventListener {

	private final IModelDataService modelDataService;

	private final CmsColumnService catalogService;


	@EventListener
	public void afterSiteSave(AfterSiteSaveEvent event) {
		String modelId = SiteExtendModelProperty.getValue(event.getSite().getConfigProps());
		if (NumberUtils.isDigits(modelId)) {
			String dataId = event.getSite().getId().toString();
			this.saveModelData(Long.valueOf(modelId), ModelDataType.SITE, dataId, event.getSiteDTO().getParams());
		}
	}

	@EventListener
	public void afterSiteDelete(AfterSiteDeleteEvent event) {
		String modelId = SiteExtendModelProperty.getValue(event.getSite().getConfigProps());
		if (NumberUtils.isDigits(modelId)) {
			String dataId = event.getSite().getId().toString();
			this.modelDataService.deleteModelDataByPkValue(Long.valueOf(modelId),
					List.of(Map.of(
							CmsExtendMetaModelType.FIELD_MODEL_ID.getCode(), modelId,
							CmsExtendMetaModelType.FIELD_DATA_TYPE.getCode(), ModelDataType.SITE,
							CmsExtendMetaModelType.FIELD_DATA_ID.getCode(), dataId
					)));
		}
	}

	@EventListener
	public void afterCatalogSave(AfterCatalogSaveEvent event) {
		String modelId = CatalogExtendModelProperty.getValue(event.getCatalog().getConfigProps());
		if (NumberUtils.isDigits(modelId)) {
			String dataId = event.getCatalog().getId().toString();
			this.saveModelData(Long.valueOf(modelId), ModelDataType.CATALOG, dataId, event.getExtendParams());
		}
	}

	@EventListener
	public void afterCatalogDelete(AfterCatalogDeleteEvent event) {
		this.removeModelDataByCatalog(event.getCatalog());
	}

	private void removeModelDataByCatalog(CmsColumnDO catalog) {
		String modelId = CatalogExtendModelProperty.getValue(catalog.getConfigProps());
		if (NumberUtils.isDigits(modelId)) {
			String dataId = catalog.getId().toString();
			this.modelDataService.deleteModelDataByPkValue(Long.valueOf(modelId),
					List.of(Map.of(
							CmsExtendMetaModelType.FIELD_MODEL_ID.getCode(), modelId,
							CmsExtendMetaModelType.FIELD_DATA_TYPE.getCode(), ModelDataType.CATALOG,
							CmsExtendMetaModelType.FIELD_DATA_ID.getCode(), dataId
					)));
		}
	}

	@EventListener
	public void onCatalogClear(OnCatalogClearEvent event) {
		this.removeModelDataByCatalog(event.getCatalog());
	}


	@EventListener
	public void afterContentEditorInit(AfterContentEditorInitEvent event) {
		ContentVO vo = event.getContentVO();
		List<CmsClassificationsRespVO> classifications = vo.getClassifications();
		Set<Long> catalogIds = classifications.stream()
				.map(CmsClassificationsRespVO::getCategoryId).collect(Collectors.toSet());

		Map<Long, CmsColumnDO> catalogMap = catalogService.getCatalogMap(catalogIds);
		Set<Long> modelIds = new HashSet<>();

		catalogMap.values().forEach(catalog -> {
			String modelId = ContentExtendModelProperty.getValue(catalog.getConfigProps());
			if (NumberUtils.isDigits(modelId)) {
				modelIds.add(Long.valueOf(modelId));
			}
		});
		vo.getCatalogConfigProps().put(ContentExtendModelProperty.ID, modelIds);
	}


	@EventListener
	public void afterContentSave(AfterContentSaveEvent event) {
		IContent<?> content = event.getContent();
		String modelId = ContentExtendModelProperty.getValue(content.getCatalog().getConfigProps());
		if (NumberUtils.isDigits(modelId)) {
			String dataId = String.valueOf(content.getContentEntity().getId());
			this.saveModelData(Long.valueOf(modelId), ModelDataType.CONTENT, dataId, content.getParams());
		}
	}

	@EventListener
	public void afterContentDelete(AfterContentDeleteEvent event) {
		IContent<?> content = event.getContent();
		String modelId = ContentExtendModelProperty.getValue(content.getCatalog().getConfigProps());
		if (NumberUtils.isDigits(modelId)) {
			String dataId = String.valueOf(content.getContentEntity().getId());
			this.modelDataService.deleteModelDataByPkValue(Long.valueOf(modelId),
					List.of(Map.of(
							CmsExtendMetaModelType.FIELD_MODEL_ID.getCode(), modelId,
							CmsExtendMetaModelType.FIELD_DATA_TYPE.getCode(), ModelDataType.CONTENT,
							CmsExtendMetaModelType.FIELD_DATA_ID.getCode(), dataId
					)));
		}
	}

	@EventListener
	public void afterContentCopy(AfterContentCopyEvent event) {
		CmsContentDO sourceContent = event.getSourceContent();
		CmsColumnDO sourceCatalog = catalogService.getCatalog(sourceContent.getCatalogId());
		String sourceModelId = ContentExtendModelProperty.getValue(sourceCatalog.getConfigProps());

		CmsContentDO copyContent = event.getCopyContent();
		CmsColumnDO copyCatalog = catalogService.getCatalog(copyContent.getCatalogId());
		String copyModelId = ContentExtendModelProperty.getValue(copyCatalog.getConfigProps());

		if (NumberUtils.isDigits(sourceModelId) && IdUtils.validate(Long.valueOf(sourceModelId))
				&& sourceModelId.equals(copyModelId)) {
			Map<String, Object> data = this.modelDataService.getModelDataByPkValue(Long.valueOf(sourceModelId), Map.of(
					CmsExtendMetaModelType.FIELD_MODEL_ID.getCode(), sourceModelId,
					CmsExtendMetaModelType.FIELD_DATA_TYPE.getCode(), ModelDataType.CONTENT,
					CmsExtendMetaModelType.FIELD_DATA_ID.getCode(), sourceContent.getId()
			));
			if (!data.isEmpty()) {
				this.saveModelData(Long.valueOf(sourceModelId), ModelDataType.CONTENT, copyContent.getId().toString(), data);
			}
		}
	}

	private void saveModelData(Long modelId, String dataType, String dataId, Map<String, Object> params) {
		Map<String, Object> dataMap = new HashMap<>();
		params.forEach((fieldCode, value) -> {
            if (fieldCode.startsWith(CmsExtendMetaModelType.DATA_FIELD_PREFIX)) {
                fieldCode = StringUtils.substringAfter(fieldCode, CmsExtendMetaModelType.DATA_FIELD_PREFIX);
            }
            dataMap.put(fieldCode, value);
        });
		dataMap.put(CmsExtendMetaModelType.FIELD_MODEL_ID.getCode(), modelId);
		dataMap.put(CmsExtendMetaModelType.FIELD_DATA_TYPE.getCode(), dataType);
		dataMap.put(CmsExtendMetaModelType.FIELD_DATA_ID.getCode(), dataId);
		this.modelDataService.saveModelData(modelId, dataMap);
	}
}
