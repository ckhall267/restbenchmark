package config;

import jersey.CategoryJerseyResource;
import jersey.ItemJerseyResource;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.stereotype.Component;

@Component
public class JerseyConfig extends ResourceConfig {
    
    public JerseyConfig() {
        register(CategoryJerseyResource.class);
        register(ItemJerseyResource.class);
    }
}

