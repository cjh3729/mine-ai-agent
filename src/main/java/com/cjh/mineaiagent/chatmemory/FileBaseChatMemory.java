package com.cjh.mineaiagent.chatmemory;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.KryoObjectInput;
import com.esotericsoftware.kryo.io.Output;
import org.objenesis.strategy.StdInstantiatorStrategy;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class FileBaseChatMemory implements ChatMemoryRepository {
    private final String BASE_DIR;
    private final static Kryo kryo = new Kryo();
    //可以主动取消kryo的手动注册
    static {
        kryo.setRegistrationRequired(false);
        //设置实例策略
        kryo.setInstantiatorStrategy(new StdInstantiatorStrategy());
    }

    public FileBaseChatMemory(String dir) {
        this.BASE_DIR = dir;
        File baseDir = new File(dir);
        if (!baseDir.exists()) {
            baseDir.mkdirs();
        }
    }



    /**
     * 每个会话文件单独保存
     *
     * @param conversationId
     * @return
     */
    private File getConversationFile(String conversationId) {
        return new File(BASE_DIR, conversationId + ".kryo");
    }

    /**
     * 根据id获取对话历史消息列表
     *
     * @param conversationId
     * @return
     */
    private List<Message> getOrCreateConversion(String conversationId) {
        File file = getConversationFile(conversationId);
        List<Message> list = new ArrayList<>();
        if (file.exists()) {
            try (Input input = new Input(new FileInputStream(file))) {
                list = kryo.readObject(input, ArrayList.class);
            } catch (IOException e) {
                e.printStackTrace();
                }
            }
            return list;
        }
    private  void saveConversation(List<Message> messages,String conversationId){
        File file=getConversationFile(conversationId);
        try (Output output = new Output(new FileOutputStream(file))) {
            kryo.writeObject(output,messages);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    @Override
    public List<String> findConversationIds() {
        File file=new File(BASE_DIR);
        List<String> list=new ArrayList<>();
        if(file.exists())
         list = Arrays.stream(file.list()).map(name -> name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name
        ).collect(Collectors.toList());
        return list;
    }

    @Override
    public List<Message> findByConversationId(String conversationId) {
        return getOrCreateConversion(conversationId);
    }

    @Override
    public void saveAll(String conversationId, List<Message> messages) {
        List<Message> list=getOrCreateConversion(conversationId);
        list.addAll(messages);
        saveConversation(list,conversationId);
    }

    @Override
    public void deleteByConversationId(String conversationId) {
        File file=getConversationFile(conversationId);
        if(file.exists()){
            file.delete();
        }
    }
}
