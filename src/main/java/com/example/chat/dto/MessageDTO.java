package com.example.chat.dto;

import com.example.chat.entity.Message;
import lombok.*;

import java.time.LocalDateTime;

public class MessageDTO {

    @Getter @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SendRequest {
        private Long chatRoomId;
        private Long senderId;
        private String content;
    }

    @Getter @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private Long chatRoomId;
        private Long senderId;
        private String senderNickname;
        private String content;
        private LocalDateTime sentAt;

        public static Response from(Message message) {
            return Response.builder()
                    .id(message.getId())
                    .chatRoomId(message.getChatRoom().getId())
                    .senderId(message.getSender().getId())
                    .senderNickname(message.getSender().getNickname())
                    .content(message.getContent())
                    .sentAt(message.getSentAt())
                    .build();
        }
    }
}
