package com.bensystems.transaction_alert_system.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for ModelMapper bean.
 * 
 * ModelMapper is used for mapping between entities and DTOs.
 * This centralized configuration ensures consistent mapping behavior across the
 * application.
 */
@Configuration
public class ModelMapperConfig {

    /**
     * Create and configure ModelMapper bean.
     * 
     * The mapper is configured with:
     * - Skip null values: true (null fields in source won't overwrite target)
     * - Ambiguity ignored: true (handles complex type mappings)
     * 
     * TODO: Add custom type mappings if entity<->DTO conversions require special
     * logic:
     * modelMapper.typeMap(Transaction.class, TransactionDTO.class)
     * .addMapping(src -> src.getAccount().getNumber(),
     * TransactionDTO::setAccountNumber)
     * .addMapping(src -> src.getCreatedAt().toString(),
     * TransactionDTO::setCreatedAt);
     * 
     * @return Configured ModelMapper instance
     */
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration()
                .setSkipNullEnabled(true)
                .setAmbiguityIgnored(true);

        // TODO: Add custom type mappings here as needed during implementation

        return mapper;
    }
}
