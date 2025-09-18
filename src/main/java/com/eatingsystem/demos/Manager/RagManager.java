package com.eatingsystem.demos.Manager;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.PostMapping;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
@Slf4j
public class RagManager {

    @Resource
    private GenerationParam generationParam;

    private final ChatLanguageModel dashscopeModel;
    private final ContentRetriever contentRetriever;

    public RagManager(ChatLanguageModel dashscopeModel,
                             ContentRetriever contentRetriever) {
        this.dashscopeModel = dashscopeModel;
        this.contentRetriever = contentRetriever;
    }


    /**
     * RAG 检索
     * @param question
     * @return
     */
    public String searchQuestionWithContext(String question) {
        log.warn("RAG 检索问题:{}", question);
        // 1.检索相关内容
        List<Content> contents = contentRetriever.retrieve(Query.from(question));
        // 2.构建增强提示
        String context = contents.stream()
                .map(c -> c.textSegment().text())
                .collect(Collectors.joining("\n---\n"));
        String searchByAI = null;
        log.warn("RAG 检索内容:{}", context);
           String initPrompt = String.format(" 您是本店拥有专业素养的客服,您需要根据用户问题,基于本地RAG库检索出的内容:{}," +
                   "进行礼貌精确的回答(500字以内).要求:输出形式为文本,取消加粗比如(**),注意分段落", question, context);
           searchByAI = searchWithAI(initPrompt);
           return searchByAI;
    }

    /**
     * 检索AI
     * @param updateQuestion
     * @return
     */
    public String searchWithAI(String updateQuestion){
        //1.AI生成
        Generation gen = new Generation();
        Message build = Message.builder().role(Role.ASSISTANT.getValue()).content(updateQuestion).build();
        generationParam.setMessages(Collections.singletonList(build));
        GenerationResult call = null;
        try{
            call = gen.call(generationParam);
        } catch (NoApiKeyException e) {
            throw new RuntimeException(e);
        } catch (InputRequiredException e) {
            throw new RuntimeException(e);
        }
        return call.getOutput().getChoices().get(0).getMessage().getContent().toString();
    }
}