package com.back.entities;


import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;



//miembros del chat

@Entity
@Table(
        name = "conversation_members",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"conversation_id", "user_id"}
                )
        }
)
public class ConversationMembers {



    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private LocalDateTime joinedAt;
    private LocalDateTime lastReadAt;
    //private LocalDateTime mutedUntil;
    private boolean active = true;


    public ConversationMembers() {
    }

    public ConversationMembers(Conversation conversation, User user) {
        this.conversation = conversation;
        this.user = user;
        this.joinedAt = LocalDateTime.now();
        this.active = true;
    }


}
