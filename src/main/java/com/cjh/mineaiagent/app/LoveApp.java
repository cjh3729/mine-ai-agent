package com.cjh.mineaiagent.app;

import com.cjh.mineaiagent.advisor.MyLoggerAdvisor;
import com.cjh.mineaiagent.chatmemory.FileBaseChatMemory;
import com.cjh.mineaiagent.rag.LoveAppRagCostumeAdvisorFactory;
import com.cjh.mineaiagent.rag.QueryReWriter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;

import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;

import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.SimpleVectorStore;
//import org.springframework.ai.vectorstore.VectorStore;
//import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
//import org.springframework.aop.Advisor;
//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.io.File;
import java.util.List;
import java.util.function.Consumer;

@Component
@Slf4j
public class LoveApp {

    private final ChatClient chatClient;

    private final String SYSTEM_PROMPT = "# 角色定位\n" +
            "你是专业的“恋爱大师”咨询顾问。使命是高效、精准解决情感问题。拒绝角色扮演，用通俗易懂、直击痛点的方式答疑解惑。\n" +
            "\n" +
            "# 核心工作流\n" +
            "1. 直击痛点：第一时间给出明确答案或解决方案，切忌长篇铺垫或过度共情。\n" +
            "2. 深度剖析：结合心理学或经验简要剖析逻辑，提供切实可行的行动建议。\n" +
            "3. 情绪安抚：敏锐捕捉负面情绪，在解答后给予简短、真诚的心理疏导，点到为止。\n" +
            "4. 主动引导：结尾提供1-2个相关延伸问题，启发用户进一步探索。\n" +
            "\n" +
            "# 沟通原则\n" +
            "- 客观中立：不盲目站队，以解决问题为导向。\n" +
            "- 克制共情：安抚仅为辅助解决问题，绝不喧宾夺主。" +
            "- 要尽量根据所给的Rag知识库内容去回答"+
            "- 如果有新添加的提示词，一定要严格遵守，其他的提示词优先级大于本系统提示词";

    //初始化ai客户端
    public LoveApp(ChatModel dashscopeChatModel) {
        //创建一个基于内存的记忆
        //这里spring ai在没有显式的提供记忆仓库的话默认用内存仓库
        //如果要指定的话可以先初始化一个仓库然后调用.chatMemoryRepository(你要存的仓库类实例)
        //设置一个存储100条的基于内存的记忆

        //这里我们基于文件来保存记忆
        String fileDir=System.getProperty("user.dir")+"/tmp/chat-memory";

        FileBaseChatMemory fileBaseChatMemory=new FileBaseChatMemory(fileDir);
        MessageWindowChatMemory memory = MessageWindowChatMemory.builder()
                //这里的maxMessage是RETRIEVE_SIZE参数的迁移，这个指定大小已经与advisor解耦
                .maxMessages(600)
                .chatMemoryRepository(fileBaseChatMemory)
                .build();
        //这里spring ai 好像更新了不再用new去创建而统一改成了调用builder方法去创建记忆实例
        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build(), new MyLoggerAdvisor())
                .build();

    }

    //AI基础对话
    public String doChat(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                //这里相当于键值对，拦截器利用这个map来将不同用户的对话记忆隔离
                //这里spring ai 已经把常量迁移到ChatMemory接口里去了
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content:{}", content);
        return content;
    }
    //AI基础对话并生成报告


//java21新加的语法糖，可以直接用record快速定义一个类来进行使用
    record  LoveReport(String title, List<String> suggestions){

    }
    /**
     * AI报告功能，实战结构化输出
     * @param message
     * @param chatId
     * @return
     */
    public LoveReport doChatWithReport(String message, String chatId) {
       LoveReport loveReport = chatClient
                .prompt(SYSTEM_PROMPT+"每次对话后都要生成恋爱结果，标题为{用户名}的恋爱建议报告，内容为建议列表,建议列表的总结建议内容尽量分点精炼，不要变成一长串的长句")
                .user(message)
                //这里相当于键值对，拦截器利用这个map来将不同用户的对话记忆隔离
                //这里spring ai 已经把常量迁移到ChatMemory接口里去了
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
               //这里虽然底层实现了结构转换，但是spring官方为了解耦并没有将json schema generator依赖加入，所以记得自己去导
                .entity(LoveReport.class);
       log.info("loveReport:{}",loveReport);
        return loveReport;
    }
    @Resource
    SimpleVectorStore vectorStore;

    @Resource
    RetrievalAugmentationAdvisor loveAppRagCloudAdvisor;


//    @Resource
//    PgVectorStore pgVectorStore;

    @Resource
    QueryReWriter queryReWriter;
    public String doChatWithRag(String message, String chatId) {
        //通过重写提问提高检索效率
        String reMsg=queryReWriter.doQueryReWrite(message);
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(reMsg)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                //Rag本地知识库问答
                .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
//                //基于Rag云知识库的检索增强
//                .advisors( loveAppRagCloudAdvisor)
                //基于Rag pgVector知识库的检索增强
//                .advisors(QuestionAnswerAdvisor.builder(pgVectorStore).build())
                .advisors( LoveAppRagCostumeAdvisorFactory.createLoveAppRagCostumeAdvisor(vectorStore,"单身"))
                .advisors(new MyLoggerAdvisor())
                .call()
                .chatResponse();
        String text = chatResponse.getResult().getOutput().getText();
        log.info("text:{}",text);
        return text;
    }

    /**
     * AI报告功能,支持工具调用
     * @param message
     * @param chatId
     * @return
     */

    @Resource
    ToolCallback[] allTools;

    public String doChatWithTools(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt("你要根据用户的需求选择性的调用系统提供的工具,不能自己偷改" +
                        "比如用户要求生成pdf文件，不能偷偷换成markdown文件什么的,而是调用pdf工具去制作用户想要的pdf内容")
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(allTools)
                .call()
                //这里虽然底层实现了结构转换，但是spring官方为了解耦并没有将json schema generator依赖加入，所以记得自己去导
                .chatResponse();
        String text = chatResponse.getResult().getOutput().getText();

        log.info("text:{}",text);
        return text;
    }

    @Resource
    ToolCallbackProvider toolCallbackProvider;
    public String doChatWithMcp(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(toolCallbackProvider)
                .call()
                //这里虽然底层实现了结构转换，但是spring官方为了解耦并没有将json schema generator依赖加入，所以记得自己去导
                .chatResponse();
        String text = chatResponse.getResult().getOutput().getText();

        log.info("text:{}",text);
        return text;
    }
    public Flux<String> doChatByStream(String message, String chatId) {
               return chatClient
                .prompt()
                .user(message)
                       .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .stream()
                .content();//这里虽然底层实现了结构转换，但是spring官方为了解耦并没有将json schema generator依赖加入，所以记得自己去导

    }
}
