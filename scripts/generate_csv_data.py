#!/usr/bin/env python3
"""
Script pour générer les fichiers CSV nécessaires pour les tests JMeter
"""

import csv
import json
import random

# Configuration
NUM_CATEGORIES = 2000
NUM_ITEMS = 100000
ITEMS_PER_CATEGORY = 50

def generate_category_ids():
    """Génère category_ids.csv avec les IDs de 1 à 2000"""
    with open('jmeter/csv/category_ids.csv', 'w', newline='') as f:
        writer = csv.writer(f)
        for i in range(1, NUM_CATEGORIES + 1):
            writer.writerow([i])

def generate_item_ids():
    """Génère item_ids.csv avec les IDs de 1 à 100000"""
    with open('jmeter/csv/item_ids.csv', 'w', newline='') as f:
        writer = csv.writer(f)
        for i in range(1, NUM_ITEMS + 1):
            writer.writerow([i])

def generate_category_item_pairs():
    """Génère category_item_pairs.csv avec des paires (categoryId, itemId)"""
    with open('jmeter/csv/category_item_pairs.csv', 'w', newline='') as f:
        writer = csv.writer(f)
        # Distribuer les items (~50 par catégorie)
        for item_id in range(1, NUM_ITEMS + 1):
            category_id = ((item_id - 1) // ITEMS_PER_CATEGORY) % NUM_CATEGORIES + 1
            writer.writerow([category_id, item_id])

def generate_light_payloads(count=1000):
    """Génère payloads_light_1kb.csv avec des payloads JSON de ~1 KB"""
    with open('jmeter/csv/payloads_light_1kb.csv', 'w', newline='', encoding='utf-8') as f:
        writer = csv.writer(f)
        for i in range(count):
            # Générer un payload d'environ 1 KB
            description = "X" * 800  # ~800 caractères pour atteindre ~1 KB
            payload = {
                "sku": f"SKU-{random.randint(1000000, 9999999)}",
                "name": f"Item {i+1}",
                "price": round(random.uniform(10.0, 1000.0), 2),
                "stock": random.randint(0, 1000),
                "description": description,
                "category": {
                    "id": random.randint(1, NUM_CATEGORIES)
                }
            }
            writer.writerow([json.dumps(payload)])

def generate_heavy_payloads(count=500):
    """Génère payloads_heavy_5kb.csv avec des payloads JSON de ~5 KB"""
    with open('jmeter/csv/payloads_heavy_5kb.csv', 'w', newline='', encoding='utf-8') as f:
        writer = csv.writer(f)
        for i in range(count):
            # Générer un payload d'environ 5 KB
            description = "X" * 4500  # ~4500 caractères pour atteindre ~5 KB
            payload = {
                "sku": f"SKU-{random.randint(1000000, 9999999)}",
                "name": f"Item {i+1}",
                "price": round(random.uniform(10.0, 1000.0), 2),
                "stock": random.randint(0, 1000),
                "description": description,
                "category": {
                    "id": random.randint(1, NUM_CATEGORIES)
                }
            }
            writer.writerow([json.dumps(payload)])

def generate_category_payloads(count=500):
    """Génère payloads_categories.csv avec des payloads JSON de 0.5-1 KB"""
    with open('jmeter/csv/payloads_categories.csv', 'w', newline='', encoding='utf-8') as f:
        writer = csv.writer(f)
        for i in range(count):
            # Générer un payload de 0.5-1 KB
            description = "X" * random.randint(200, 600)
            payload = {
                "code": f"CAT{random.randint(2001, 9999):04d}",
                "name": f"Category {i+1}",
                "description": description
            }
            writer.writerow([json.dumps(payload)])

if __name__ == '__main__':
    import os
    
    # Créer le répertoire si nécessaire
    os.makedirs('jmeter/csv', exist_ok=True)
    
    print("Génération des fichiers CSV...")
    print("- category_ids.csv")
    generate_category_ids()
    print("- item_ids.csv")
    generate_item_ids()
    print("- category_item_pairs.csv")
    generate_category_item_pairs()
    print("- payloads_light_1kb.csv")
    generate_light_payloads()
    print("- payloads_heavy_5kb.csv")
    generate_heavy_payloads()
    print("- payloads_categories.csv")
    generate_category_payloads()
    print("\n✅ Tous les fichiers CSV ont été générés dans jmeter/csv/")



