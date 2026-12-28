#!/usr/bin/env python3
"""Opens pages of PetClinic, so that it has something to do. Standard library only.

Chance decides which page is opened and when. No time is made up here: PetClinic executes every request on its
database, and the collector inside it measures them.

Environment:
  PETCLINIC_URL  base URL of the application (required)
  PAUSE_S        mean pause between two pages in seconds (default 3)
"""
import os
import random
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

URL = os.environ.get("PETCLINIC_URL", "").rstrip("/")
PAUSE_S = float(os.environ.get("PAUSE_S", "3"))

# what demo/migrations create
OWNERS = 40_010
PETS = 115_000
VISITS = 300_000
VET_PAGES = 42
NAMES = ("Ab", "Al", "Bar", "Bel", "Bor", "Cal", "Dal", "Fer", "Gal", "Gor", "Hal", "Kor", "Mar", "Mor", "Ros", "Zar")


def open_page(path, query=None, form=None):
    url = URL + path + ("?" + urllib.parse.urlencode(query) if query else "")
    data = None if form is None else urllib.parse.urlencode(form).encode()
    with urllib.request.urlopen(url, data=data, timeout=30) as response:
        return response.read().decode()


def search():
    """By the first letters of the last name; one search in ten lists all owners."""
    open_page("/owners", {"page": 1, "lastName": "" if random.random() < 0.1 else random.choice(NAMES)})


def owner():
    return open_page(f"/owners/{random.randint(1, OWNERS)}")


def visit():
    """Opens an owner, then books a visit for one of the pets."""
    links = re.findall(r'href="(?:/owners/)?(\d+)/pets/(\d+)/visits/new"', owner())
    if links:
        owner_id, pet_id = random.choice(links)
        path = f"/owners/{owner_id}/pets/{pet_id}/visits/new"
        open_page(path)
        open_page(path, form={"date": time.strftime("%Y-%m-%d"), "description": "check-up"})


def telephone():
    open_page("/reports/owners-by-phone", {"telephone": f"7{random.randint(1, 40_000):09d}"})


# page, weight. The imports are rare, because they make the database grow.
PAGES = (
    (search, 20),
    (owner, 20),
    (visit, 4),
    (lambda: open_page("/vets.html", {"page": random.randint(1, VET_PAGES)}), 10),
    (lambda: open_page("/reports/pets-per-owner", {"page": random.randint(1, 2000)}), 6),
    (telephone, 6),
    (lambda: open_page("/reports/owners-by-name", {"lastName": "davis"}), 4),
    (lambda: open_page("/reports/pet-types"), 6),
    (lambda: open_page("/reports/visits", {"page": random.randint(1, 50)}), 5),
    (lambda: open_page("/reports/visits-after", {"from": f"2025-06-{random.randint(8, 18):02d}"}), 4),
    (lambda: open_page("/reports/invoices", {"visitId": random.randint(1, VISITS)}), 6),
    (lambda: open_page("/insurance", {"petId": random.randint(1, PETS)}), 5),
    (lambda: open_page("/reports/visits/import", form={"petId": random.randint(1, PETS), "count": 12}), 1),
    (lambda: open_page("/reports/notes/import", form={"visitId": random.randint(1, VISITS), "count": 12}), 1),
)


def main():
    if not URL:
        sys.exit("set PETCLINIC_URL")
    print(f"opening pages of {URL}, one every {PAUSE_S:g} s on average", flush=True)
    pages, weights = zip(*PAGES)
    first = list(pages)  # after a start every page is opened once, so that each has data soon
    failures = 0
    while True:
        try:
            (first.pop() if first else random.choices(pages, weights)[0])()
            failures = 0
        except (urllib.error.URLError, OSError) as e:
            failures += 1
            if failures == 1:
                print(f"page not opened: {e}", flush=True)
        # like independent visitors; after failures the pause grows to 5 minutes
        time.sleep(min(300.0, random.expovariate(1 / PAUSE_S) + 5 * failures))


if __name__ == "__main__":
    main()
