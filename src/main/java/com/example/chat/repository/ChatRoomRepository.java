package com.example.chat.repository;

import com.example.chat.entity.ChatRoom;
import com.example.chat.entity.ChatRoom.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

    Optional<ChatRoom> findByName(String name);

    List<ChatRoom> findByRoomType(RoomType roomType);

    boolean existsByName(String name);
}
