package com.placement.dsa.repository;

import com.placement.dsa.entity.AiChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiChatMessageRepository extends JpaRepository<AiChatMessage, Long> {
    List<AiChatMessage> findByConversationIdOrderByCreatedAtAscIdAsc(Long conversationId);
    Optional<AiChatMessage> findByIdAndConversationId(Long id, Long conversationId);
    int countByConversationId(Long conversationId);

    @Query("SELECT m.conversation.id, COUNT(m) FROM AiChatMessage m " +
           "WHERE m.conversation.user.id = :userId GROUP BY m.conversation.id")
    List<Object[]> countMessagesByConversationForUser(@Param("userId") Long userId);
    void deleteByConversationId(Long conversationId);

    @Modifying
    @Query("delete from AiChatMessage m where m.conversation.id = :conversationId and m.id >= :fromId")
    void deleteFromMessageId(@Param("conversationId") Long conversationId, @Param("fromId") Long fromId);
}
