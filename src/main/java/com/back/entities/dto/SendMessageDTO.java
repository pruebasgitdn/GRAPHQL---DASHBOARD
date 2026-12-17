package com.back.entities.dto;

import com.back.enums.ConversationType;

import java.util.UUID;

public record SendMessageDTO(
        UUID conversationId,
        UUID receiverId,
        String content,
        ConversationType type
) {
}
