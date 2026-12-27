package com.localagent.service.impl;

import com.localagent.service.MemoryCommandParser;
import com.localagent.service.MemoryService;
import com.localagent.model.Memory;
import com.localagent.repository.MemoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MemoryServiceImpl implements MemoryService {

    /** Chỉ đọc chừng này điều mới nhất khi dựng prompt, dù bảng lớn đến đâu. */
    private static final int PROMPT_CANDIDATES = 100;

    private final MemoryRepository repository;

    @Value("${agent.memory.context-chars:1500}")
    private int contextChars;

    @Override
    @Transactional
    public boolean saveMemoryFromMessage(String message) {
        Optional<String> fact = MemoryCommandParser.extractMemoryCommand(message).filter(text -> text.length() <= Memory.MAX_LENGTH);
        fact.ifPresent(this::saveMemory);
        return fact.isPresent();
    }

    @Override
    @Transactional
    public void saveMemory(String content) {
        String text = content.strip();
        if (text.isEmpty() || text.length() > Memory.MAX_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Nội dung cần nhớ phải từ 1 đến " + Memory.MAX_LENGTH + " ký tự");
        }
        if (!repository.existsByContentIgnoreCase(text)) {
            repository.save(new Memory(text));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Memory> listMemories(Pageable pageable) {
        return repository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Override
    @Transactional
    public void deleteMemory(String id) {
        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public String buildMemoryPrompt() {
        List<String> lines = new ArrayList<>();
        int used = 0;
        for (Memory memory : repository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, PROMPT_CANDIDATES))) {
            used += memory.getContent().length();
            if (used > contextChars) {
                break;
            }
            lines.add("- " + memory.getContent());
        }
        if (lines.isEmpty()) {
            return "";
        }
        return "\n\nThings the user asked you to remember in earlier chats (use them only when relevant):\n"
                + String.join("\n", lines.reversed());
    }
}
