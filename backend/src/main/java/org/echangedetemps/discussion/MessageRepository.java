package org.echangedetemps.discussion;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@ApplicationScoped
public class MessageRepository implements PanacheRepository<Message> {

    /** All the messages of a discussion, oldest first. */
    public List<Message> findByDiscussion(Discussion discussion) {
        return find("""
                select m from Message m
                join fetch m.author
                where m.discussion = ?1
                order by m.sentAt asc, m.id asc
                """, discussion).list();
    }

    /**
     * The last message of each discussion, in one query (for the discussion list).
     * Key: discussion id. If two messages have the same time, the newest id wins.
     */
    public Map<Long, Message> findLastMessages(List<Long> discussionIds) {
        if (discussionIds.isEmpty()) {
            return Map.of();
        }
        return find("""
                select m from Message m
                join fetch m.author
                where m.discussion.id in ?1
                  and m.sentAt = (select max(m2.sentAt) from Message m2 where m2.discussion = m.discussion)
                """, discussionIds).list().stream()
                .collect(Collectors.toMap(
                        m -> m.getDiscussion().getId(),
                        Function.identity(),
                        (a, b) -> a.getId() > b.getId() ? a : b));
    }
}
