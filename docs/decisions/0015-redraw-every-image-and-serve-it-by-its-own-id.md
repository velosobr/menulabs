---
status: "accepted"
date: 2026-12-31
deciders: Lino Veloso
---

# Redraw every uploaded image and serve it by its own ID

## Context and Problem Statement

Stores upload logos, covers and product photos. An uploaded file can be something else in disguise, can use gigabytes of memory when opened, and usually carries the place where the photo was taken. Customers then download it on a phone, on a page that has about 1.5 seconds left of its 3 second goal (NF-01). What is accepted, what is stored, and how does it reach the public without exposing another store?

## Decision Drivers

- Nothing sent by a store reaches another person as it was sent (SEG-06).
- The location of a photo is personal data and must not be stored.
- The weight of a page must be predictable for any photo.
- The project runs locally, with no paid service, and the storage is only chosen in `deploy`.

## Considered Options

- Redraw every image as WebP, in a folder behind an interface
- Redraw every image as JPEG or PNG
- Store the original file and remove its metadata
- Store the images in PostgreSQL

## Decision Outcome

Chosen option: "Redraw every image as WebP, in a folder behind an interface", because only pixels survive, and WebP is the lightest format that Java can write for free.

- **Accepted:** JPEG, PNG and WebP, recognized by content. Up to 15 MB, 50,331,648 pixels (8192 by 6144) and 12,000 on a side. The dimensions are checked before the image is opened.
- **Stored:** up to four widths, 320, 640, 960 and 1280, never larger than the original. Each one has at most 120 bytes for each pixel of width; above that, the quality goes down to a minimum. The original is thrown away.
- **Storage:** an interface that writes, reads and deletes. Locally it is a folder.
- **Address:** `/images/{imageId}/{width}.webp`, in the BFF. The ID is random, the address says nothing about the store, and reading it uses no database. The content never changes, so browsers keep it for a year.
- **Limit:** 300 images for each store.
- **Removal:** each module declares the images it uses, in the same call that checks that they belong to the store. An image without use for 24 hours is removed.

### Consequences

- Good, because hidden content and metadata are gone without a list of what to remove.
- Good, because `deploy` changes the storage by adding one class.
- Good, because photos follow the security policy of the pages, which only accepts their own address.
- Bad, because writing WebP uses a native library. It only receives images that were already redrawn.
- Bad, because a new width can only be made from the version with 1280.
- Bad, because anyone with the address of an image can open it, even before it is used, and a browser may keep it after its removal.
- Bad, because every photo crosses the BFF and the backend, until there is a CDN.

### Confirmation

- Tests upload a fake file, an image that expands when opened, compressed metadata that expands, and a photo with a location.
- `StoreIsolationTest` attacks the tables, and a test tries to use the image of another store.
- The test of the local environment uploads a photo to the container and opens it through the BFF.
- `site-menu` and `site-assembly` measure NF-01 with photos.

## Pros and Cons of the Options

### Redraw every image as JPEG or PNG

- Good, because Java writes both without a new library.
- Bad, because two food photos weighed 19% to 102% more than in WebP, depending on the photo and the width, and a cut-out product in PNG is several times heavier.

### Store the original file and remove its metadata

- Good, because the quality is the best possible and new versions are easy to make.
- Bad, because unknown metadata and hidden content stay in the file.

### Store the images in PostgreSQL

- Good, because row level security and the backup would cover them.
- Bad, because the database grows with data that is never queried, and each photo uses a connection.

## More Information

- Requirements: SEG-06 and NF-01 in `PRD.md`.
- Related: [0001](0001-use-a-modular-monolith-for-the-backend.md), [0002](0002-put-a-single-bff-in-front-of-the-backend.md), [0008](0008-isolate-stores-with-row-level-security.md).
- Revisit in `deploy`, with the storage and a possible CDN, and in `site-menu`, if the link preview of WhatsApp refuses WebP.
