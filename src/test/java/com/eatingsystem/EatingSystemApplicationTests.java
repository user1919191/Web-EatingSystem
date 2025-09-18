package com.eatingsystem;

import dev.langchain4j.model.chat.ChatLanguageModel;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@SpringBootTest
class EatingSystemApplicationTests {

    @Resource
    private ChatLanguageModel dashScopeChatModel ;

    @Test
    void contextLoads() {
        String result = dashScopeChatModel.chat("你好");
        System.out.println(result);
    }
}
