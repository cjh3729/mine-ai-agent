package com.cjh.mineaiagent.rag;

import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Component;

/**
 *
 * 自定义的Rag检索增强顾问
 */
@Component
public class LoveAppRagCostumeAdvisorFactory {
    public  static Advisor createLoveAppRagCostumeAdvisor(VectorStore vectorStore,String status){
        Filter.Expression expression= new FilterExpressionBuilder()
                                            .eq("status",status).build();

        return  RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .filterExpression(expression)//过滤条件
                        .similarityThreshold(0.50)//相似度阈值
                        .vectorStore(vectorStore)
                        .topK(3)//返回检索数量
                        .build())
                .queryAugmenter(LoveAppContextualQueryAugmenterFactory.createContextualQueryAugmenter())
                .build();

    }
}
