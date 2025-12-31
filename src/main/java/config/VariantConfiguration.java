package config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration conditionnelle pour activer/désactiver les variantes
 * 
 * Utilisation:
 * - Variante A (Jersey): spring.profiles.active=variant-a
 * - Variante C (@RestController): spring.profiles.active=variant-c (ou par défaut)
 * - Variante D (Spring Data REST): spring.profiles.active=variant-d
 */
@Configuration
public class VariantConfiguration {
    
    // Les variantes peuvent coexister sur différents chemins
    // Pour isoler complètement, utiliser des profils Spring
}

