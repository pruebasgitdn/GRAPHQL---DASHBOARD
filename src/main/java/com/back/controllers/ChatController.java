package com.back.controllers;


import com.back.entities.User;
import com.back.entities.dto.MessagesDTO;
import com.back.entities.dto.PrivateMessageRequest;
import com.back.entities.dto.PrivateMessageResponse;
import com.back.entities.dto.SendMessageDTO;
import com.back.repositories.UserRepository;
import com.back.security.UserDetailsImpl;
import com.back.services.MessagesService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class ChatController {



    // componente para enviar mensajes en tiempo real mediante
    // websocket usando protocolos como stomp
    private final SimpMessagingTemplate messagingTemplate;
    private final UserRepository userRepository;
    private final MessagesService messagesService;


    //private final ChatMessageService chatMessageService;


    //Al cliente (STOMP) publicar al /chat.private ejecutar ...
    @MessageMapping("/chat.private")
    public MessagesDTO sendPrivMessage(
            SendMessageDTO request,
            Principal authentication
    ) {
        if (authentication == null ) {
            throw new IllegalStateException(
                    "Usuario no autenticado"
            );
        }



        System.out.println("Content request /chat.private: "+ request);


        User sender = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Emisor no encontrado"));

        User receiver = userRepository.findById(request.receiverId())
                .orElseThrow(() ->
                        new RuntimeException("Destinatario no encontrado"));

        //Invocar servicio de sendDirectMessage
        MessagesDTO responseService = messagesService.sendDirectMessage(request.content(),sender.getId(),receiver.getId());


        System.out.println("Respuesta sendPrivMessage: "+responseService);

//        messagingTemplate.convertAndSendToUser(
//                receiver.getEmail(),
//                "/queue/messages",
//                responseService
//        );

        messagingTemplate.convertAndSend(
                "/topic/conversations/" + responseService.conversationId(),
                responseService
        );

        return  responseService;


    }





    @MessageMapping("/chat00")
    private void getMessage(Message message){


        // El servicio valida la pertenencia a la conversación,
        // obtiene el remitente autenticado y persiste el mensaje.
       // ChatMessageEvent event =
         //       chatMessageService.send(input, authentication);

        // El evento solo se publica después de validar y guardar.
//        messagingTemplate.convertAndSend(
//                "/topic/conversations/" + event.conversationId(),
//                event);

        System.out.println("MENSAJE RECIBIDO"+ message);
    }


    @MessageMapping("/chat.send")
    public void sendMessage(
            SendMessageDTO payload,
            Principal authentication
            ) {
    if (authentication == null ) {
            throw new IllegalStateException(
                    "Usuario no autenticado"
            );
        }

    // Servicio mensaje guardar =>



        User receiver = userRepository.findById(payload.receiverId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));



        messagingTemplate.convertAndSendToUser(
              receiver.getId().toString(),
                "/queue/messages",
                payload.content()
        );
    }

}
