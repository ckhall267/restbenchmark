# Configuration du Monitoring

## Prometheus

### Installation
```bash
# Télécharger depuis https://prometheus.io/download/
# Ou via Docker
docker run -d -p 9090:9090 prom/prometheus
```

### Configuration (prometheus.yml)
```yaml
global:
  scrape_interval: 15s

scrape_configs:
  - job_name: 'restbenchmark'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['localhost:8080']
  
  - job_name: 'jmx-exporter'
    static_configs:
      - targets: ['localhost:8081']
```

### Démarrer Prometheus
```bash
prometheus --config.file=prometheus.yml
```

Accès : http://localhost:9090

## InfluxDB v2

### Installation
```bash
# Télécharger depuis https://www.influxdata.com/downloads/
# Ou via Docker
docker run -d -p 8086:8086 influxdb:2.7
```

### Configuration initiale
1. Accéder à http://localhost:8086
2. Créer une organisation : `perf`
3. Créer un bucket : `jmeter`
4. Créer un token avec accès complet

### Configuration JMeter
Dans le Backend Listener de JMeter :
- InfluxDB URL : `http://localhost:8086`
- Organization : `perf`
- Bucket : `jmeter`
- Token : `[votre_token]`

## Grafana

### Installation
```bash
# Télécharger depuis https://grafana.com/grafana/download
# Ou via Docker
docker run -d -p 3000:3000 grafana/grafana
```

### Configuration

1. **Ajouter Prometheus comme source de données**
   - URL : `http://localhost:9090`
   - Access : Server (default)

2. **Ajouter InfluxDB comme source de données**
   - URL : `http://localhost:8086`
   - Organization : `perf`
   - Bucket : `jmeter`
   - Token : `[votre_token]`

3. **Importer les dashboards**
   - Dashboard JVM : `monitoring/dashboards/jvm-dashboard.json`
   - Dashboard JMeter : `monitoring/dashboards/jmeter-dashboard.json`

### Dashboards

#### Dashboard JVM
Métriques à inclure :
- CPU usage : `process_cpu_usage`
- Heap memory : `jvm_memory_used_bytes{area="heap"}` / `jvm_memory_max_bytes{area="heap"}`
- GC time : `jvm_gc_pause_seconds_sum`
- Threads : `jvm_threads_live_threads`
- HikariCP : `hikaricp_connections_active`, `hikaricp_connections_idle`

#### Dashboard JMeter
Métriques à inclure :
- RPS : `jmeter.all.h.rate`
- Latence p95 : `jmeter.all.rt.p95`
- Erreurs : `jmeter.all.ko.count`
- Throughput : `jmeter.all.bytes.sent.rate`

## JMX Exporter (optionnel)

Pour exporter les métriques JMX directement vers Prometheus :

1. Télécharger `jmx_prometheus_javaagent.jar`
2. Ajouter aux JVM flags :
```bash
-javaagent:jmx_prometheus_javaagent.jar=8081:jmx_config.yml
```

3. Créer `jmx_config.yml` :
```yaml
rules:
  - pattern: ".*"
```

## Scripts utiles

### Export des métriques
```bash
# Exporter depuis Prometheus
curl http://localhost:9090/api/v1/query?query=jvm_memory_used_bytes > jvm_metrics.json

# Exporter depuis InfluxDB
influx query 'from(bucket:"jmeter") |> range(start: -1h)' --raw > jmeter_metrics.csv
```



