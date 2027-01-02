"""One HTTP session for all downloads: it waits and tries again when a server is busy."""
import requests
from requests.adapters import HTTPAdapter
from urllib3.util import Retry

from pipeline import config


def session() -> requests.Session:
    retry = Retry(total=6, backoff_factor=2, status_forcelist=(429, 500, 502, 503, 504),
                  allowed_methods=("GET", "POST"), respect_retry_after_header=True)
    result = requests.Session()
    result.headers["User-Agent"] = config.USER_AGENT
    result.mount("https://", HTTPAdapter(max_retries=retry))
    return result
