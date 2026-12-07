import sqlite3
from pathlib import Path

conn = sqlite3.connect("database/agriflow.db")

rows = conn.execute("""
SELECT sql
FROM sqlite_master
WHERE sql IS NOT NULL
ORDER BY type, name
""").fetchall()

schema = "\n\n".join(
    row[0].rstrip(";") + ";"
    for row in rows
)

Path("database/agriflow_schema.sql").write_text(
    schema,
    encoding="utf-8"
)

print(f"Berhasil mengekspor {len(rows)} objek SQL.")
