package com.example.chat.controller;

import com.example.chat.dto.MessageDTO;
import com.example.chat.entity.Message;
import com.example.chat.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MessageController {

    private final MessageService messageService;

    /**
     * 메시지 전송
     */
    @PostMapping
    public ResponseEntity<MessageDTO.Response> sendMessage(@RequestBody MessageDTO.SendRequest request) {
        try {
            Message message = messageService.sendMessage(
                    request.getChatRoomId(),
                    request.getSenderId(),
                    request.getContent()
            );
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(MessageDTO.Response.from(message));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 채팅방의 모든 메시지 조회
     */
    @GetMapping("/chatroom/{chatRoomId}")
    public ResponseEntity<List<MessageDTO.Response>> getMessagesByChatRoom(@PathVariable Long chatRoomId) {
        try {
            List<Message> messages = messageService.findMessagesByChatRoomId(chatRoomId);
            List<MessageDTO.Response> responses = messages.stream()
                    .map(MessageDTO.Response::from)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responses);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 채팅방의 메시지 페이징 조회
     */
    @GetMapping("/chatroom/{chatRoomId}/paged")
    public ResponseEntity<Page<MessageDTO.Response>> getMessagesByChatRoomPaged(
            @PathVariable Long chatRoomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Message> messages = messageService.findMessagesByChatRoomIdWithPaging(chatRoomId, pageable);
            Page<MessageDTO.Response> responses = messages.map(MessageDTO.Response::from);
            return ResponseEntity.ok(responses);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 채팅방의 최근 메시지 조회
     */
    @GetMapping("/chatroom/{chatRoomId}/recent")
    public ResponseEntity<List<MessageDTO.Response>> getRecentMessages(
            @PathVariable Long chatRoomId,
            @RequestParam(defaultValue = "50") int limit) {
        try {
            List<Message> messages = messageService.findRecentMessages(chatRoomId, limit);
            List<MessageDTO.Response> responses = messages.stream()
                    .map(MessageDTO.Response::from)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responses);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 특정 사용자가 보낸 메시지 조회
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<MessageDTO.Response>> getMessagesByUser(@PathVariable Long userId) {
        try {
            List<Message> messages = messageService.findMessagesBySenderId(userId);
            List<MessageDTO.Response> responses = messages.stream()
                    .map(MessageDTO.Response::from)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responses);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 메시지 조회
     */
    @GetMapping("/{messageId}")
    public ResponseEntity<MessageDTO.Response> getMessage(@PathVariable Long messageId) {
        try {
            Message message = messageService.findById(messageId);
            return ResponseEntity.ok(MessageDTO.Response.from(message));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 메시지 삭제
     */
    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Long messageId) {
        try {
            messageService.deleteMessage(messageId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 채팅방의 모든 메시지 삭제
     */
    @DeleteMapping("/chatroom/{chatRoomId}")
    public ResponseEntity<Void> deleteAllMessagesByChatRoom(@PathVariable Long chatRoomId) {
        try {
            messageService.deleteAllMessagesByChatRoom(chatRoomId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
