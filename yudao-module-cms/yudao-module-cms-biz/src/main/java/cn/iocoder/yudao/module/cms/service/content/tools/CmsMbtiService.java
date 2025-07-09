package cn.iocoder.yudao.module.cms.service.content.tools;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.impl.QuestionContent;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import com.alibaba.excel.Empty;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.annotation.Id;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/9 11:58
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class CmsMbtiService {

    










    public void addQuestion() {
        try{
            File file = new File("C:\\Users\\qthy-Lilia\\Desktop\\question.json");
            List<Question> questions = JsonUtils.parseArray(file, Question.class);

            List<QuestionFor> questionsFor = new ArrayList<>();
            int index = 1;
            for (Question question : questions) {
                List<Question.Option> collect = new ArrayList<>(new HashSet<>(question.getOptions()));
                QuestionFor q = new QuestionFor();
                q.setId(index);
                q.setText(question.getQuestion_description());
                q.setDimension("");
                q.setOptionA(collect.getFirst().getOption());
                q.setOptionB(collect.getLast().getOption());
                q.setOptionAValue("");
                q.setOptionBValue("");

                questionsFor.add(q);
                index++;
            }
            File outputFile = new File("C:\\Users\\qthy-Lilia\\Desktop\\question.json");
            JsonUtils.toJsonPrettyFile(outputFile, questionsFor);
        }catch (Exception e){
            log.error("解析数据失败", e);
        }


    }

    @Data
    public static class Question {
        private  Long assessmentQuestionId;
        private  String question_id_str;
        private  String question_description;
        private List<Option> options;
        private  Integer user_option_choice;
        private  Integer user_response_time;
        private  String sound_url;


        @Data
        public static class Option {
            private String option;
        }
    }

    @Data
    public static class QuestionFor {

        private Integer id;

        private String text; // 问题文本
        private String dimension; // 维度：EI, SN, TF, JP

        private String optionA; // 选项A文本
        private String optionB; // 选项B文本

        private String optionAValue; // A代表哪一端（如 E）
        private String optionBValue; // B代表哪一端（如 I）
    }


}
