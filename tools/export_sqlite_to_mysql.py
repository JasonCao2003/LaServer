"""Export one LaServer SQLite snapshot as a transactional MySQL data script."""

import argparse
from collections import Counter
from contextlib import closing
from datetime import datetime, timezone
import math
import os
from pathlib import Path
import re
import sqlite3
from tempfile import NamedTemporaryFile

SCHEMA = Path(__file__).resolve().parents[1] / "src/main/resources/db/mysql/schema.sql"
TABLE = re.compile(r"^CREATE TABLE `(\w+)` \(\n(.*?)^\) ENGINE=", re.M | re.S)
COLUMN = re.compile(r"^    `(\w+)` (\w+(?:\(\d+\))?) (.*?)(?:,)?$", re.M)


def identifiers(names, quote):
    return ", ".join(quote + name.replace(quote, quote * 2) + quote for name in names)


def mysql_value(value, column_type):
    if value is None:
        return "NULL"

    if column_type.startswith("DATETIME"):
        if isinstance(value, (int, float)):
            value = datetime.fromtimestamp(value, timezone.utc)
        elif isinstance(value, str):
            value = datetime.fromisoformat(value.strip())
        else:
            raise ValueError("Invalid SQLite datetime type")
        if value.tzinfo is not None:
            value = value.astimezone(timezone.utc).replace(tzinfo=None)
        if value.year < 1000:
            raise ValueError("Datetime precedes MySQL's supported year range")
        return "'" + value.isoformat(sep=" ", timespec="microseconds") + "'"

    if column_type == "BIGINT":
        if not isinstance(value, int) or not -(2**63) <= value < 2**63:
            raise ValueError("Expected a signed 64-bit integer")
        return str(value)
    if column_type == "BOOLEAN":
        if not isinstance(value, int) or value not in (0, 1):
            raise ValueError("Expected a SQLite boolean of 0 or 1")
        return str(value)
    if column_type == "DOUBLE":
        if not isinstance(value, (float, int)) or not math.isfinite(value):
            raise ValueError("Expected a finite number")
        return repr(value)

    if not isinstance(value, str):
        raise ValueError("Expected SQLite text")
    if column_type.startswith("VARCHAR") and len(value) > int(column_type[8:-1]):
        raise ValueError("Text exceeds the target column length")
    return "CONVERT(X'" + value.encode("utf-8").hex() + "' USING utf8mb4)"


def export_data(db, output, tables):
    db.execute("BEGIN")
    source_tables = {
        name for (name,) in db.execute("SELECT name FROM sqlite_master WHERE type = 'table'")
        if not name.startswith("sqlite_")
    }
    if not source_tables:
        raise ValueError("The source contains no user tables")
    unknown = source_tables - tables.keys()
    if unknown:
        raise ValueError("Tables absent from the target schema: " + ", ".join(sorted(unknown)))

    output.write(
        "-- LaServer SQLite snapshot. Import once into an empty schema.\n"
        "SET NAMES utf8mb4;\n"
        "SET SESSION sql_mode = CONCAT_WS(',', NULLIF(@@SESSION.sql_mode, ''),"
        " 'STRICT_ALL_TABLES', 'NO_AUTO_VALUE_ON_ZERO');\n"
        "START TRANSACTION;\n"
    )
    row_counts = Counter()
    for name, columns in tables.items():
        if name not in source_tables:
            continue
        source_columns = {
            col[1] for col in db.execute(f"PRAGMA table_info({identifiers([name], chr(34))})")
        }
        extra = source_columns - columns.keys()
        if extra:
            raise ValueError(f"{name}: unmapped columns: " + ", ".join(sorted(extra)))

        selected = [column for column in columns if column in source_columns]
        required_missing = [
            column for column, (_, constraints) in columns.items()
            if column not in source_columns and "NOT NULL" in constraints
            and "AUTO_INCREMENT" not in constraints and "DEFAULT" not in constraints
        ]
        table_name = identifiers([name], "`")
        if required_missing:
            if db.execute(f"SELECT 1 FROM {table_name} LIMIT 1").fetchone():
                raise ValueError(f"{name}: missing required columns: " + ", ".join(required_missing))
            continue
        if not selected:
            if db.execute(f"SELECT 1 FROM {table_name} LIMIT 1").fetchone():
                raise ValueError(f"{name}: no matching columns")
            continue

        fields = identifiers(selected, "`")
        insert = f"INSERT INTO {table_name} ({fields}) VALUES "
        for row_number, row in enumerate(db.execute(f"SELECT {fields} FROM {table_name}"), 1):
            values = []
            for column, value in zip(selected, row, strict=True):
                column_type, constraints = columns[column]
                try:
                    if value is None and "NOT NULL" in constraints:
                        raise ValueError("NULL in a required column")
                    values.append(mysql_value(value, column_type))
                except (ValueError, OverflowError, OSError):
                    raise ValueError(f"{name}.{column}: incompatible value at row {row_number}") from None
            output.write(insert + "(" + ", ".join(values) + ");\n")
            row_counts[name] += 1

    output.write("COMMIT;\n")
    return row_counts


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("sqlite", type=Path, help="Path to a SQLite database snapshot")
    parser.add_argument("output", type=Path, help="New SQL export path, outside the repository")
    args = parser.parse_args()
    source = args.sqlite.resolve()
    output = args.output.resolve()
    if not source.is_file():
        parser.error("SQLite source file does not exist")
    if output.exists():
        parser.error("Output already exists")
    try:
        output.relative_to(SCHEMA.parents[5])
    except ValueError:
        pass
    else:
        parser.error("Choose an output path outside the Java repository")

    tables = {
        table: {name: (kind, constraints) for name, kind, constraints in COLUMN.findall(body)}
        for table, body in TABLE.findall(SCHEMA.read_text(encoding="utf-8"))
    }
    if not tables or any(not columns for columns in tables.values()):
        parser.error("Could not read target schema")

    temporary = None
    try:
        with closing(sqlite3.connect(source.as_uri() + "?mode=ro", uri=True)) as db:
            with NamedTemporaryFile(
                mode="w", encoding="utf-8", newline="\n", dir=output.parent,
                prefix=".laserver-export-", delete=False,
            ) as stream:
                temporary = Path(stream.name)
                counts = export_data(db, stream, tables)
        os.link(temporary, output)
    except (sqlite3.Error, OSError, ValueError) as exc:
        parser.exit(1, f"Export failed: {exc}\n")
    finally:
        if temporary is not None:
            temporary.unlink(missing_ok=True)
    print(f"Exported {sum(counts.values())} rows from {len(counts)} nonempty tables.")


if __name__ == "__main__":
    main()
