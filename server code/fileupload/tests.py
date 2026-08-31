import json
from pathlib import Path

from django.conf import settings
from django.test import TestCase

from utils import load_record


class RecordFileFallbackTests(TestCase):
    def setUp(self):
        self.country = 'India/First-round'
        self.active_path = Path(settings.MEDIA_ROOT) / self.country / 'record.json'
        self.backup_path = Path(settings.BASE_DIR) / 'Backup of Old Media Data Files' / 'media' / self.country / 'record.json'

        self.active_path.parent.mkdir(parents=True, exist_ok=True)
        self.backup_path.parent.mkdir(parents=True, exist_ok=True)

        self.expected = {
            'Parikshit': [['2026-8-27', 'False', 0]],
            'Test User': [['2026-8-28', 'False', 0]],
        }
        self.backup_path.write_text(json.dumps(self.expected, ensure_ascii=False), encoding='utf-8')

    def test_load_record_rebuilds_empty_json_from_backup(self):
        self.active_path.write_text('', encoding='utf-8')

        record = load_record(self.country)

        self.assertEqual(record, self.expected)
        self.assertEqual(json.loads(self.active_path.read_text(encoding='utf-8')), self.expected)
