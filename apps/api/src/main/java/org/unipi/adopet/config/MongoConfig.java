package org.unipi.adopet.config;

import com.mongodb.ReadConcern;
import com.mongodb.ReadPreference;
import com.mongodb.TransactionOptions;
import com.mongodb.WriteConcern;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableConfigurationProperties(MongoReadProperties.class)
@EnableMongoRepositories(basePackages = "org.unipi.adopet.repository.mongodb")
public class MongoConfig {

    /**
     * Makes @Transactional mean "MongoDB transaction", with majority read and write concern.
     * MongoDB allows only primary reads in a transaction, so the connection string's read preference is overridden.
     */
    @Bean
    @Primary
    public MongoTransactionManager transactionManager(MongoDatabaseFactory factory) {
        TransactionOptions options = TransactionOptions.builder()
                .readConcern(ReadConcern.MAJORITY)
                .writeConcern(WriteConcern.MAJORITY)
                .readPreference(ReadPreference.primary())
                .build();
        return new MongoTransactionManager(factory, options);
    }

    /** The normal template: reads and writes follow the connection string. */
    @Bean
    @Primary
    public MongoTemplate mongoTemplate(MongoDatabaseFactory factory, MongoConverter converter) {
        return new MongoTemplate(factory, converter);
    }

    /** For analytics only: reads from a secondary by default (adopet.mongodb.analytics-read-preference). */
    @Bean
    public MongoTemplate analyticsMongoTemplate(MongoDatabaseFactory factory, MongoConverter converter,
                                                MongoReadProperties readProperties) {
        MongoTemplate template = new MongoTemplate(factory, converter);
        template.setReadPreference(readProperties.analytics());
        return template;
    }
}
