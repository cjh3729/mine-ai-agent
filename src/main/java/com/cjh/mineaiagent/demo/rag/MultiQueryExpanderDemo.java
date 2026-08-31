package com.cjh.mineaiagent.demo.rag;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;

import java.util.List;

/**
 * 查询扩展器demo
 */
public class MultiQueryExpanderDemo {


    private  final ChatClient.Builder chatClientBuilder;
    public MultiQueryExpanderDemo(ChatModel dashscopeChatModel){
        this.chatClientBuilder=ChatClient.builder(dashscopeChatModel);
    }

    public List<Query> expand(){
        MultiQueryExpander queryExpander = MultiQueryExpander.builder()
                .chatClientBuilder(chatClientBuilder)
                .numberOfQueries(3)
                .build();
        List<Query> queries = queryExpander.expand(new Query("你是什么大模型啊啊啊啊啊啊啊，我去呀啊啊啊啊"));
                return  queries;
    }
}
