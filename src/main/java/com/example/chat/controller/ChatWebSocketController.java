package com.example.chat.controller;

import com.example.chat.dto.MessageDTO;
import com.example.chat.entity.Message;
import com.example.chat.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * 채팅방에 메시지 전송
     * 클라이언트가 /app/chat/{chatRoomId}로 메시지를 보내면
     * /topic/chatroom/{chatRoomId}를 구독 중인 모든 클라이언트에게 전송
     */
    @MessageMapping("/chat/{chatRoomId}")
    @SendTo("/topic/chatroom/{chatRoomId}")
    public MessageDTO.Response sendMessage(
            @DestinationVariable Long chatRoomId,
            MessageDTO.SendRequest request) {

        // 메시지 저장
        Message message = messageService.sendMessage(
                chatRoomId,
                request.getSenderId(),
                request.getContent()
        );

        // 응답 반환 (WebSocket으로 브로드캐스트)
        return MessageDTO.Response.from(message);
    }

    /**
     * 특정 채팅방에 직접 메시지 전송 (서버에서 직접 호출용)
     */
    public void sendMessageToChatRoom(Long chatRoomId, MessageDTO.Response message) {
        messagingTemplate.convertAndSend("/topic/chatroom/" + chatRoomId, message);
    }

    /**
     * 특정 사용자에게 메시지 전송
     */
    public void sendMessageToUser(String username, MessageDTO.Response message) {
        messagingTemplate.convertAndSendToUser(username, "/queue/messages", message);
    }
}
