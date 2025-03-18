package com.ina.common.crypto.entity;

import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "device_keys")
public class DeviceKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "key_id")
    private Long keyId;

    @Column(name = "device_id", nullable = false)
    private String deviceId;

    @Column(name = "key_type", nullable = false)
    private String keyType;

    @Column(name = "key_alias", nullable = false)
    private String keyAlias;

    @Lob
    @Column(name = "key_content", nullable = false)
    private String keyContent;

    @Column(name = "key_expiry", nullable = false)
    private Timestamp keyExpiry;

    @Column(name = "entered_by", nullable = false)
    private String enteredBy;

    @Column(name = "entry_date", nullable = false)
    private Timestamp entryDate;

    @Column(name = "update_by")
    private String updateBy;

    @Column(name = "updated_date")
    private Timestamp updatedDate;

}
