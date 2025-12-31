# Templates pour les Tableaux T0-T7

## T0 — Configuration matérielle & logicielle

| Élément | Valeur |
|---------|--------|
| Machine (CPU, cœurs, RAM) | _À remplir_ |
| OS / Kernel | _À remplir_ |
| Java version | Java 17 (OpenJDK/Oracle JDK) |
| Docker/Compose versions | _Si utilisé_ |
| PostgreSQL version | _À remplir_ |
| JMeter version | _À remplir_ |
| Prometheus version | _À remplir_ |
| Grafana version | _À remplir_ |
| InfluxDB version | _À remplir_ |
| JVM flags (Xms/Xmx, GC) | _Ex: -Xms512m -Xmx2g -XX:+UseG1GC_ |
| HikariCP (min/max/timeout) | minIdle=10, maxPoolSize=20, connectionTimeout=30000 |

---

## T1 — Scénarios

| Scénario | Mix | Threads (paliers) | Ramp-up | Durée/palier | Payload |
|----------|-----|-------------------|---------|--------------|---------|
| READ-heavy (relation) | 50% items list, 20% items by category, 20% cat -> items, 10% cat list | 50 → 100 → 200 | 60s | 10 min | - |
| JOIN-filter | 70% items?categoryId, 30% item id | 60 → 120 | 60s | 8 min | - |
| MIXED (2 entités) | GET/POST/PUT/DELETE sur items + categories | 50 → 100 | 60s | 10 min | 1 KB |
| HEAVY-body | POST/PUT items 5 KB | 30 → 60 | 60s | 8 min | 5 KB |

---

## T2 — Résultats JMeter (par scénario et variante)

| Scénario | Mesure | A : Jersey | C : @RestController | D : Spring Data REST |
|----------|--------|------------|---------------------|----------------------|
| READ-heavy | RPS | | | |
| READ-heavy | p50 (ms) | | | |
| READ-heavy | p95 (ms) | | | |
| READ-heavy | p99 (ms) | | | |
| READ-heavy | Err % | | | |
| JOIN-filter | RPS | | | |
| JOIN-filter | p50 (ms) | | | |
| JOIN-filter | p95 (ms) | | | |
| JOIN-filter | p99 (ms) | | | |
| JOIN-filter | Err % | | | |
| MIXED (2 entités) | RPS | | | |
| MIXED (2 entités) | p50 (ms) | | | |
| MIXED (2 entités) | p95 (ms) | | | |
| MIXED (2 entités) | p99 (ms) | | | |
| MIXED (2 entités) | Err % | | | |
| HEAVY-body | RPS | | | |
| HEAVY-body | p50 (ms) | | | |
| HEAVY-body | p95 (ms) | | | |
| HEAVY-body | p99 (ms) | | | |
| HEAVY-body | Err % | | | |

---

## T3 — Ressources JVM (Prometheus)

| Variante | CPU proc. (%) moy/pic | Heap (Mo) moy/pic | GC time (ms/s) moy/pic | Threads actifs moy/pic | Hikari (actifs/max) |
|----------|----------------------|-------------------|------------------------|------------------------|---------------------|
| A : Jersey | | | | | |
| C : @RestController | | | | | |
| D : Spring Data REST | | | | | |

---

## T4 — Détails par endpoint (scénario JOIN-filter)

| Endpoint | Variante | RPS | p95 (ms) | Err % | Observations (JOIN, N+1, projection) |
|----------|----------|-----|----------|-------|--------------------------------------|
| GET /items?categoryId= | A : Jersey | | | | |
| GET /items?categoryId= | C : @RestController | | | | |
| GET /items?categoryId= | D : Spring Data REST | | | | |
| GET /categories/{id}/items | A : Jersey | | | | |
| GET /categories/{id}/items | C : @RestController | | | | |
| GET /categories/{id}/items | D : Spring Data REST | | | | |

---

## T5 — Détails par endpoint (scénario MIXED)

| Endpoint | Variante | RPS | p95 (ms) | Err % | Observations |
|----------|----------|-----|----------|-------|--------------|
| GET /items | A : Jersey | | | | |
| GET /items | C : @RestController | | | | |
| GET /items | D : Spring Data REST | | | | |
| POST /items | A : Jersey | | | | |
| POST /items | C : @RestController | | | | |
| POST /items | D : Spring Data REST | | | | |
| PUT /items/{id} | A : Jersey | | | | |
| PUT /items/{id} | C : @RestController | | | | |
| PUT /items/{id} | D : Spring Data REST | | | | |
| DELETE /items/{id} | A : Jersey | | | | |
| DELETE /items/{id} | C : @RestController | | | | |
| DELETE /items/{id} | D : Spring Data REST | | | | |
| GET /categories | A : Jersey | | | | |
| GET /categories | C : @RestController | | | | |
| GET /categories | D : Spring Data REST | | | | |
| POST /categories | A : Jersey | | | | |
| POST /categories | C : @RestController | | | | |
| POST /categories | D : Spring Data REST | | | | |

---

## T6 — Incidents / erreurs

| Run | Variante | Type d'erreur (HTTP/DB/timeout) | % | Cause probable | Action corrective |
|-----|----------|--------------------------------|-----|----------------|-------------------|
| | | | | | |
| | | | | | |

---

## T7 — Synthèse & conclusion

| Critère | Meilleure variante | Écart (justifier) | Commentaires |
|---------|-------------------|-------------------|--------------|
| Débit global (RPS) | | | |
| Latence p95 | | | |
| Stabilité (erreurs) | | | |
| Empreinte CPU/RAM | | | |
| Facilité d'exposition relationnelle | | | |

---

## Instructions pour remplir les tableaux

1. **T0** : Remplir avant de commencer les tests
2. **T1** : Vérifier que les scénarios JMeter correspondent
3. **T2** : Extraire depuis les rapports JMeter ou InfluxDB
4. **T3** : Extraire depuis Prometheus/Grafana
5. **T4-T5** : Analyser les résultats par endpoint
6. **T6** : Documenter pendant les tests
7. **T7** : Remplir après analyse complète

## Formats recommandés

- **Excel/CSV** : Pour faciliter les calculs et graphiques
- **Markdown** : Pour la documentation
- **Grafana** : Pour la visualisation en temps réel



