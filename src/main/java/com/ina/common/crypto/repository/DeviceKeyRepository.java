package com.ina.common.crypto.repository;

import com.ina.common.crypto.entity.DeviceKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DeviceKeyRepository extends JpaRepository<DeviceKey, Long> {

    @Query("SELECT dk.keyContent FROM DeviceKey dk WHERE dk.keyType = :keyType  AND dk.keyAlias = :keyAlias AND dk.deviceId = :deviceId")
    String fetchKeyContentByKeyTypeAndKeyAliasAndDeviceId(@Param("keyType") String keyType, @Param("keyAlias") String keyAlias, @Param("deviceId") String deviceId);


    DeviceKey findByKeyTypeAndKeyAliasAndDeviceId(@Param("keyType") String keyType, @Param("keyAlias") String keyAlias, @Param("deviceId") String deviceId);

}
