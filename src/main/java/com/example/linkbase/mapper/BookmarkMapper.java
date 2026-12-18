package com.example.linkbase.mapper;

import com.example.linkbase.model.Bookmark;
import org.apache.ibatis.annotations.*;

import java.util.List;


@Mapper
public interface BookmarkMapper {

    @Insert("""
            INSERT INTO bookmarks (
                user_id,
                category_id,
                url,
                title,
                description,
                memo,
                is_favorite,
                is_read,
                created_at,
                updated_at
            )
            VALUES (
                #{userId},
                #{categoryId},
                #{url},
                #{title},
                #{description},
                #{memo},
                #{isFavorite},
                #{isRead},
                CURRENT_TIMESTAMP,
                CURRENT_TIMESTAMP
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id",
            keyColumn = "id")
    int insert(Bookmark bookmark);

    @Select("""
            SELECT *
            FROM bookmarks
            WHERE user_id = #{userId}
            ORDER BY created_at DESC, id DESC
            """)
    List<Bookmark> findAll(Long userId);


    @Select("""
            SELECT *
            FROM bookmarks
            WHERE id = #{id}
            AND user_id = #{userId}
            """)
    Bookmark findById(@Param("id") Long id,
                      @Param("userId") Long userId);

    @Update("""
        UPDATE bookmarks
        SET url = COALESCE(#{url,jdbcType=VARCHAR}, url),
            title = COALESCE(#{title,jdbcType=VARCHAR}, title),
            description = COALESCE(#{description,jdbcType=VARCHAR}, description),
            memo = COALESCE(#{memo,jdbcType=VARCHAR}, memo),
            updated_at = CURRENT_TIMESTAMP
        WHERE id = #{id}
          AND user_id = #{userId}
        """)
    int update(
            @Param("id") Long id,
            @Param("userId") Long userId,
            @Param("url") String url,
            @Param("title") String title,
            @Param("description") String description,
            @Param("memo") String memo
    );


    @Delete("""
            DELETE FROM bookmarks
            WHERE id = #{id}
              AND user_id = #{userId}
            """)
    int delete(
            @Param("id") Long id,
            @Param("userId") Long userId
    );
}