package cn.iocoder.yudao.module.cms.dal.dataobject.model;

import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/23 16:15
 **/
@Data
public class MetaModel {

    private CmsModelDO model;

    private List<MetaModelField> fields;
}
