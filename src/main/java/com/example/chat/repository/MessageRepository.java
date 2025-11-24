package com.example.chat.repository;

import com.example.chat.entity.ChatRoom;
import com.example.chat.entity.Message;
import com.example.chat.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByChatRoom(ChatRoom chatRoom);

    List<Message> findByChatRoomOrderBySentAtAsc(ChatRoom chatRoom);

    Page<Message> findByChatRoomOrderBySentAtDesc(ChatRoom chatRoom, Pageable pageable);

    List<Message> findByChatRoomOrderBySentAtDesc(ChatRoom chatRoom, Pageable pageable);

    List<Message> findBySender(User sender);

    List<Message> findBySenderOrderBySentAtDesc(User sender);

    List<Message> findByChatRoomAndSentAtAfter(ChatRoom chatRoom, LocalDateTime sentAt);

    void deleteByChatRoom(ChatRoom chatRoom);
}
