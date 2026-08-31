package com.cjh.mineaiagent.rag;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.stereotype.Component;

@Component
public class QueryReWriter {
    private  final QueryTransformer queryTransformer;
    public QueryReWriter(ChatModel dashscopeChatModel){

         queryTransformer = RewriteQueryTransformer.builder()
                .chatClientBuilder(ChatClient.builder(dashscopeChatModel))
                .build();
    }

    public String doQueryReWrite(String prompt){
        Query query=new Query(prompt);
       return this.queryTransformer.transform(query).text();
    }
}
