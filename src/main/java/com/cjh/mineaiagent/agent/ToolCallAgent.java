package com.cjh.mineaiagent.agent;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.cjh.mineaiagent.agent.model.AgentState;
import com.cjh.mineaiagent.tools.TerminateTool;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.tool.ToolCallback;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 处理工具调用的基础代理类
 */
@Data
@Slf4j
public class ToolCallAgent extends  ReActAgent{
    //可用工具
    private final ToolCallback[] availableTools;

    //保存需要调用的工具的响应结果
    private ChatResponse chatResponse;

    private  ChatOptions chatOptions;

    //工具调用管理者
    private  final ToolCallingManager toolCallingManager;
//这种写法在spring ai 1.0 m8 后已经遗弃了，现在默认要求开发者自己去完成工具调用的处理
//    //禁用Spring AI 工具调用，自己维护上下文
//    private ChatOptions chatOptions;

    public  ToolCallAgent(ToolCallback[] allTools){
        super();
        this.availableTools=allTools;
        this.toolCallingManager=ToolCallingManager.builder().build();
        this.chatOptions=DashScopeChatOptions
                .builder()
                .internalToolExecutionEnabled(false)
                .build();
        ;
    }

    /**
     * 处理当前状态并决定下一步行动
     * @return
     */
    @Override
    public boolean think() {
        if(StrUtil.isNotBlank(getNextStepPrompt())){
            UserMessage userMessage=new UserMessage(getNextStepPrompt());
            getMessageList().add(userMessage);
        }
        List<Message> messageList=getMessageList();
        Prompt prompt=new Prompt(messageList,chatOptions);
        try {
            chatResponse = getChatClient().prompt(prompt)
                      .system(getSystemPrompt())
                      .toolCallbacks(availableTools)
                      .call()
                      .chatResponse();
            AssistantMessage assistantMessage = chatResponse.getResult().getOutput();
            List<AssistantMessage.ToolCall> toolCalls = assistantMessage.getToolCalls();
            log.info(getName()+"的思考:"+assistantMessage);
            log.info(getName()+"调用了"+toolCalls.size()+"个工具");
            String tools = toolCalls.stream()
                    .map(toolCall -> String.format("工具名: %s 参数列表: %s",toolCall.name(),toolCall.arguments()))
                    .collect(Collectors.joining("\n"));
            log.info(tools);
            //如果调用工具为空，或者只是直接调用了结束工具约等于没调用工具
            if(toolCalls.isEmpty()||toolCalls.size()==1&&toolCalls.get(0).name().equals("doTerminate")){
                getMessageList().add(assistantMessage);
                setState(AgentState.FINISHED);
                return false;
            }else{
                //这时候无需注入助手消息，等会act的时候注入
                return true;
            }
        } catch (Exception e) {
           log.error(getName()+"的思考遇到了问题: "+e.getMessage());
           getMessageList().add(new AssistantMessage("处理时遇到了问题: "+e.getMessage()));
           return false;
        }

    }

    @Override
    public String act() {
        if(!chatResponse.hasToolCalls()){
            return "没有工具需要调用."+getMessageList().getLast().getText();
        }
        Prompt prompt=new Prompt(getMessageList(),chatOptions);
        ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, chatResponse);
        //记录消息上下文，这里已经包括了助手消息和工具调用的返回结果
        List<Message> newHistory = toolExecutionResult.conversationHistory();
        for (Message msg : newHistory) {
            if (!getMessageList().contains(msg)) {
                getMessageList().add(msg);
            }
        }
       ToolResponseMessage last = (ToolResponseMessage)CollUtil.getLast(toolExecutionResult.conversationHistory());
        String result = last.getResponses()
                .stream()
                .map(toolResponse -> "工具:" + toolResponse.name() + " 调用结果:" + toolResponse.responseData())
                .collect(Collectors.joining("\n"));
        //判断是否调用了终止工具
        boolean terminateCalled= last.getResponses()
                .stream().anyMatch(response -> response.name().equals("doTerminate"));
        if(terminateCalled){
            //任务结束
            setState(AgentState.FINISHED);
        }
        log.info(result);
        return result;
    }
}
