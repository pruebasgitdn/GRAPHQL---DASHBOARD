package com.back.entities.dto;

import com.back.enums.ConversationType;
import lombok.Builder;

import java.util.UUID;


@Builder
public record MessagesDTO(

        UUID id,
        UUID senderId,
        String emailSender,
        UUID conversationId,
        ConversationType conversationType,
        String content
) {



}
