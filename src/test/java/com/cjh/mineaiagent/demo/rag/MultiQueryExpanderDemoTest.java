package com.cjh.mineaiagent.demo.rag;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.rag.Query;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class MultiQueryExpanderDemoTest {

    @Resource
    ChatModel dashscopeChatModel;


    @Test
    void expand() {
        MultiQueryExpanderDemo multiQueryExpanderDemo = new MultiQueryExpanderDemo(dashscopeChatModel);
        List<Query> expand = multiQueryExpanderDemo.expand();
        System.out.println(expand);
    }
}