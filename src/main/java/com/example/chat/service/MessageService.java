package com.example.chat.service;

import com.example.chat.entity.ChatRoom;
import com.example.chat.entity.Message;
import com.example.chat.entity.User;
import com.example.chat.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChatRoomService chatRoomService;
    private final UserService userService;

    /**
     * 메시지 전송
     */
    @Transactional
    public Message sendMessage(Long chatRoomId, Long senderId, String content) {
        ChatRoom chatRoom = chatRoomService.findById(chatRoomId);
        User sender = userService.findById(senderId);

        Message message = Message.builder()
                .chatRoom(chatRoom)
                .sender(sender)
                .content(content)
                .build();

        return messageRepository.save(message);
    }

    /**
     * 채팅방의 모든 메시지 조회
     */
    public List<Message> findMessagesByChatRoomId(Long chatRoomId) {
        ChatRoom chatRoom = chatRoomService.findById(chatRoomId);
        return messageRepository.findByChatRoomOrderBySentAtAsc(chatRoom);
    }

    /**
     * 채팅방의 메시지 페이징 조회
     */
    public Page<Message> findMessagesByChatRoomIdWithPaging(Long chatRoomId, Pageable pageable) {
        ChatRoom chatRoom = chatRoomService.findById(chatRoomId);
        return messageRepository.findByChatRoomOrderBySentAtDesc(chatRoom, pageable);
    }

    /**
     * 채팅방의 최근 메시지 조회
     */
    public List<Message> findRecentMessages(Long chatRoomId, int limit) {
        ChatRoom chatRoom = chatRoomService.findById(chatRoomId);
        Pageable pageable = PageRequest.of(0, limit);
        return messageRepository.findByChatRoomOrderBySentAtDesc(chatRoom, pageable);
    }

    /**
     * 특정 사용자가 보낸 메시지 조회
     */
    public List<Message> findMessagesBySenderId(Long senderId) {
        User sender = userService.findById(senderId);
        return messageRepository.findBySenderOrderBySentAtDesc(sender);
    }

    /**
     * 메시지 조회
     */
    public Message findById(Long messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 메시지입니다."));
    }

    /**
     * 메시지 삭제
     */
    @Transactional
    public void deleteMessage(Long messageId) {
        messageRepository.deleteById(messageId);
    }

    /**
     * 채팅방의 모든 메시지 삭제
     */
    @Transactional
    public void deleteAllMessagesByChatRoom(Long chatRoomId) {
        ChatRoom chatRoom = chatRoomService.findById(chatRoomId);
        messageRepository.deleteByChatRoom(chatRoom);
    }
}
