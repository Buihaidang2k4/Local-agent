package com.localagent.tool;

import com.localagent.service.MemoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemoryTools {

    private final MemoryService memoryService;

    @Tool(description = "Save a lasting fact about the user for future chats. "
            + "Only use it when the user tells you something about themselves and wants it remembered.")
    public String rememberUserFact(@ToolParam(description = "One short sentence") String fact) {
        memoryService.saveMemory(fact);
        return "Saved.";
    }
}
