package com.ina.common.crypto.repository;

import com.ina.common.crypto.entity.ServerKey;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServerKeyRepository extends JpaRepository<ServerKey, Long> {

    @Query("SELECT sk.keyContent FROM ServerKey sk WHERE sk.keyType = :keyType  AND sk.keyAlias = :keyAlias")
    String fetchKeyContentByKeyTypeAndKeyAlias(@Param("keyType") String keyType, @Param("keyAlias") String keyAlias);

    @Query("SELECT sk.keyContent FROM ServerKey sk WHERE sk.certIssuerId = :certIssuerId AND sk.keyType = :keyType  AND sk.keyAlias = :keyAlias")
    String fetchKeyContentByCertIssuerIdAndKeyTypeAndKeyAlias(@Param("certIssuerId") String certIssuerId, @Param("keyType") String keyType, @Param("keyAlias") String keyAlias);

    List<ServerKey> findByKeyType(@Param("keyType") String keyType);

    ServerKey findByKeyTypeAndKeyAlias(String keyType, String keyAlias);

    boolean existsByKeyTypeAndKeyAlias(String keyType, String keyAlias);

    boolean existsByCertIssuerIdAndKeyAlias(String certIssuerId, String keyAlias);

    @Transactional
    void deleteByKeyTypeAndKeyAlias(String keyType, String keyAlias);

    @Transactional
    void deleteByCertIssuerIdAndKeyAlias(String certIssuerId, String keyAlias);
}
