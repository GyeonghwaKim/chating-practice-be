package com.example.chat.repository;

import com.example.chat.entity.ChatRoom;
import com.example.chat.entity.ChatRoomMember;
import com.example.chat.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRoomMemberRepository extends JpaRepository<ChatRoomMember, Long> {

    List<ChatRoomMember> findByChatRoom(ChatRoom chatRoom);

    List<ChatRoomMember> findByUser(User user);

    Optional<ChatRoomMember> findByChatRoomAndUser(ChatRoom chatRoom, User user);

    boolean existsByChatRoomAndUser(ChatRoom chatRoom, User user);

    void deleteByChatRoomAndUser(ChatRoom chatRoom, User user);

    void deleteByChatRoom(ChatRoom chatRoom);
}
