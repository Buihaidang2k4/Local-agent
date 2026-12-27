package com.localagent.service.impl;

import com.localagent.service.AttachmentService;
import com.localagent.service.ChatService;
import com.localagent.service.MemoryCommandParser;
import com.localagent.service.MemoryService;
import com.localagent.service.SystemPrompt;
import com.localagent.dto.ChatResponse;
import com.localagent.model.Conversation;
import com.localagent.repository.ConversationRepository;
import com.localagent.tool.CalculatorTools;
import com.localagent.tool.CodeTools;
import com.localagent.tool.MemoryTools;
import com.localagent.tool.WebSearchTools;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatServiceImpl implements ChatService {
    ChatClient chatClient;
    ConversationRepository conversationRepository;
    AttachmentService attachmentService;
    MemoryService memoryService;
    SystemPrompt systemPrompt;
    SessionService sessionService;
    CalculatorTools calculatorTools;
    MemoryTools memoryTools;
    WebSearchTools webSearchTools;
    CodeTools codeTools;

    @NonFinal
    @Value("${agent.tools.enabled}")
    boolean toolsEnabled;

    @NonFinal
    @Value("${spring.ai.ollama.chat.model}")
    String chatModel;


    @Override
    public ChatResponse generateReply(String message, String conversationId, List<String> fileIds) {
        String result = buildChatRequest(message, conversationId, fileIds)
                .call()
                .content();

        return new ChatResponse(result, chatModel, conversationId);
    }

    @Override
    public Flux<String> streamReply(String message, String conversationId, List<String> fileIds) {
        return buildChatRequest(message, conversationId, fileIds)
                .stream()
                .content();
    }

    private ChatClient.ChatClientRequestSpec buildChatRequest(String message, String conversationId, List<String> fileIds) {
        // Đọc tệp trước: nếu fileIds sai thì không tạo ra đoạn chat rỗng
        String searchQuery = buildFileSearchQuery(conversationId, message);
        String documents = attachmentService.buildAttachmentContext(conversationId, fileIds, searchQuery)
                + attachmentService.buildKnowledgeContext(message, searchQuery);
        saveConversation(conversationId, message);
        boolean remembered = memoryService.saveMemoryFromMessage(message);

        boolean webSearch = toolsEnabled && webSearchTools.isSearchConfigured();
        ChatClient.ChatClientRequestSpec spec = chatClient.prompt()
                .advisors(SessionAdvisors.session(conversationId))
                // Trí nhớ và tệp đi theo system prompt nên không bị lưu lặp vào lịch sử chat
                .system(systemPrompt.buildSystemPrompt(webSearch, memoryService.buildMemoryPrompt(), documents))
                .user(message);
        if (!toolsEnabled) {
            return spec;
        }
        List<Object> tools = new ArrayList<>(List.of(calculatorTools));
        // Chỉ đưa công cụ ghi nhớ khi người dùng nói đến việc nhớ, để trang web hay tài liệu lạ không tự ghi
        // vào trí nhớ. Câu lệnh "ghi nhớ" thì đã lưu rồi, đưa thêm sẽ bị lưu trùng
        if (!remembered && MemoryCommandParser.mentionsRemembering(message)) {
            tools.add(memoryTools);
        }
        if (webSearch) {
            tools.add(webSearchTools);
        }
        if (codeTools.isCodeAccessEnabled()) {
            tools.add(codeTools);
        }
        return spec.tools(tools.toArray());
    }

    /** Câu hỏi nối ("còn phần đó thì sao?") thiếu ngữ cảnh, nên tìm trong tệp kèm cả các câu hỏi trước. */
    private String buildFileSearchQuery(String conversationId, String message) {
        if (sessionService.findById(conversationId) == null) {
            return message;
        }
        List<String> questions = sessionService.getEvents(conversationId, EventFilter.all()).stream()
                .filter(event -> event.hasMessage() && !event.isSynthetic()
                        && event.getMessageType() == MessageType.USER)
                .map(event -> event.getMessage().getText())
                .toList();
        List<String> query = new ArrayList<>(questions.subList(Math.max(0, questions.size() - 2), questions.size()));
        query.add(message);
        return String.join("\n", query);
    }

    private void saveConversation(String conversationId, String message) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseGet(() -> new Conversation(conversationId, message));
        conversation.markUpdated();
        conversationRepository.save(conversation);
    }
}
