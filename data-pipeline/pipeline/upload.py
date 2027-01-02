"""AL-38: uploads the photos to MinIO under the keys stored in the animals. Repeating it uploads only what is missing."""
import csv
import logging
from concurrent.futures import ThreadPoolExecutor
from urllib.parse import urlsplit

from minio import Minio

from pipeline import config
from pipeline.photos_fetch import POOL

log = logging.getLogger("upload")


def main() -> None:
    endpoint = urlsplit(config.env("MINIO_ENDPOINT"))
    bucket = config.env("MINIO_BUCKET")
    client = Minio(endpoint.netloc, access_key=config.env("MINIO_ACCESS_KEY"), secret_key=config.env("MINIO_SECRET_KEY"),
                   secure=endpoint.scheme == "https")
    if not client.bucket_exists(bucket):
        raise SystemExit(f"Bucket {bucket} does not exist: start the API once, it creates the bucket")
    with (config.OUT / "photos" / "photos.csv").open(encoding="utf-8", newline="") as file:
        photos = list(csv.DictReader(file))
    present = {item.object_name for item in client.list_objects(bucket, prefix="animals/", recursive=True)}
    missing = [photo for photo in photos if photo["key"] not in present]

    def put(photo: dict) -> None:
        client.fput_object(bucket, photo["key"], str(POOL / photo["file"]), content_type="image/jpeg")

    with ThreadPoolExecutor(max_workers=8) as workers:
        for done, _ in enumerate(workers.map(put, missing), start=1):
            if done % 1000 == 0:
                log.info("%d of %d", done, len(missing))
    log.info("%d photos uploaded, %d were already there", len(missing), len(photos) - len(missing))
