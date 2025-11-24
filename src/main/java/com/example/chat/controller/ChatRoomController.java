package com.example.chat.controller;

import com.example.chat.dto.ChatRoomDTO;
import com.example.chat.dto.UserDTO;
import com.example.chat.entity.ChatRoom;
import com.example.chat.entity.User;
import com.example.chat.service.ChatRoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chatrooms")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ChatRoomController {

    private final ChatRoomService chatRoomService;

    /**
     * 채팅방 생성
     */
    @PostMapping
    public ResponseEntity<ChatRoomDTO.Response> createChatRoom(@RequestBody ChatRoomDTO.CreateRequest request) {
        try {
            ChatRoom.RoomType roomType = ChatRoom.RoomType.valueOf(request.getRoomType().toUpperCase());
            ChatRoom chatRoom = chatRoomService.createChatRoom(request.getName(), roomType);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ChatRoomDTO.Response.from(chatRoom));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 1:1 채팅방 생성
     */
    @PostMapping("/private")
    public ResponseEntity<ChatRoomDTO.Response> createPrivateChatRoom(@RequestBody ChatRoomDTO.CreatePrivateRequest request) {
        try {
            ChatRoom chatRoom = chatRoomService.createPrivateChatRoom(
                    request.getUser1Id(),
                    request.getUser2Id()
            );
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ChatRoomDTO.Response.from(chatRoom));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 채팅방 조회
     */
    @GetMapping("/{chatRoomId}")
    public ResponseEntity<ChatRoomDTO.Response> getChatRoom(@PathVariable Long chatRoomId) {
        try {
            ChatRoom chatRoom = chatRoomService.findById(chatRoomId);
            List<User> members = chatRoomService.findChatRoomMembers(chatRoomId);
            List<UserDTO.Response> memberResponses = members.stream()
                    .map(UserDTO.Response::from)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(ChatRoomDTO.Response.from(chatRoom, memberResponses));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 모든 채팅방 조회
     */
    @GetMapping
    public ResponseEntity<List<ChatRoomDTO.Response>> getAllChatRooms() {
        List<ChatRoom> chatRooms = chatRoomService.findAllChatRooms();
        List<ChatRoomDTO.Response> responses = chatRooms.stream()
                .map(ChatRoomDTO.Response::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * 사용자가 참여 중인 채팅방 목록 조회
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ChatRoomDTO.Response>> getChatRoomsByUserId(@PathVariable Long userId) {
        try {
            List<ChatRoom> chatRooms = chatRoomService.findChatRoomsByUserId(userId);
            List<ChatRoomDTO.Response> responses = chatRooms.stream()
                    .map(ChatRoomDTO.Response::from)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responses);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 채팅방에 사용자 추가
     */
    @PostMapping("/{chatRoomId}/members")
    public ResponseEntity<Void> addMember(
            @PathVariable Long chatRoomId,
            @RequestBody ChatRoomDTO.AddMemberRequest request) {
        try {
            chatRoomService.addUserToChatRoom(chatRoomId, request.getUserId());
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 채팅방에서 사용자 제거
     */
    @DeleteMapping("/{chatRoomId}/members/{userId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long chatRoomId,
            @PathVariable Long userId) {
        try {
            chatRoomService.removeUserFromChatRoom(chatRoomId, userId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 채팅방 삭제
     */
    @DeleteMapping("/{chatRoomId}")
    public ResponseEntity<Void> deleteChatRoom(@PathVariable Long chatRoomId) {
        try {
            chatRoomService.deleteChatRoom(chatRoomId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
