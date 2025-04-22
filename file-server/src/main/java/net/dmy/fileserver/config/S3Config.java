package net.dmy.fileserver.config;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * AWS S3配置类
 */
@Configuration
@Data
@ConfigurationProperties(prefix = "aws.s3")
public class S3Config {
    
    /**
     * 访问密钥
     */
    private String accessKey;
    
    /**
     * 秘密密钥
     */
    private String secretKey;
    
    /**
     * 区域
     */
    private String region;
    
    /**
     * 存储桶名称
     */
    private String bucketName;
    
    /**
     * 端点URL（对于非AWS的S3兼容存储）
     */
    private String endpointUrl;

    /**
     * 创建S3客户端
     */
    @Bean
    public AmazonS3 amazonS3Client() {
        AWSCredentials credentials = new BasicAWSCredentials(accessKey, secretKey);
        
        ClientConfiguration clientConfig = new ClientConfiguration();
        clientConfig.setConnectionTimeout(30000);
        clientConfig.setRequestTimeout(30000);
        
        AmazonS3ClientBuilder builder = AmazonS3ClientBuilder
                .standard()
                .withCredentials(new AWSStaticCredentialsProvider(credentials))
                .withClientConfiguration(clientConfig);
                
        // 使用第三方S3兼容存储时的配置方式
        if (StringUtils.hasText(endpointUrl)) {
            // 只设置EndpointConfiguration，不单独设置Region
            builder.withEndpointConfiguration(
                new AwsClientBuilder.EndpointConfiguration(endpointUrl, region)
            );
            // 启用路径样式访问
            builder.withPathStyleAccessEnabled(true);
        } else {
            // 使用AWS官方S3时只设置Region
            if (StringUtils.hasText(region)) {
                builder.withRegion(region);
            }
        }
        
        return builder.build();
    }
} 