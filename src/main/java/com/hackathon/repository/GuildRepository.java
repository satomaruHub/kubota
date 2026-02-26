package com.hackathon.repository;

import com.hackathon.domain.Guild;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * ギルドエンティティのリポジトリ。
 */
public interface GuildRepository extends JpaRepository<Guild, Long> {

    /**
     * ギルド名でギルドを検索する。
     *
     * @param name ギルド名
     * @return 該当ギルド（存在しない場合は空）
     */
    Optional<Guild> findByName(String name);

    /**
     * 指定したギルド名が既に使用されているかどうかを返す。
     *
     * @param name ギルド名
     * @return 使用済みの場合 true
     */
    boolean existsByName(String name);

    /**
     * 名前の部分一致（大文字小文字無視）でギルドを検索し、名前順で返す。
     *
     * @param name 検索文字列
     * @return 該当ギルドのリスト
     */
    List<Guild> findByNameContainingIgnoreCaseOrderByName(String name);
}
