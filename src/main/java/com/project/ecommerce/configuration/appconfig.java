package com.project.ecommerce.configuration;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class appconfig {
    @Bean
    public ModelMapper modelmapper(){
        return new ModelMapper();
    }
}
