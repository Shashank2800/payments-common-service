package com.ina.common.crypto.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "server_keys")
public class ServerKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "cert_issuer", nullable = false)
    private String certIssuer;

    @Column(name = "cert_issuer_id", nullable = false)
    private String certIssuerId;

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

    @CreationTimestamp
    @Column(name = "entry_date", nullable = false)
    private Timestamp entryDate;

    @Column(name = "update_by")
    private String updateBy;

    @UpdateTimestamp
    @Column(name = "updated_date")
    private Timestamp updatedDate;
}