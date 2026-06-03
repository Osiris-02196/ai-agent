package com.oxiris.yuaiagent.chatmemory;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.PromptTemplate;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 基于文件的 ChatMemory 实现，使用 Kryo 序列化将对话消息持久化到磁盘文件。
 * 每个 conversationId 对应一个独立的 .kryo 文件，适用于跨进程/重启保留对话历史。
 */
public class FileBasedChatMemory implements ChatMemory {

    /** 消息文件的存储目录 */
    private final Path storagePath;
    /** Kryo 序列化器实例 */
    private final Kryo kryo;

    /** 默认使用当前工作目录下的 chat-memory/ 作为存储目录 */
    public FileBasedChatMemory() {
        this(Paths.get("chat-memory"));
    }

    /** 指定存储目录（字符串路径） */
    public FileBasedChatMemory(String storagePath) {
        this(Paths.get(storagePath));
    }

    /** 指定存储目录 */
    public FileBasedChatMemory(Path storagePath) {
        this.storagePath = storagePath;
        this.kryo = new Kryo();
        // 关闭注册要求，允许直接序列化 Message 及其子类型，无需逐个注册
        this.kryo.setRegistrationRequired(false);
    }

    /** 根据 conversationId 计算对应的文件路径，特殊字符替换为下划线 */
    private Path getFile(String conversationId) {
        String safeName = conversationId.replaceAll("[^a-zA-Z0-9_-]", "_");
        return storagePath.resolve(safeName + ".kryo");
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        // 先读取已有消息，追加新消息后整体写回
        List<Message> existing = get(conversationId);
        existing.addAll(messages);
        save(conversationId, existing);
    }

    @Override
    public List<Message> get(String conversationId) {
        Path file = getFile(conversationId);
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try (Input input = new Input(new FileInputStream(file.toFile()))) {
            @SuppressWarnings("unchecked")
            List<Message> messages = (List<Message>) kryo.readClassAndObject(input);
            return messages != null ? new ArrayList<>(messages) : new ArrayList<>();
        } catch (Exception e) {
            // 文件损坏或不存在的场景，返回空列表避免阻塞对话
            return new ArrayList<>();
        }
    }

    @Override
    public void clear(String conversationId) {
        Path file = getFile(conversationId);
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new RuntimeException("删除对话记忆文件失败: " + conversationId, e);
        }
    }

    /** 将消息列表序列化写入文件，目录不存在时自动创建 */
    private void save(String conversationId, List<Message> messages) {
        try {
            Files.createDirectories(storagePath);
        } catch (IOException e) {
            throw new RuntimeException("创建存储目录失败", e);
        }
        Path file = getFile(conversationId);
        try (Output output = new Output(new FileOutputStream(file.toFile()))) {
            kryo.writeClassAndObject(output, new ArrayList<>(messages));
        } catch (Exception e) {
            throw new RuntimeException("保存对话记忆失败: " + conversationId, e);
        }
    }
}
