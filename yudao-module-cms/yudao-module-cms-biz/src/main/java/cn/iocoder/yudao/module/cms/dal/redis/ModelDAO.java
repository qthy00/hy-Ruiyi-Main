package cn.iocoder.yudao.module.cms.dal.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.MetaModelField;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.CmsModelFieldDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.model.MetaModel;
import cn.iocoder.yudao.module.cms.dal.mysql.model.CmsModelFieldMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.model.CmsModelMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.module.cms.dal.redis.RedisKeyConstants.CMS_MODEL_MONITOR;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/23 16:21
 **/
@Repository
@RequiredArgsConstructor
public class ModelDAO {

    private final StringRedisTemplate stringRedisTemplate;

    private final CmsModelMapper modelMapper;

    private final CmsModelFieldMapper modelFieldMapper;

    private final RedissonClient redissonClient;

    public MetaModel get(Long modelId) {
        String redisKey = formatKey(modelId);
        String json = stringRedisTemplate.opsForValue().get(redisKey);
        if(json != null){
            // 使用 Jackson 的 TypeReference 指定具体的泛型类型
            return JsonUtils.parseObject(json, new TypeReference<MetaModel>(){});
        }
        RLock lock = redissonClient.getLock("lock:" + redisKey);
        try {
            lock.lock(5, TimeUnit.SECONDS); // 最多持有 5s，避免死锁

            json = stringRedisTemplate.opsForValue().get(redisKey);
            if (json != null) {
                return JsonUtils.parseObject(json, new TypeReference<MetaModel>() {});
            }

            CmsModelDO model = modelMapper.selectById(modelId);
            if (model == null) {
                return null;
            }
            List<MetaModelField> fields = modelFieldMapper.selectList(new LambdaQueryWrapperX<CmsModelFieldDO>()
                    .eq(CmsModelFieldDO::getModelId, modelId)
                    .orderByAsc(CmsModelFieldDO::getSortFlag)
                    .orderByAsc(CmsModelFieldDO::getId)
            ).stream().map(MetaModelField::new).toList();

            MetaModel metaModel = new MetaModel();
            metaModel.setModel(model);
            metaModel.setFields(fields);

            set(modelId, metaModel);
            return metaModel;
        }finally {
            lock.unlock();
        }
    }


    public void set(Long modelId, MetaModel value ){
        String redisKey = formatKey(modelId);
        String json = JsonUtils.toJsonString(value);
        stringRedisTemplate.opsForValue().set(redisKey, json);
    }

    public void delete(Long modelId){
        String redisKey = formatKey(modelId);
        stringRedisTemplate.delete(redisKey);
    }

    public Boolean hasKey(Long modelId){
        String redisKey = formatKey(modelId);
        return stringRedisTemplate.hasKey(redisKey);
    }
    
    
    public String formatKey(Long modelId){
        return String.format(CMS_MODEL_MONITOR, modelId);
    }
}
