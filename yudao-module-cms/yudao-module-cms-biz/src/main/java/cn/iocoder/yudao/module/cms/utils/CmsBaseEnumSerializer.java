package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.module.cms.enums.CmsQuestionPatternEnum;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-24 9:44
 **/
public class CmsBaseEnumSerializer extends JsonSerializer<CmsQuestionPatternEnum> {
    @Override
    public void serialize(CmsQuestionPatternEnum cmsBaseEnum, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        jsonGenerator.writeNumber(cmsBaseEnum.getCode());
    }
}
