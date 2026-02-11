package com.investor.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.investor.common.Result;
import com.investor.common.SentinelBlockHandle;
import com.investor.common.UserContents;
import com.investor.entity.dto.ChatDTO;
import com.investor.entity.po.ChatHistory;
import com.investor.service.IChatHistoryService;
import com.investor.service.IKnowledgeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import reactor.core.publisher.Flux;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

@RequestMapping("/api/chat")
@RestController
@RequiredArgsConstructor
public class ChatController {
    private final ChatMemory chatMemory;
    private final ChatClient chatClient;
    private final IChatHistoryService chatHistoryService;
    private final IKnowledgeService knowledgeService;

    @Value("classpath:prompts/system.st")
    private Resource systemPromptResource;

    @SentinelResource(value = "chat", blockHandlerClass = SentinelBlockHandle.class, blockHandler = "chathandle")
    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chat(@Valid ChatDTO chatDTO) {
        Long userId = UserContents.getUserId();
        String message = chatDTO.getMessage();
        String conversationId = userId.toString() + "_" + chatDTO.getConversationId();
        List<Document> docs = knowledgeService.searchKnowledges(chatDTO.getMessage(), 5);
        // 2. 拼接知识内容
        String context = docs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n---\n"));
        return chatClient.prompt()
                .system(s -> s.text(systemPromptResource).param("userId", userId).param("context", context))
                .user(message)
                .advisors(MessageChatMemoryAdvisor.builder(chatMemory)
                        .conversationId(conversationId)
                        .build())
                .stream()
                .content();
    }

    @GetMapping("/history/{seesion_id}")
    public Result<List<ChatHistory>> getHistoryById(@PathVariable String seesion_id) {
        Long userId = UserContents.getUserId();
        List<ChatHistory> list = chatHistoryService.lambdaQuery().eq(ChatHistory::getUserId, userId)
                .eq(ChatHistory::getSessionId, seesion_id).orderByAsc(ChatHistory::getCreateTime).list();
        return Result.success(list);
    }

    @GetMapping("/historys")
    public Result<List<Map<String, String>>> getHistoryList() {
        Long userId = UserContents.getUserId();
        if (userId == null) {
            return Result.failMsg("无法获取用户身份");
        }
        List<ChatHistory> allRecords = chatHistoryService.lambdaQuery()
                .eq(ChatHistory::getUserId, userId)
                .orderByAsc(ChatHistory::getCreateTime)
                .list();

        Map<String, String> map = new LinkedHashMap<>();
        for (ChatHistory allRecord : allRecords) {
            map.putIfAbsent(allRecord.getSessionId(), allRecord.getContent());
        }
        List<Map<String, String>> result = map.entrySet().stream()
                .map(entry -> {
                    Map<String, String> item = new HashMap<>();
                    item.put("sessionId", entry.getKey());
                    item.put("title", entry.getValue());
                    return item;
                }).collect(Collectors.toList());
        Collections.reverse(result);
        return Result.success(result);

    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteHistoryById(@PathVariable String id) {
        Long userId = UserContents.getUserId();
        chatHistoryService.lambdaUpdate().eq(ChatHistory::getUserId, userId).eq(ChatHistory::getId, id).remove();
        return Result.successMsg("删除成功");
    }

}
