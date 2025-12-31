# Configuration JMeter pour les Benchmarks REST

## Structure des fichiers

```
jmeter/
├── csv/                          # Fichiers CSV de données
│   ├── category_ids.csv
│   ├── item_ids.csv
│   ├── category_item_pairs.csv
│   ├── payloads_light_1kb.csv
│   ├── payloads_heavy_5kb.csv
│   └── payloads_categories.csv
├── scenarios/                    # Fichiers .jmx
│   ├── scenario-1-read-heavy.jmx
│   ├── scenario-2-join-filter.jmx
│   ├── scenario-3-mixed.jmx
│   └── scenario-4-heavy-body.jmx
└── README.md
```

## Génération des fichiers CSV

Exécuter le script Python :
```bash
python scripts/generate_csv_data.py
```

Ou utiliser un script Java/Bash équivalent.

## Configuration InfluxDB

### 1. Créer le bucket dans InfluxDB
```bash
influx bucket create --name jmeter --org perf
```

### 2. Créer un token
```bash
influx auth create --org perf --all-access
```

### 3. Configurer le Backend Listener dans JMeter

Dans chaque fichier .jmx, ajouter un **Backend Listener** avec :
- **Backend Listener implementation** : `InfluxDBBackendListenerClient`
- **InfluxDB URL** : `http://localhost:8086`
- **InfluxDB Database** : `jmeter`
- **InfluxDB Organization** : `perf`
- **InfluxDB Token** : `[votre_token]`
- **Measurement** : `jmeter`

## Configuration des scénarios

### Scénario 1 : READ-heavy

**Thread Group :**
- Threads : 50 → 100 → 200 (utiliser Ultimate Thread Group)
- Ramp-up : 60s
- Durée/palier : 10 min

**Mix de requêtes :**
- 50% : `GET /items?page=0&size=50`
- 20% : `GET /items?categoryId=${categoryId}&page=0&size=50`
- 20% : `GET /categories/${categoryId}/items?page=0&size=50`
- 10% : `GET /categories?page=0&size=50`

**CSV Data Set Config :**
- Filename : `category_ids.csv`
- Variable Names : `categoryId`

### Scénario 2 : JOIN-filter

**Thread Group :**
- Threads : 60 → 120
- Ramp-up : 60s
- Durée/palier : 8 min

**Mix de requêtes :**
- 70% : `GET /items?categoryId=${categoryId}&page=0&size=50`
- 30% : `GET /items/${itemId}`

**CSV Data Set Config :**
- Filename : `category_item_pairs.csv`
- Variable Names : `categoryId,itemId`

### Scénario 3 : MIXED

**Thread Group :**
- Threads : 50 → 100
- Ramp-up : 60s
- Durée/palier : 10 min

**Mix de requêtes :**
- 40% : `GET /items?page=${page}&size=50`
- 20% : `POST /items` (body depuis `payloads_light_1kb.csv`)
- 10% : `PUT /items/${itemId}` (body depuis `payloads_light_1kb.csv`)
- 10% : `DELETE /items/${itemId}`
- 10% : `POST /categories` (body depuis `payloads_categories.csv`)
- 10% : `PUT /categories/${categoryId}` (body depuis `payloads_categories.csv`)

### Scénario 4 : HEAVY-body

**Thread Group :**
- Threads : 30 → 60
- Ramp-up : 60s
- Durée/palier : 8 min

**Mix de requêtes :**
- 50% : `POST /items` (body depuis `payloads_heavy_5kb.csv`)
- 50% : `PUT /items/${itemId}` (body depuis `payloads_heavy_5kb.csv`)

## Bonnes pratiques

1. **Désactiver les listeners lourds** pendant les runs :
   - View Results Tree
   - View Results in Table
   - Garder uniquement : Summary Report, Backend Listener

2. **HTTP Request Defaults** :
   - Server Name : `localhost`
   - Port : `8080`
   - Implementation : `HTTP/1.1`
   - Timeout : 30s

3. **Assertions** :
   - Response Code : 200, 201, 204 (selon l'endpoint)
   - Response Time : < 5000ms (pour détecter les timeouts)

4. **Variables utilisateur** :
   - `base_url_variant_a` : `http://localhost:8080/jersey`
   - `base_url_variant_c` : `http://localhost:8080`
   - `base_url_variant_d` : `http://localhost:8080/api`

## Exécution

```bash
# Exécuter un scénario
jmeter -n -t scenarios/scenario-1-read-heavy.jmx \
  -l results/scenario-1-variant-c.jtl \
  -e -o results/scenario-1-variant-c-report \
  -Jbase_url=http://localhost:8080
```

## Résultats

Les résultats seront disponibles :
- Dans InfluxDB (métriques en temps réel)
- Dans les fichiers .jtl (pour analyse détaillée)
- Dans les rapports HTML générés



