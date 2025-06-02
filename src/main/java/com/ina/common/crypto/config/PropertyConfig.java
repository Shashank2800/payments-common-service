package com.ina.common.crypto.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@ConfigurationProperties(prefix = "ina.property-config")
@Getter
@Setter
public class PropertyConfig {

    private Map<String, String> issuerDetails;
    private Map<String, String> keyType;
    private Map<String, String> certificateSubRequest;
    private Map<String, String> algoToBeUsed;
    private Map<String, String> certTypeAndAssociatedParent;
    private String ivForAEKEncryptionAndDecryption;
    private Map<String,String> dekKeyConfiguration;
    private String keyExpiryInMilliSeconds;
    private Map<String, String> keyExportToolPath;
    private Map<String, String> tr31KeyBlockHeader;
    private PKIConfig pkiConfig = new PKIConfig();
    private CryptoConfig cryptoConfig = new CryptoConfig();
    private TXNConfig txnConfig = new TXNConfig();
    private TMSConfig tmsConfig = new TMSConfig();
    private KSNCounterDetails ksnCounterDetails = new KSNCounterDetails();

    @Getter
    @Setter
    public static class TXNConfig {
        private String baseUrl;
        private String pathToRotateAEKKey;
        private String pathToGetAEKAndDEKKey;
        private String pathToGetAllServerCerts;
        private String pathToGetAllServerCertsWithStatus;
        private String pathToGenerateServerCerts;
        private String pathToGenerateRootCert;
        private String pathToGenerateL4ServerCerts;
        private String pathToViewCertificateInfo;
        private String pathToGenerateSposAuthKey;
    }

    @Getter
    @Setter
    public static class TMSConfig {
        private String baseUrl;
        private String pathToRotateAEKKey;
        private String pathToGetAEKAndDEKKey;
        private String pathToGetAllServerCerts;
        private String pathToGetAllServerCertsWithStatus;
        private String pathToGenerateServerCerts;
        private String pathToGenerateRootCert;
        private String pathToGenerateL4ServerCerts;
        private String pathToViewCertificateInfo;
        private String pathToGenerateSposAuthKey;
    }

    @Getter
    @Setter
    public static class PKIConfig {
        private String baseUrl;
        private String pathToGenerateCert;
        private String pathToSignCert;
    }

    @Getter
    @Setter
    public static class CryptoConfig {
        private String baseUrl;
        private String hsmName;
        private String pathToGenerateTransportKey;
        private String pathToGenerateKey;
        private String pathToGenerateIPEK;
        private String pathToExportTR31Format;
        private String pathToDecryptData;
        private String pathToPinTrans;
        private String pathToEncryptData;
    }

    @Getter
    @Setter
    public static class KSNCounterDetails {
        private String ksnPrefix;
        private String vendorId;
    }
}
