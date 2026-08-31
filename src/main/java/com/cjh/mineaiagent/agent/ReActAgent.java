package com.cjh.mineaiagent.agent;


import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
@Slf4j
@Data
public  abstract class ReActAgent extends BaseAgent{

    public abstract boolean think();

    public abstract String act();

    @Override
    public String step(){
        try {
            boolean is_should_act=think();
            if(!is_should_act){
               return getMessageList().getLast().getText();
            }
            return act();
        } catch (Exception e) {
            e.printStackTrace();
            return "步骤执行失败"+e.getMessage();
        }
    }
}
