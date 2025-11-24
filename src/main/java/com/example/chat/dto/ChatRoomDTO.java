package com.example.chat.dto;

import com.example.chat.entity.ChatRoom;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class ChatRoomDTO {

    @Getter @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {
        private String name;
        private String roomType; // PRIVATE or GROUP
    }

    @Getter @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreatePrivateRequest {
        private Long user1Id;
        private Long user2Id;
    }

    @Getter @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AddMemberRequest {
        private Long userId;
    }

    @Getter @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String name;
        private String roomType;
        private LocalDateTime createdAt;
        private List<UserDTO.Response> members;

        public static Response from(ChatRoom chatRoom) {
            return Response.builder()
                    .id(chatRoom.getId())
                    .name(chatRoom.getName())
                    .roomType(chatRoom.getRoomType().name())
                    .createdAt(chatRoom.getCreatedAt())
                    .build();
        }

        public static Response from(ChatRoom chatRoom, List<UserDTO.Response> members) {
            return Response.builder()
                    .id(chatRoom.getId())
                    .name(chatRoom.getName())
                    .roomType(chatRoom.getRoomType().name())
                    .createdAt(chatRoom.getCreatedAt())
                    .members(members)
                    .build();
        }
    }
}
