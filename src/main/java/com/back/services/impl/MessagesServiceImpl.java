package com.back.services.impl;

import com.back.entities.Conversation;
import com.back.entities.ConversationMembers;
import com.back.entities.Message;
import com.back.entities.User;
import com.back.entities.dto.ConversationDTO;
import com.back.entities.dto.MessagesDTO;
import com.back.enums.ConversationType;
import com.back.repositories.ConversationMembersRepository;
import com.back.repositories.ConversationRepository;
import com.back.repositories.MessagesRepository;
import com.back.repositories.UserRepository;
import com.back.services.MessagesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class MessagesServiceImpl implements MessagesService {

    private final ConversationMembersRepository conversationMembersRepository;
    private final ConversationRepository conversationRepository;
    private final MessagesRepository messagesRepository;
    private final UserRepository userRepository;


    @Override
    public List<MessagesDTO> getMessagesByConversationId(UUID conversationId, UUID auth) {

        if(!conversationMembersRepository.existsByConversation_IdAndUser_Id(conversationId, auth)) {
            throw new RuntimeException("No eres miembro de esta conversacion no tienes permisos");
        }


        return messagesRepository.findMessagesByConversationId(conversationId);
    }

    @Override
    public MessagesDTO sendDirectMessage(
                                         String content,
                                         UUID senderId,
                                         UUID receiverId
                                         ) {

        //1. Verificar conversacion exisistente si o no
        //De no ser asi para crearla al momento de enviar el
        //Mensaje si sabe

        Optional<ConversationDTO> existConversation  =
                conversationRepository.findDirectConversationBetweenTwoUsers(senderId,receiverId);


        if(existConversation.isEmpty()){
            // 2. Crearla
            Conversation conversation = new Conversation();

            conversation.setType(ConversationType.DIRECT);

            // 3. Buscar miembros
            User sender = userRepository.findById(senderId)
                    .orElseThrow(() -> new RuntimeException("Emisor no encontrado"));

            User receiver = userRepository.findById(receiverId)
                    .orElseThrow(() -> new RuntimeException("Receptor no encontrado"));

            // 4. ASingar los dos miembros
            List<ConversationMembers> members = List.of(
                    new ConversationMembers(conversation, sender),
                    new ConversationMembers(conversation, receiver)
            );

            //Guardar
            conversationMembersRepository.saveAll(members);
            conversationRepository.save(conversation);

            Message newMessage =  Message.builder()
                    .content(content)
                    .conversation(conversation)
                    .sender(sender)
                    .build();


            messagesRepository.save(newMessage);

            return  MessagesDTO.builder()
                    .id(newMessage.getId())
                    .senderId(newMessage.getSender().getId())
                    .emailSender(newMessage.getSender().getEmail())
                    .conversationId(newMessage.getConversation().getId())
                    .conversationType(newMessage.getConversation().getType())
                    .content(newMessage.getContent())
                    .build();

        }else {
            //Dos. Verificar pertenencia del senderId a esa conversacion
            // JPA Repo => BelongsToThisConversation(UUID convId)
            boolean belongsToThisConversation = conversationMembersRepository.
                    existsByConversation_IdAndUser_Id(existConversation.get().id(), senderId);

            if (!belongsToThisConversation) {
                throw new IllegalArgumentException("No perteneces a esa convesacion");
            }

            User sender = userRepository.findById(senderId)
                    .orElseThrow(() -> new RuntimeException("Sender not found"));


            UUID convId = existConversation.get().id();

            Conversation conversation = conversationRepository.findById(convId).
                    orElseThrow(() -> {
                        throw new RuntimeException("Conversacion no encontrada");
                    });

            //3. JPA Repo methd => guardar en mensaje
            Message newMessage = Message.builder()
                    .content(content)
                    .conversation(conversation)
                    .sender(sender)
                    .build();


            messagesRepository.save(newMessage);

            return MessagesDTO.builder()
                    .id(newMessage.getId())
                    .senderId(newMessage.getSender().getId())
                    .emailSender(newMessage.getSender().getEmail())
                    .conversationId(newMessage.getConversation().getId())
                    .conversationType(newMessage.getConversation().getType())
                    .content(newMessage.getContent())
                    .build();


        }
    }
}
