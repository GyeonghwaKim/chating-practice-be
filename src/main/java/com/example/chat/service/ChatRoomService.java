package com.example.chat.service;

import com.example.chat.entity.ChatRoom;
import com.example.chat.entity.ChatRoomMember;
import com.example.chat.entity.User;
import com.example.chat.repository.ChatRoomMemberRepository;
import com.example.chat.repository.ChatRoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatRoomMemberRepository chatRoomMemberRepository;
    private final UserService userService;

    /**
     * 채팅방 생성
     */
    @Transactional
    public ChatRoom createChatRoom(String name, ChatRoom.RoomType roomType) {
        ChatRoom chatRoom = ChatRoom.builder()
                .name(name)
                .roomType(roomType)
                .build();

        return chatRoomRepository.save(chatRoom);
    }

    /**
     * 1:1 채팅방 생성 (두 사용자 간)
     */
    @Transactional
    public ChatRoom createPrivateChatRoom(Long user1Id, Long user2Id) {
        User user1 = userService.findById(user1Id);
        User user2 = userService.findById(user2Id);

        // 채팅방 이름 설정
        String roomName = user1.getNickname() + ", " + user2.getNickname();

        ChatRoom chatRoom = ChatRoom.builder()
                .name(roomName)
                .roomType(ChatRoom.RoomType.PRIVATE)
                .build();

        chatRoom = chatRoomRepository.save(chatRoom);

        // 두 사용자를 채팅방에 추가
        addUserToChatRoom(chatRoom.getId(), user1Id);
        addUserToChatRoom(chatRoom.getId(), user2Id);

        return chatRoom;
    }

    /**
     * 채팅방에 사용자 추가
     */
    @Transactional
    public void addUserToChatRoom(Long chatRoomId, Long userId) {
        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 채팅방입니다."));

        User user = userService.findById(userId);

        // 이미 참여 중인지 확인
        boolean alreadyMember = chatRoomMemberRepository
                .findByChatRoomAndUser(chatRoom, user)
                .isPresent();

        if (alreadyMember) {
            throw new IllegalArgumentException("이미 채팅방에 참여 중입니다.");
        }

        ChatRoomMember member = ChatRoomMember.builder()
                .chatRoom(chatRoom)
                .user(user)
                .build();

        chatRoomMemberRepository.save(member);
    }

    /**
     * 채팅방에서 사용자 제거
     */
    @Transactional
    public void removeUserFromChatRoom(Long chatRoomId, Long userId) {
        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 채팅방입니다."));

        User user = userService.findById(userId);

        ChatRoomMember member = chatRoomMemberRepository.findByChatRoomAndUser(chatRoom, user)
                .orElseThrow(() -> new IllegalArgumentException("채팅방에 참여하지 않은 사용자입니다."));

        chatRoomMemberRepository.delete(member);
    }

    /**
     * 채팅방 조회
     */
    public ChatRoom findById(Long chatRoomId) {
        return chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 채팅방입니다."));
    }

    /**
     * 모든 채팅방 조회
     */
    public List<ChatRoom> findAllChatRooms() {
        return chatRoomRepository.findAll();
    }

    /**
     * 사용자가 참여 중인 채팅방 목록 조회
     */
    public List<ChatRoom> findChatRoomsByUserId(Long userId) {
        User user = userService.findById(userId);

        List<ChatRoomMember> members = chatRoomMemberRepository.findByUser(user);

        return members.stream()
                .map(ChatRoomMember::getChatRoom)
                .collect(Collectors.toList());
    }

    /**
     * 채팅방의 참여자 목록 조회
     */
    public List<User> findChatRoomMembers(Long chatRoomId) {
        ChatRoom chatRoom = findById(chatRoomId);

        List<ChatRoomMember> members = chatRoomMemberRepository.findByChatRoom(chatRoom);

        return members.stream()
                .map(ChatRoomMember::getUser)
                .collect(Collectors.toList());
    }

    /**
     * 채팅방 삭제
     */
    @Transactional
    public void deleteChatRoom(Long chatRoomId) {
        // 먼저 채팅방 멤버 삭제
        ChatRoom chatRoom = findById(chatRoomId);
        chatRoomMemberRepository.deleteByChatRoom(chatRoom);

        // 채팅방 삭제
        chatRoomRepository.deleteById(chatRoomId);
    }
}
