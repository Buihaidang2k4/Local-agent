package com.localagent.service;

import com.localagent.model.Conversation;
import com.localagent.dto.MessageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/** Quản lý đoạn chat: danh sách, lịch sử tin nhắn, rẽ nhánh, đổi tên, xóa. */
public interface ConversationService {

    /** Tạo chat con: chép lịch sử của chat cha tại thời điểm này, sau đó hai bên độc lập. */
    Conversation createBranchConversation(String parentId, String title);

    /** Đoạn chat mới nhất trước, lọc theo tiêu đề nếu có query. Khi có auth phải lọc theo chủ sở hữu. */
    Page<Conversation> listConversations(String query, Pageable pageable);

    List<MessageResponse> getConversationMessages(String id);

    Conversation renameConversation(String id, String title);

    Page<Conversation> listBranchConversations(String parentId, Pageable pageable);

    /** Xóa đoạn chat cùng toàn bộ chat con, cháu của nó. */
    void deleteConversation(String id);
}
