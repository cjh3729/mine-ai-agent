package com.cjh.mineaiagent.rag;



import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;

public class LoveAppContextualQueryAugmenterFactory {
    public static ContextualQueryAugmenter createContextualQueryAugmenter(){
        PromptTemplate promptTemplate=new PromptTemplate("""
                你应该并且只能一字不差的输出以下文本,同时不能输出除了这段话外的其他信息:
                    抱歉,我只能回答恋爱相关问题，别的问题不能帮助你哦，
                    如果需要的话可以访问其他的大模型。
                """);
        return  ContextualQueryAugmenter.builder()
                .allowEmptyContext(false)
                .emptyContextPromptTemplate(promptTemplate)
                .build();
    }
}
