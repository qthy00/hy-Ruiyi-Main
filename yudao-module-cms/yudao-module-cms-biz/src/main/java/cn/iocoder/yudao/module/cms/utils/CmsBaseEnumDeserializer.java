package cn.iocoder.yudao.module.cms.utils;

import cn.iocoder.yudao.module.cms.enums.CmsQuestionPatternEnum;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

/**
 * @author Lilia
 * @Description
 * @date 2024-09-24 9:57
 **/
public class CmsBaseEnumDeserializer extends JsonDeserializer<CmsQuestionPatternEnum> {
    @Override
    public CmsQuestionPatternEnum deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
        int code = jsonParser.getIntValue();
        return CmsQuestionPatternEnum.getName(code);
    }
}
