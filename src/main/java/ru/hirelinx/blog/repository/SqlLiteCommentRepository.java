package ru.hirelinx.blog.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;
import ru.hirelinx.blog.model.Comment;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class SqlLiteCommentRepository implements CommentRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public SqlLiteCommentRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @Override
    public List<Comment> findByPostId(Long postId) {
        SqlParameterSource namedParameters = new MapSqlParameterSource()
                .addValue("postId", postId);
        return jdbcTemplate.query("""
                SELECT c.id, c.text, c.postId
                FROM comments c
                WHERE c.postId = :postId
                """
                , namedParameters,   (rs, n) -> mergeCommonFields(new Comment(), rs));
    }

    @Override
    public Optional<Comment> findById(Long id) {
        SqlParameterSource namedParameters = new MapSqlParameterSource()
                .addValue("id", id);
        var res = jdbcTemplate.query("""
                SELECT c.id, c.text, c.postId
                FROM comments c
                WHERE c.id = :id
                """
                , namedParameters,   (rs, n) -> mergeCommonFields(new Comment(), rs));

        return res.isEmpty() ? Optional.empty() : Optional.of(res.getFirst());
    }

    @Override
    public Comment insert(Comment comment) {
        SqlParameterSource namedParameters = new MapSqlParameterSource()
                .addValue("postId", comment.getPostId())
                .addValue("text", comment.getText());

        var res = jdbcTemplate.query("""
                INSERT INTO comments(postId, text)
                VALUES (:postId, :text)
                RETURNING id, postId, text
                """
                , namedParameters, (rs, n) -> mergeCommonFields(comment, rs));
        return res.getFirst();
    }

    @Override
    public Comment save(Comment comment) {
        SqlParameterSource namedParameters = new MapSqlParameterSource()
                .addValue("id", comment.getId())
                .addValue("postId", comment.getPostId())
                .addValue("text", comment.getText());

        var res = jdbcTemplate.query("""
                UPDATE comments
                SET postId = :postId AND id = :id AND text = :text
                WHERE id = :id
                RETURNING id, postId, text
                """
                , namedParameters, (rs, n) -> mergeCommonFields(comment, rs));

        return res.getFirst();
    }

    @Override
    public void deleteByIdAndPostId(Long id, Long postId) {
        SqlParameterSource namedParameters = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("postId", postId);
        jdbcTemplate.update("""
                DELETE FROM comments
                WHERE postId = :postId AND id = :id
                """
                , namedParameters);
    }

    protected Comment mergeCommonFields(Comment comment, java.sql.ResultSet rs) throws SQLException {
        comment.setId(rs.getLong("id"));
        comment.setText(rs.getString("text"));
        comment.setPostId(rs.getLong("postId"));
        return comment;
    }
}
