package config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import model.Category;
import model.Item;

@Configuration
public class SpringDataRestConfig implements RepositoryRestConfigurer {
    
    @Override
    public void configureRepositoryRestConfiguration(RepositoryRestConfiguration config, CorsRegistry cors) {
        // Expose IDs in JSON responses
        config.exposeIdsFor(Category.class, Item.class);
        
        // Set default page size
        config.setDefaultPageSize(50);
        config.setMaxPageSize(1000);
        
        // Base path is already set in application.properties
    }
}

