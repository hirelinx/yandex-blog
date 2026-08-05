package ru.hirelinx.blog.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;
import ru.hirelinx.blog.model.Post;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

@Repository
public class SqlLitePostRepository implements PostRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public SqlLitePostRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Post> findByQuery(String query, Long pageNumber, Long pageSize) {
        var criteria = parseQuery(query);
        var titleQuery = criteria.title();
        var tags = criteria.tags();

            StringBuilder sql = new StringBuilder("""
        SELECT p.id,
               p.title,
               p.text,
               p.tags,
               p.likesCount,
               COUNT(c.id) commentsCount
        FROM posts p
        LEFT JOIN comments c ON p.id = c.postId
        WHERE 1 = 1
        """);

            MapSqlParameterSource params = new MapSqlParameterSource();

            if (!titleQuery.isBlank()) {
                sql.append("""
            AND lower(p.title) LIKE '%' || lower(:title) || '%'
            """);
                params.addValue("title", titleQuery);
            }

            for (int i = 0; i < tags.size(); i++) {
                String paramName = "tag" + i;

                sql.append("""
            AND EXISTS (
                SELECT 1
                FROM json_each(p.tags)
                WHERE value = :%s
            )
            """.formatted(paramName));

                params.addValue(paramName, tags.get(i));
            }

            sql.append("""
        GROUP BY p.id, p.title, p.text, p.tags, p.likesCount
        LIMIT :limit OFFSET :offset
        """);

            params.addValue("limit", pageSize);
            params.addValue("offset", (pageNumber - 1) * pageSize);

            return jdbcTemplate.query(
                    sql.toString(),
                    params,
                    (rs, n) -> {
                        Post post = mergeCommonFields(new Post(), rs);
                        post.setCommentsCount(rs.getLong("commentsCount"));
                        return post;
                    });
        }

    @Override
    public Long countByQuery(String query) {
        var criteria = parseQuery(query);

        StringBuilder sql = new StringBuilder("""
        SELECT COUNT(*) count
        FROM posts p
        WHERE 1 = 1
        """);

        MapSqlParameterSource params = new MapSqlParameterSource();

        if (!criteria.title().isBlank()) {
            sql.append("""
            AND lower(p.title) LIKE '%' || lower(:title) || '%'
            """);
            params.addValue("title", criteria.title());
        }

        for (int i = 0; i < criteria.tags().size(); i++) {
            String paramName = "tag" + i;

            sql.append("""
            AND EXISTS (
                SELECT 1
                FROM json_each(p.tags)
                WHERE value = :%s
            )
            """.formatted(paramName));

            params.addValue(paramName, criteria.tags().get(i));
        }

        return jdbcTemplate.queryForObject(
                sql.toString(),
                params,
                Long.class
        );
    }

    @Override
    public Post insert(Post post) {
        SqlParameterSource namedParameters = addParamsFromPost(new MapSqlParameterSource(), post);

        return jdbcTemplate.query("""
        INSERT INTO posts(title, text, tags, likesCount)
        VALUES (:title, :text, :tags, :likesCount)
        RETURNING id, title, text, tags, likesCount
        """, namedParameters,
                (rs, n) -> mergeCommonFields(post, rs)
        ).getFirst();
    }

    @Override
    public Optional<Post> findById(Long id) {
        SqlParameterSource namedParameters = new MapSqlParameterSource()
                .addValue("id", id);

        var res = jdbcTemplate.query("""
        SELECT p.id, p.title, p.text, p.tags, p.likesCount, count(c.id) commentsCount
        FROM posts p
                 LEFT JOIN comments c on p.id = c.postId
        WHERE :id = p.id
        GROUP BY p.id, p.title, p.text, p.tags, p.likesCount
        """,
                namedParameters,  (rs, n) -> {
                    var post = mergeCommonFields(new Post(), rs);
                    post.setCommentsCount(rs.getLong("commentsCount"));
                    return post;
                });

        return res.isEmpty() ? Optional.empty() : Optional.of(res.getFirst());
    }

    @Override
    public Post save(Post post) {
        SqlParameterSource namedParameters = addParamsFromPost(new MapSqlParameterSource(), post)
                .addValue("id", post.getId());

        var res = jdbcTemplate.query("""
        UPDATE posts
        SET title = :title, text = :text, tags = :tags, likesCount = :likesCount
        WHERE id = :id
        RETURNING id, title, text, tags, likesCount
        """, namedParameters,  (rs, n) -> mergeCommonFields(post, rs));

        return res.getFirst();
    }

    @Override
    public void deleteById(Long id) {
        SqlParameterSource namedParameters = new MapSqlParameterSource().addValue("id", id);

        jdbcTemplate.update("""
        DELETE FROM posts
        WHERE id = :id
        """, namedParameters);
    }

    public MapSqlParameterSource addParamsFromPost(MapSqlParameterSource parameterSource, Post post) {
        return parameterSource
                .addValue("title", post.getTitle())
                .addValue("text", post.getText())
                .addValue("tags",
                        !post.getTags().isEmpty()? "[\"" + String.join("\", \"",post.getTags()) + "\"]" : "[]")
                .addValue("likesCount", post.getLikesCount());
    }

    protected Post mergeCommonFields(Post post, java.sql.ResultSet rs) throws SQLException {
        post.setId(rs.getLong("id"));
        post.setTitle(rs.getString("title"));
        post.setText(rs.getString("text"));
        post.setLikesCount(rs.getLong("likesCount"));
        var tagsParts = rs.getString("tags").split("\"");
        var tags = IntStream.range(1, tagsParts.length)
                .filter(i -> i % 2 == 1)
                .mapToObj(it -> tagsParts[it])
                .toList();
        post.setTags(new ArrayList<>(tags));
        return post;
    }

    private record SearchCriteria(String title, List<String> tags) {}

    private SearchCriteria parseQuery(String query) {
        List<String> titleWords = new ArrayList<>();
        List<String> tags = new ArrayList<>();

        for (String part : query.split("\\s+")) {
            if (part.isBlank()) {
                continue;
            }

            if (part.startsWith("#")) {
                String tag = part.substring(1).trim();
                if (!tag.isBlank()) {
                    tags.add(tag);
                }
            } else {
                titleWords.add(part);
            }
        }

        String titleQuery = String.join(" ", titleWords);

        return new SearchCriteria(titleQuery, tags);
    }
}
