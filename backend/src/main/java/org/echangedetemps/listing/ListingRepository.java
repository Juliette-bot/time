package org.echangedetemps.listing;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.echangedetemps.user.User;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@ApplicationScoped
public class ListingRepository implements PanacheRepository<Listing> {

    /**
     * Typo- and accent-tolerant search (pg_trgm + unaccent, see V3 migration).
     * word_similarity: how well the search matches the closest part of the text,
     * so "cour de guitard" finds "Cours de guitare". "<%" keeps the rows above
     * the pg_trgm threshold (0.6 by default) and can use the GIN indexes.
     * Only ACTIVE listings, best match first.
     */
    private static final String SEARCH_SQL = """
            SELECT l.id
            FROM listing l
            WHERE l.status = 'active'
              AND (immutable_unaccent(:q) <% immutable_unaccent(l.title)
                   OR immutable_unaccent(:q) <% immutable_unaccent(l.description))
            ORDER BY GREATEST(
                         word_similarity(immutable_unaccent(:q), immutable_unaccent(l.title)),
                         word_similarity(immutable_unaccent(:q), immutable_unaccent(l.description))
                     ) DESC,
                     l.created_at DESC
            LIMIT 50
            """;

    /**
     * Active listings, newest first.
     * "join fetch" loads the author in the same SQL query,
     * instead of one extra query per listing (the "N+1" problem).
     */
    public List<Listing> findActive() {
        return find("""
                select l from Listing l
                join fetch l.author
                where l.status = ?1
                order by l.createdAt desc
                """, ListingStatus.ACTIVE).list();
    }

    /** Listings waiting for moderation, oldest first (first come, first served). */
    public List<Listing> findPending() {
        return find("""
                select l from Listing l
                join fetch l.author
                where l.status = ?1
                order by l.createdAt asc
                """, ListingStatus.PENDING).list();
    }

    /** All the listings of one author, whatever their status, newest first. */
    public List<Listing> findByAuthor(User author) {
        return find("""
                select l from Listing l
                join fetch l.author
                where l.author = ?1
                order by l.createdAt desc
                """, author).list();
    }

    public Optional<Listing> findByIdWithAuthor(Long id) {
        return find("""
                select l from Listing l
                join fetch l.author
                where l.id = ?1
                """, id).firstResultOptional();
    }

    /**
     * Two queries instead of one per listing:
     * 1. native SQL (PostgreSQL only) finds the ids, already sorted by relevance;
     * 2. JPQL loads those listings with their author ("join fetch", no N+1).
     * The second query does not keep the order, so we sort again in Java.
     */
    public List<Listing> search(String query) {
        @SuppressWarnings("unchecked")
        List<Number> rows = getEntityManager()
                .createNativeQuery(SEARCH_SQL)
                .setParameter("q", query)
                .getResultList();
        if (rows.isEmpty()) {
            return List.of();
        }
        List<Long> ids = rows.stream().map(Number::longValue).toList();

        Map<Long, Listing> byId = find("""
                select l from Listing l
                join fetch l.author
                where l.id in ?1
                """, ids).list().stream()
                .collect(Collectors.toMap(Listing::getId, Function.identity()));

        return ids.stream().map(byId::get).filter(Objects::nonNull).toList();
    }
}
