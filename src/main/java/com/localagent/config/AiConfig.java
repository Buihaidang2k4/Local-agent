package com.localagent.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.ChatModelSummarizer;
import org.springframework.ai.session.compaction.TokenCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    private static final String SUMMARY_PROMPT = """
            You summarize a chat so it can continue later. Keep names, numbers, decisions, the user's preferences \
            and open questions. Drop greetings. Write at most 150 words, in the language of the conversation.""";

    @Bean
    public ChatClient chatClient(
            ChatClient.Builder builder,
            SessionService sessionService,
            ChatModel chatModel,
            @Value("${agent.history.trigger-tokens}") int triggerTokens,
            @Value("${agent.history.keep-tokens}") int keepTokens) {

        return builder
                // Giới hạn lịch sử theo token để prompt không vượt num-ctx
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .compaction(TokenCountTrigger.builder().threshold(triggerTokens).build(),
                                WindowCompactionStrategy.builder()
                                        .tokenBudget(keepTokens)
                                        // Tóm tắt phần bị cắt thay vì bỏ hẳn
                                        .summarizer(ChatModelSummarizer.builder(chatModel)
                                                .systemPrompt(SUMMARY_PROMPT)
                                                .build())
                                        .build())
                        // Tóm tắt chạy sau khi trả lời để người dùng không phải chờ
                        .asyncCompaction(true)
                        .build())
                .build();
    }
}
